package com.secureinsure.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/products — public access without auth")
    void listProductsPublicAccess() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /api/products?category=HEALTH — filter by category")
    void listProductsByCategory() throws Exception {
        mockMvc.perform(get("/api/products").param("category", "HEALTH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("GET /api/products/{id} — public access to single product")
    void getProductById() throws Exception {
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("GET /api/products/{id}/calculate-premium — public premium calculation")
    void calculatePremiumPublic() throws Exception {
        mockMvc.perform(get("/api/products/1/calculate-premium")
                        .param("customerAge", "30")
                        .param("coverageAmount", "500000")
                        .param("policyDuration", "2")
                        .param("hasRiders", "true")
                        .param("hasAddOns", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.basePremium").isNumber())
                .andExpect(jsonPath("$.data.finalPremium").isNumber())
                .andExpect(jsonPath("$.data.taxAmount").isNumber());
    }

    @Test
    @DisplayName("GET /api/products/{id}/calculate-premium — nonexistent product returns error")
    void calculatePremiumNotFound() throws Exception {
        mockMvc.perform(get("/api/products/99999/calculate-premium")
                        .param("customerAge", "30")
                        .param("coverageAmount", "500000"))
                .andExpect(status().is(greaterThanOrEqualTo(400)));
    }
}
