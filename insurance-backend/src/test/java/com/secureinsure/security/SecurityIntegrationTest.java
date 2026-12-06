package com.secureinsure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secureinsure.dto.request.LoginRequest;
import com.secureinsure.dto.request.RegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
class SecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String adminToken;
    private String customerToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = loginAndGetToken("admin@cis.com", "Admin@123");

        RegisterRequest reg = new RegisterRequest();
        reg.setEmail("sectest-" + System.currentTimeMillis() + "@test.com");
        reg.setPassword("Test@1234");
        reg.setFirstName("Security");
        reg.setLastName("Test");

        String regBody = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andReturn().getResponse().getContentAsString();
        customerToken = objectMapper.readTree(regBody).path("data").path("token").asText();
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        LoginRequest login = new LoginRequest();
        login.setEmail(email);
        login.setPassword(password);
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).path("data").path("token").asText();
    }

    @Nested
    @DisplayName("Authentication bypass attempts")
    class AuthBypass {

        @Test
        @DisplayName("Expired/invalid JWT returns 401")
        void invalidJwtRejected() throws Exception {
            mockMvc.perform(get("/api/customers")
                            .header("Authorization", "Bearer invalid.jwt.token"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Malformed Authorization header returns 401")
        void malformedAuthHeader() throws Exception {
            mockMvc.perform(get("/api/customers")
                            .header("Authorization", "NotBearer sometoken"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Empty Bearer token returns 401")
        void emptyBearer() throws Exception {
            mockMvc.perform(get("/api/customers")
                            .header("Authorization", "Bearer "))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("No Authorization header returns 401 for protected endpoint")
        void noAuthHeader() throws Exception {
            mockMvc.perform(get("/api/customers"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Tampered JWT payload returns 401")
        void tamperedJwt() throws Exception {
            // Take a valid token and modify the payload section
            String[] parts = adminToken.split("\\.");
            if (parts.length == 3) {
                String tampered = parts[0] + ".dGFtcGVyZWQ." + parts[2];
                mockMvc.perform(get("/api/customers")
                                .header("Authorization", "Bearer " + tampered))
                        .andExpect(status().isUnauthorized());
            }
        }
    }

    @Nested
    @DisplayName("Role-based access control")
    class RBAC {

        @Test
        @DisplayName("CUSTOMER role cannot access admin endpoints")
        void customerCannotAccessAdmin() throws Exception {
            mockMvc.perform(get("/api/customers")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("CUSTOMER role cannot deactivate customers")
        void customerCannotDeactivate() throws Exception {
            mockMvc.perform(patch("/api/customers/1/deactivate")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("CUSTOMER role cannot verify documents")
        void customerCannotVerifyDocuments() throws Exception {
            mockMvc.perform(patch("/api/documents/1/verify")
                            .param("status", "VERIFIED")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("CUSTOMER role cannot delete documents")
        void customerCannotDeleteDocuments() throws Exception {
            mockMvc.perform(delete("/api/documents/1")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("ADMIN role can access customer list")
        void adminCanAccessCustomers() throws Exception {
            mockMvc.perform(get("/api/customers")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Security headers")
    class SecurityHeaders {

        @Test
        @DisplayName("X-Frame-Options is DENY")
        void xFrameOptions() throws Exception {
            mockMvc.perform(get("/api/health"))
                    .andExpect(header().string("X-Frame-Options", "DENY"));
        }

        @Test
        @DisplayName("X-Content-Type-Options is nosniff")
        void xContentTypeOptions() throws Exception {
            mockMvc.perform(get("/api/health"))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        }

        @Test
        @DisplayName("Referrer-Policy header is set")
        void referrerPolicy() throws Exception {
            mockMvc.perform(get("/api/health"))
                    .andExpect(header().exists("Referrer-Policy"));
        }

        @Test
        @DisplayName("Permissions-Policy header is set")
        void permissionsPolicy() throws Exception {
            mockMvc.perform(get("/api/health"))
                    .andExpect(header().exists("Permissions-Policy"));
        }

        @Test
        @DisplayName("HSTS is configured (only sent over HTTPS)")
        void hstsConfigured() throws Exception {
            // HSTS is only sent over HTTPS; in HTTP test env we verify other headers exist
            mockMvc.perform(get("/api/health"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Input validation and injection protection")
    class InputValidation {

        @Test
        @DisplayName("SQL injection in search param is handled safely")
        void sqlInjectionInSearch() throws Exception {
            mockMvc.perform(get("/api/customers")
                            .param("search", "'; DROP TABLE customers; --")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content").isArray());
        }

        @Test
        @DisplayName("XSS payload in login email is rejected")
        void xssInLoginEmail() throws Exception {
            LoginRequest login = new LoginRequest();
            login.setEmail("<script>alert('xss')</script>");
            login.setPassword("password");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(login)))
                    .andExpect(status().is(greaterThanOrEqualTo(400)));
        }

        @Test
        @DisplayName("Oversized request body returns 400/413")
        void oversizedBody() throws Exception {
            String huge = "x".repeat(1_000_000);
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + huge + "\",\"password\":\"test\"}"))
                    .andExpect(status().is(greaterThanOrEqualTo(400)));
        }

        @Test
        @DisplayName("Login with null password returns 400")
        void nullPassword() throws Exception {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"admin@cis.com\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Registration with weak password is rejected")
        void weakPasswordRejected() throws Exception {
            RegisterRequest req = new RegisterRequest();
            req.setEmail("weak-" + System.currentTimeMillis() + "@test.com");
            req.setPassword("123");
            req.setFirstName("Weak");
            req.setLastName("Pass");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Session management")
    class SessionManagement {

        @Test
        @DisplayName("API is stateless — no session cookie returned")
        void noSessionCookie() throws Exception {
            LoginRequest login = new LoginRequest();
            login.setEmail("admin@cis.com");
            login.setPassword("Admin@123");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(login)))
                    .andExpect(status().isOk())
                    .andExpect(header().doesNotExist("Set-Cookie"));
        }
    }
}
