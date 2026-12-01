package com.aravind.pharmacy.inventory;

import com.aravind.pharmacy.medicine.Medicine;
import com.aravind.pharmacy.medicine.MedicineRepository;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private StockRepository stockRepository;

    private Medicine testMedicine;
    private Shop testShop;

    @BeforeEach
    void setup() {
        testMedicine = medicineRepository.save(new Medicine(
                "Amoxicillin 500mg", "Antibiotics", "Cipla",
                new BigDecimal("85.00"), true
        ));
        testShop = shopRepository.save(new Shop(
                "Shop Alpha", "Indiranagar, Bangalore", "9988776655"
        ));
    }

    @Test
    void shouldAddStockAndCheckAlertsAndRack() throws Exception {
        Map<String, Object> stockRequest = Map.of(
                "medicineId", testMedicine.getId(),
                "shopId", testShop.getId(),
                "batchNumber", "BATCH-AMX-001",
                "quantity", 5,
                "expiryDate", LocalDate.now().plusDays(15).toString(),
                "reorderLevel", 10,
                "rackNumber", "RACK-B-04",
                "purchasePrice", new BigDecimal("55.00")
        );

        String responseContent = mockMvc.perform(post("/api/inventory/stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stockRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.batchNumber").value("BATCH-AMX-001"))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.rackNumber").value("RACK-B-04"))
                .andExpect(jsonPath("$.lowStock").value(true))
                .andReturn().getResponse().getContentAsString();

        Number stockId = com.jayway.jsonpath.JsonPath.read(responseContent, "$.id");

        // 1. Check low stock alerts
        mockMvc.perform(get("/api/inventory/alerts/low-stock?shopId={shopId}", testShop.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].lowStock").value(true));

        // 2. Check expiring alert (expiring within 20 days)
        mockMvc.perform(get("/api/inventory/alerts/expiring?shopId={shopId}&daysAhead=20", testShop.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // 3. Check rack lookup
        mockMvc.perform(get("/api/inventory/rack?shopId={shopId}&medicineId={medId}",
                        testShop.getId(), testMedicine.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("RACK-B-04"));

        // 4. Adjust stock quantity
        Map<String, Object> adjustRequest = Map.of(
                "quantityDelta", 20,
                "reason", "RECEIVED_SHIPMENT"
        );
        mockMvc.perform(patch("/api/inventory/stocks/{id}/adjust", stockId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adjustRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(25))
                .andExpect(jsonPath("$.lowStock").value(false));

        // 5. Check medicine availability
        mockMvc.perform(get("/api/inventory/availability/{medicineId}", testMedicine.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAvailableQuantity").value(25))
                .andExpect(jsonPath("$.shopStocks[0].shopName").value("Shop Alpha"));
    }
}
