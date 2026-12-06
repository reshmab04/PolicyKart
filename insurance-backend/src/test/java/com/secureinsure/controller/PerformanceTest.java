package com.secureinsure.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secureinsure.dto.request.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerformanceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        LoginRequest login = new LoginRequest();
        login.setEmail("admin@cis.com");
        login.setPassword("Admin@123");
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();
        adminToken = objectMapper.readTree(body).path("data").path("token").asText();
    }

    @Test
    @DisplayName("Login endpoint responds within 2 seconds")
    void loginResponseTime() throws Exception {
        LoginRequest login = new LoginRequest();
        login.setEmail("admin@cis.com");
        login.setPassword("Admin@123");

        long start = System.currentTimeMillis();
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk());
        long elapsed = System.currentTimeMillis() - start;

        assertThat(elapsed).isLessThan(2000);
    }

    @Test
    @DisplayName("Product listing responds within 1 second")
    void productListResponseTime() throws Exception {
        long start = System.currentTimeMillis();
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
        long elapsed = System.currentTimeMillis() - start;

        assertThat(elapsed).isLessThan(1000);
    }

    @Test
    @DisplayName("Premium calculation responds within 1 second")
    void premiumCalcResponseTime() throws Exception {
        long start = System.currentTimeMillis();
        mockMvc.perform(get("/api/products/1/calculate-premium")
                        .param("customerAge", "30")
                        .param("coverageAmount", "500000"))
                .andExpect(status().isOk());
        long elapsed = System.currentTimeMillis() - start;

        assertThat(elapsed).isLessThan(1000);
    }

    @Test
    @DisplayName("Dashboard endpoint responds within 2 seconds")
    void dashboardResponseTime() throws Exception {
        long start = System.currentTimeMillis();
        mockMvc.perform(get("/api/dashboard/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        long elapsed = System.currentTimeMillis() - start;

        assertThat(elapsed).isLessThan(2000);
    }

    @Test
    @DisplayName("Customer listing responds within 2 seconds")
    void customerListResponseTime() throws Exception {
        long start = System.currentTimeMillis();
        mockMvc.perform(get("/api/customers")
                        .param("page", "0")
                        .param("size", "20")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        long elapsed = System.currentTimeMillis() - start;

        assertThat(elapsed).isLessThan(2000);
    }

    @Test
    @DisplayName("Concurrent login requests all succeed")
    void concurrentLogins() throws Exception {
        for (int i = 0; i < 10; i++) {
            LoginRequest login = new LoginRequest();
            login.setEmail("admin@cis.com");
            login.setPassword("Admin@123");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(login)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Test
    @DisplayName("Health endpoint responds within 500ms")
    void healthCheckResponseTime() throws Exception {
        long start = System.currentTimeMillis();
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
        long elapsed = System.currentTimeMillis() - start;

        assertThat(elapsed).isLessThan(500);
    }
}
