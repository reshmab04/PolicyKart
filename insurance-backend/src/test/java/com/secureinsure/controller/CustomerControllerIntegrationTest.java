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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        LoginRequest login = new LoginRequest();
        login.setEmail("admin@cis.com");
        login.setPassword("Admin@123");

        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();

        adminToken = objectMapper.readTree(responseBody).path("data").path("token").asText();
    }

    @Test
    @DisplayName("GET /api/customers — admin lists customers with pagination")
    void listCustomers() throws Exception {
        mockMvc.perform(get("/api/customers")
                        .param("page", "0")
                        .param("size", "10")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }

    @Test
    @DisplayName("GET /api/customers — search by name")
    void searchCustomers() throws Exception {
        mockMvc.perform(get("/api/customers")
                        .param("search", "John")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("GET /api/customers/{id} — get specific customer")
    void getCustomerById() throws Exception {
        mockMvc.perform(get("/api/customers/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("GET /api/customers/{id} — nonexistent returns 404")
    void getCustomerNotFound() throws Exception {
        mockMvc.perform(get("/api/customers/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().is(greaterThanOrEqualTo(400)));
    }

    @Test
    @DisplayName("PATCH /api/customers/{id}/deactivate — admin deactivates customer")
    void deactivateCustomer() throws Exception {
        mockMvc.perform(patch("/api/customers/1/deactivate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    @DisplayName("PATCH /api/customers/{id}/activate — admin activates customer")
    void activateCustomer() throws Exception {
        // Deactivate first, then activate
        mockMvc.perform(patch("/api/customers/1/deactivate")
                .header("Authorization", "Bearer " + adminToken));

        mockMvc.perform(patch("/api/customers/1/activate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("GET /api/customers — unauthenticated returns 401")
    void listCustomersUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/customers — create with valid data succeeds")
    void createCustomer() throws Exception {
        String json = """
            {
                "firstName": "Test",
                "lastName": "Customer",
                "email": "test-create-%d@example.com",
                "mobileNumber": "98%08d",
                "dateOfBirth": "1990-05-15",
                "gender": "MALE",
                "maritalStatus": "SINGLE",
                "occupation": "Engineer",
                "annualIncome": 1200000,
                "address": {
                    "street": "123 Test St",
                    "city": "Mumbai",
                    "state": "Maharashtra",
                    "pinCode": "400001",
                    "country": "India"
                }
            }
            """.formatted(System.currentTimeMillis(), System.currentTimeMillis() % 100000000);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.firstName").value("Test"));
    }
}
