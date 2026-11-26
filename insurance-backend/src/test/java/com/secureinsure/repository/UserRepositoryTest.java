package com.secureinsure.repository;

import com.secureinsure.entity.User;
import com.secureinsure.entity.User.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired private TestEntityManager em;
    @Autowired private UserRepository userRepository;

    private User adminUser;
    private User customerUser;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .email("admin@test.com")
                .password("encoded")
                .firstName("Admin")
                .lastName("User")
                .role(Role.ADMIN)
                .active(true)
                .failedLoginAttempts(0)
                .build();
        em.persist(adminUser);

        customerUser = User.builder()
                .email("customer@test.com")
                .password("encoded")
                .firstName("Customer")
                .lastName("User")
                .role(Role.CUSTOMER)
                .active(true)
                .failedLoginAttempts(0)
                .build();
        em.persist(customerUser);

        em.flush();
    }

    @Test
    @DisplayName("Find user by email")
    void findByEmail() {
        Optional<User> found = userRepository.findByEmail("admin@test.com");
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Admin");
    }

    @Test
    @DisplayName("Find by email returns empty for non-existent")
    void findByEmailNotFound() {
        Optional<User> found = userRepository.findByEmail("nobody@test.com");
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("existsByEmail returns true for existing user")
    void existsByEmailTrue() {
        assertThat(userRepository.existsByEmail("admin@test.com")).isTrue();
    }

    @Test
    @DisplayName("existsByEmail returns false for non-existent user")
    void existsByEmailFalse() {
        assertThat(userRepository.existsByEmail("nobody@test.com")).isFalse();
    }

    @Test
    @DisplayName("Find users by role")
    void findByRole() {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        assertThat(admins).hasSize(1);
        assertThat(admins.get(0).getEmail()).isEqualTo("admin@test.com");
    }

    @Test
    @DisplayName("Find active users only")
    void findByActiveTrue() {
        User inactive = User.builder()
                .email("inactive@test.com")
                .password("encoded")
                .firstName("Inactive")
                .lastName("User")
                .role(Role.CUSTOMER)
                .active(false)
                .failedLoginAttempts(0)
                .build();
        em.persist(inactive);
        em.flush();

        List<User> activeUsers = userRepository.findByActiveTrue();
        assertThat(activeUsers).hasSize(2);
        assertThat(activeUsers).noneMatch(u -> u.getEmail().equals("inactive@test.com"));
    }

    @Test
    @DisplayName("Failed login attempts persist correctly")
    void failedLoginAttemptsPersist() {
        adminUser.setFailedLoginAttempts(3);
        em.persist(adminUser);
        em.flush();
        em.clear();

        User reloaded = userRepository.findByEmail("admin@test.com").orElseThrow();
        assertThat(reloaded.getFailedLoginAttempts()).isEqualTo(3);
    }

    @Test
    @DisplayName("LockedUntil field persists correctly")
    void lockedUntilPersists() {
        java.time.LocalDateTime lockTime = java.time.LocalDateTime.now().plusMinutes(15);
        adminUser.setLockedUntil(lockTime);
        em.persist(adminUser);
        em.flush();
        em.clear();

        User reloaded = userRepository.findByEmail("admin@test.com").orElseThrow();
        assertThat(reloaded.getLockedUntil()).isNotNull();
        assertThat(reloaded.getLockedUntil()).isAfter(java.time.LocalDateTime.now());
    }

    @Test
    @DisplayName("Email uniqueness constraint")
    void emailUniqueness() {
        User duplicate = User.builder()
                .email("admin@test.com")
                .password("encoded")
                .firstName("Dup")
                .lastName("User")
                .role(Role.CUSTOMER)
                .active(true)
                .failedLoginAttempts(0)
                .build();
        assertThatThrownBy(() -> {
            em.persist(duplicate);
            em.flush();
        }).isInstanceOf(Exception.class);
    }
}
