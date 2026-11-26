package com.secureinsure.service;

import com.secureinsure.dto.request.LoginRequest;
import com.secureinsure.dto.request.PasswordChangeRequest;
import com.secureinsure.dto.request.RegisterRequest;
import com.secureinsure.dto.response.AuthResponse;
import com.secureinsure.entity.User;
import com.secureinsure.entity.User.Role;
import com.secureinsure.repository.UserRepository;
import com.secureinsure.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider tokenProvider;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@cis.com")
                .password("encoded-password")
                .firstName("Test")
                .lastName("User")
                .role(Role.CUSTOMER)
                .active(true)
                .failedLoginAttempts(0)
                .build();
    }

    @Nested
    @DisplayName("Login")
    class LoginTests {

        @Test
        @DisplayName("Successful login returns AuthResponse with tokens")
        void loginSuccess() {
            LoginRequest request = new LoginRequest();
            request.setEmail("test@cis.com");
            request.setPassword("password123");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);
            when(userRepository.saveAndFlush(any(User.class))).thenReturn(testUser);

            UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                    "test@cis.com", "encoded-password",
                    List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
            Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            when(authenticationManager.authenticate(any())).thenReturn(auth);
            when(tokenProvider.generateToken(any(UserDetails.class))).thenReturn("jwt-token");
            when(tokenProvider.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token");

            AuthResponse response = authService.login(request);

            assertThat(response.getToken()).isEqualTo("jwt-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
            assertThat(response.getEmail()).isEqualTo("test@cis.com");
            assertThat(response.getRole()).isEqualTo(Role.CUSTOMER);
            assertThat(response.getMessage()).isEqualTo("Login successful");
        }

        @Test
        @DisplayName("Login with wrong password throws BadCredentialsException")
        void loginWrongPassword() {
            LoginRequest request = new LoginRequest();
            request.setEmail("test@cis.com");
            request.setPassword("wrong");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("wrong", "encoded-password")).thenReturn(false);
            when(userRepository.saveAndFlush(any(User.class))).thenReturn(testUser);

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessageContaining("4 attempt(s) remaining");
        }

        @Test
        @DisplayName("Login with non-existent email throws BadCredentialsException")
        void loginNonExistentUser() {
            LoginRequest request = new LoginRequest();
            request.setEmail("nobody@cis.com");
            request.setPassword("password");

            when(userRepository.findByEmail("nobody@cis.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(BadCredentialsException.class);
        }

        @Test
        @DisplayName("Login on locked account throws LockedException")
        void loginLockedAccount() {
            testUser.setLockedUntil(LocalDateTime.now().plusMinutes(10));
            LoginRequest request = new LoginRequest();
            request.setEmail("test@cis.com");
            request.setPassword("password");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(LockedException.class)
                    .hasMessageContaining("Account is locked");
        }

        @Test
        @DisplayName("Login resets counter after lock expires")
        void loginAfterLockExpiry() {
            testUser.setLockedUntil(LocalDateTime.now().minusMinutes(1));
            testUser.setFailedLoginAttempts(5);
            LoginRequest request = new LoginRequest();
            request.setEmail("test@cis.com");
            request.setPassword("password123");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));
            when(userRepository.saveAndFlush(any(User.class))).thenReturn(testUser);
            when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);

            UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                    "test@cis.com", "encoded-password",
                    List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
            Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            when(authenticationManager.authenticate(any())).thenReturn(auth);
            when(tokenProvider.generateToken(any(UserDetails.class))).thenReturn("jwt-token");
            when(tokenProvider.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token");

            AuthResponse response = authService.login(request);
            assertThat(response.getMessage()).isEqualTo("Login successful");
        }

        @Test
        @DisplayName("5th failed attempt locks account")
        void loginFifthAttemptLocks() {
            testUser.setFailedLoginAttempts(4);
            LoginRequest request = new LoginRequest();
            request.setEmail("test@cis.com");
            request.setPassword("wrong");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("wrong", "encoded-password")).thenReturn(false);
            when(userRepository.saveAndFlush(any(User.class))).thenReturn(testUser);

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(LockedException.class)
                    .hasMessageContaining("Account locked");
        }
    }

    @Nested
    @DisplayName("Register")
    class RegisterTests {

        @Test
        @DisplayName("Duplicate email throws BadCredentialsException")
        void registerDuplicateEmail() {
            RegisterRequest request = new RegisterRequest();
            request.setEmail("test@cis.com");

            when(userRepository.existsByEmail("test@cis.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessageContaining("Email already registered");
        }
    }

    @Nested
    @DisplayName("Change Password")
    class ChangePasswordTests {

        @BeforeEach
        void setUpAuth() {
            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn("test@cis.com");
            SecurityContext ctx = mock(SecurityContext.class);
            when(ctx.getAuthentication()).thenReturn(auth);
            SecurityContextHolder.setContext(ctx);
        }

        @Test
        @DisplayName("Wrong current password throws BadCredentialsException")
        void changePasswordWrongCurrent() {
            PasswordChangeRequest request = new PasswordChangeRequest();
            request.setCurrentPassword("wrong");
            request.setNewPassword("NewPass@123");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("wrong", "encoded-password")).thenReturn(false);

            assertThatThrownBy(() -> authService.changePassword(request))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessageContaining("Current password is incorrect");
        }

        @Test
        @DisplayName("Correct current password updates user")
        void changePasswordSuccess() {
            PasswordChangeRequest request = new PasswordChangeRequest();
            request.setCurrentPassword("current");
            request.setNewPassword("NewPass@123");

            when(userRepository.findByEmail("test@cis.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("current", "encoded-password")).thenReturn(true);
            when(passwordEncoder.encode("NewPass@123")).thenReturn("new-encoded");

            authService.changePassword(request);

            verify(userRepository).save(testUser);
            assertThat(testUser.getPassword()).isEqualTo("new-encoded");
        }
    }
}
