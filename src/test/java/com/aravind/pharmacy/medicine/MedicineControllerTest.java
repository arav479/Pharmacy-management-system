package com.aravind.pharmacy.medicine;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MedicineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndSearchMedicine() throws Exception {
        Map<String, Object> request = Map.of(
                "name", "Paracetamol 650",
                "category", "Antipyretic",
                "manufacturer", "Micro Labs",
                "price", new BigDecimal("32.50"),
                "prescriptionRequired", false
        );

        mockMvc.perform(post("/api/medicines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Paracetamol 650"))
                .andExpect(jsonPath("$.price").value(32.50));

        mockMvc.perform(get("/api/medicines/search?name=paracetamol"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name").value("Paracetamol 650"));
    }

    @Test
    void shouldReturnNotFoundForNonExistentMedicine() throws Exception {
        mockMvc.perform(get("/api/medicines/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Medicine not found")));
    }
}
