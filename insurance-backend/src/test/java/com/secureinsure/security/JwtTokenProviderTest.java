package com.secureinsure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider();
        byte[] keyBytes = new byte[64];
        new java.security.SecureRandom().nextBytes(keyBytes);
        String secret = Base64.getEncoder().encodeToString(keyBytes);
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret", secret);
        ReflectionTestUtils.setField(tokenProvider, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(tokenProvider, "refreshExpirationMs", 604800000L);
        tokenProvider.init();
    }

    private UserDetails createUserDetails(String email, String role) {
        return new User(email, "password",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    @Test
    @DisplayName("Generate and validate access token")
    void generateAndValidateToken() {
        UserDetails userDetails = createUserDetails("admin@cis.com", "ADMIN");
        String token = tokenProvider.generateToken(userDetails);

        assertThat(token).isNotBlank();
        assertThat(tokenProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("Extract email from token")
    void extractEmail() {
        UserDetails userDetails = createUserDetails("test@cis.com", "CUSTOMER");
        String token = tokenProvider.generateToken(userDetails);

        assertThat(tokenProvider.getEmailFromToken(token)).isEqualTo("test@cis.com");
    }

    @Test
    @DisplayName("Extract role from token")
    void extractRole() {
        UserDetails userDetails = createUserDetails("test@cis.com", "UNDERWRITER");
        String token = tokenProvider.generateToken(userDetails);

        assertThat(tokenProvider.getRoleFromToken(token)).isEqualTo("UNDERWRITER");
    }

    @Test
    @DisplayName("Generate refresh token")
    void generateRefreshToken() {
        UserDetails userDetails = createUserDetails("test@cis.com", "CUSTOMER");
        String refreshToken = tokenProvider.generateRefreshToken(userDetails);

        assertThat(refreshToken).isNotBlank();
        assertThat(tokenProvider.validateToken(refreshToken)).isTrue();
        assertThat(tokenProvider.getEmailFromToken(refreshToken)).isEqualTo("test@cis.com");
    }

    @Test
    @DisplayName("Invalid token returns false")
    void invalidToken() {
        assertThat(tokenProvider.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    @DisplayName("Tampered token returns false")
    void tamperedToken() {
        UserDetails userDetails = createUserDetails("test@cis.com", "CUSTOMER");
        String token = tokenProvider.generateToken(userDetails);
        String[] parts = token.split("\\.");
        parts[2] = parts[2].substring(0, parts[2].length() - 4) + "AAAA";
        String tampered = String.join(".", parts);

        assertThat(tokenProvider.validateToken(tampered)).isFalse();
    }

    @Test
    @DisplayName("Expired token returns false")
    void expiredToken() {
        JwtTokenProvider shortLived = new JwtTokenProvider();
        byte[] keyBytes = new byte[64];
        new java.security.SecureRandom().nextBytes(keyBytes);
        ReflectionTestUtils.setField(shortLived, "jwtSecret",
                Base64.getEncoder().encodeToString(keyBytes));
        ReflectionTestUtils.setField(shortLived, "jwtExpirationMs", 1L);
        ReflectionTestUtils.setField(shortLived, "refreshExpirationMs", 1L);
        shortLived.init();

        UserDetails userDetails = createUserDetails("test@cis.com", "CUSTOMER");
        String token = shortLived.generateToken(userDetails);

        try { Thread.sleep(50); } catch (InterruptedException ignored) {}

        assertThat(shortLived.validateToken(token)).isFalse();
    }

    @Test
    @DisplayName("Random key generated when secret is blank")
    void randomKeyWhenSecretBlank() {
        JwtTokenProvider noSecret = new JwtTokenProvider();
        ReflectionTestUtils.setField(noSecret, "jwtSecret", "");
        ReflectionTestUtils.setField(noSecret, "jwtExpirationMs", 86400000L);
        ReflectionTestUtils.setField(noSecret, "refreshExpirationMs", 604800000L);
        noSecret.init();

        UserDetails userDetails = createUserDetails("test@cis.com", "CUSTOMER");
        String token = noSecret.generateToken(userDetails);
        assertThat(token).isNotBlank();
        assertThat(noSecret.validateToken(token)).isTrue();
    }
}
