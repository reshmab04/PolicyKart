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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DocumentControllerIntegrationTest {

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
    @DisplayName("POST /api/documents — upload PDF succeeds")
    void uploadDocumentSuccess() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test-doc.pdf", "application/pdf",
                "PDF test content".getBytes());

        mockMvc.perform(multipart("/api/documents")
                        .file(file)
                        .param("customerId", "1")
                        .param("documentType", "IDENTITY")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fileName").value("test-doc.pdf"))
                .andExpect(jsonPath("$.data.documentType").value("IDENTITY"))
                .andExpect(jsonPath("$.data.verificationStatus").value("PENDING"));
    }

    @Test
    @DisplayName("POST /api/documents — unauthenticated returns 401")
    void uploadDocumentUnauthenticated() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "content".getBytes());

        mockMvc.perform(multipart("/api/documents")
                        .file(file)
                        .param("customerId", "1")
                        .param("documentType", "IDENTITY"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/documents — invalid document type returns 400/500")
    void uploadDocumentInvalidType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "content".getBytes());

        mockMvc.perform(multipart("/api/documents")
                        .file(file)
                        .param("customerId", "1")
                        .param("documentType", "INVALID_TYPE")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().is(greaterThanOrEqualTo(400)));
    }

    @Test
    @DisplayName("POST /api/documents — nonexistent customer returns error")
    void uploadDocumentBadCustomer() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "content".getBytes());

        mockMvc.perform(multipart("/api/documents")
                        .file(file)
                        .param("customerId", "99999")
                        .param("documentType", "IDENTITY")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().is(greaterThanOrEqualTo(400)));
    }

    @Test
    @DisplayName("GET /api/documents/customer/{id} — returns list")
    void getDocumentsByCustomer() throws Exception {
        mockMvc.perform(get("/api/documents/customer/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /api/documents/application/{id} — returns list")
    void getDocumentsByApplication() throws Exception {
        mockMvc.perform(get("/api/documents/application/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("PATCH /api/documents/{id}/verify — admin can verify")
    void verifyDocumentAsAdmin() throws Exception {
        // First upload a document
        MockMultipartFile file = new MockMultipartFile(
                "file", "verify-test.pdf", "application/pdf", "content".getBytes());

        String uploadResponse = mockMvc.perform(multipart("/api/documents")
                        .file(file)
                        .param("customerId", "1")
                        .param("documentType", "KYC")
                        .header("Authorization", "Bearer " + adminToken))
                .andReturn().getResponse().getContentAsString();

        Long docId = objectMapper.readTree(uploadResponse).path("data").path("id").asLong();

        mockMvc.perform(patch("/api/documents/" + docId + "/verify")
                        .param("status", "VERIFIED")
                        .param("remarks", "All good")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationStatus").value("VERIFIED"));
    }

    @Test
    @DisplayName("DELETE /api/documents/{id} — admin can delete")
    void deleteDocumentAsAdmin() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "delete-test.pdf", "application/pdf", "content".getBytes());

        String uploadResponse = mockMvc.perform(multipart("/api/documents")
                        .file(file)
                        .param("customerId", "1")
                        .param("documentType", "SUPPORTING")
                        .header("Authorization", "Bearer " + adminToken))
                .andReturn().getResponse().getContentAsString();

        Long docId = objectMapper.readTree(uploadResponse).path("data").path("id").asLong();

        mockMvc.perform(delete("/api/documents/" + docId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
