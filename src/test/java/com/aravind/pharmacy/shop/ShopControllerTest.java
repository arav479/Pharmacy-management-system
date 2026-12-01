package com.aravind.pharmacy.shop;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndFetchShop() throws Exception {
        Map<String, String> request = Map.of(
                "shopName", "Central Meds",
                "location", "MG Road, Bangalore",
                "contactNumber", "9876543210"
        );

        String responseContent = mockMvc.perform(post("/api/shops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.shopName").value("Central Meds"))
                .andExpect(jsonPath("$.location").value("MG Road, Bangalore"))
                .andExpect(jsonPath("$.contactNumber").value("9876543210"))
                .andReturn().getResponse().getContentAsString();

        Number shopId = com.jayway.jsonpath.JsonPath.read(responseContent, "$.id");

        mockMvc.perform(get("/api/shops/{id}", shopId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName").value("Central Meds"));
    }

    @Test
    void shouldReturnValidationErrorWhenShopNameBlank() throws Exception {
        Map<String, String> invalidRequest = Map.of(
                "shopName", "",
                "location", "Some location"
        );

        mockMvc.perform(post("/api/shops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.shopName").exists());
    }

    @Test
    void shouldReturnConflictWhenCreatingDuplicateShopName() throws Exception {
        Map<String, String> request = Map.of(
                "shopName", "Apollo Pharmacy 1",
                "location", "Koramangala"
        );

        mockMvc.perform(post("/api/shops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/shops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Shop already exists")));
    }
}
