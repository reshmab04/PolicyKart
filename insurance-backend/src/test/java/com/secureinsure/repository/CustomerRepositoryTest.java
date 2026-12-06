package com.secureinsure.repository;

import com.secureinsure.entity.Customer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class CustomerRepositoryTest {

    @Autowired private CustomerRepository customerRepository;
    @Autowired private TestEntityManager entityManager;

    private Customer createCustomer(String customerId, String email, String mobile) {
        return Customer.builder()
                .customerId(customerId)
                .firstName("Test")
                .lastName("Customer")
                .email(email)
                .mobileNumber(mobile)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Customer.Gender.MALE)
                .maritalStatus(Customer.MaritalStatus.SINGLE)
                .occupation("Engineer")
                .annualIncome(new BigDecimal("1200000"))
                .status(Customer.CustomerStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Save and retrieve customer by ID")
    void saveAndFindById() {
        Customer saved = entityManager.persistAndFlush(
                createCustomer("CUS-TEST-001", "repo-test1@test.com", "9900000001"));

        Optional<Customer> found = customerRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("repo-test1@test.com");
    }

    @Test
    @DisplayName("Find by customerId string")
    void findByCustomerId() {
        entityManager.persistAndFlush(
                createCustomer("CUS-FIND-001", "find-test@test.com", "9900000002"));

        Optional<Customer> found = customerRepository.findByCustomerId("CUS-FIND-001");
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Test");
    }

    @Test
    @DisplayName("existsByEmail returns true for existing email")
    void existsByEmail() {
        entityManager.persistAndFlush(
                createCustomer("CUS-EXIST-001", "exists@test.com", "9900000003"));

        assertThat(customerRepository.existsByEmail("exists@test.com")).isTrue();
        assertThat(customerRepository.existsByEmail("notexists@test.com")).isFalse();
    }

    @Test
    @DisplayName("existsByMobileNumber returns true for existing mobile")
    void existsByMobileNumber() {
        entityManager.persistAndFlush(
                createCustomer("CUS-MOB-001", "mobile@test.com", "9900000004"));

        assertThat(customerRepository.existsByMobileNumber("9900000004")).isTrue();
        assertThat(customerRepository.existsByMobileNumber("0000000000")).isFalse();
    }

    @Test
    @DisplayName("findByStatus returns filtered results")
    void findByStatus() {
        entityManager.persistAndFlush(
                createCustomer("CUS-ACT-001", "active@test.com", "9900000005"));
        Customer inactive = createCustomer("CUS-INA-001", "inactive@test.com", "9900000006");
        inactive.setStatus(Customer.CustomerStatus.INACTIVE);
        entityManager.persistAndFlush(inactive);

        Page<Customer> actives = customerRepository.findByStatus(
                Customer.CustomerStatus.ACTIVE, PageRequest.of(0, 10));
        assertThat(actives.getContent()).allMatch(c -> c.getStatus() == Customer.CustomerStatus.ACTIVE);
    }

    @Test
    @DisplayName("Unique constraint on email is enforced")
    void uniqueEmailConstraint() {
        entityManager.persistAndFlush(
                createCustomer("CUS-UNI-001", "unique@test.com", "9900000007"));

        assertThatThrownBy(() -> {
            entityManager.persistAndFlush(
                    createCustomer("CUS-UNI-002", "unique@test.com", "9900000008"));
        }).isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Unique constraint on customerId is enforced")
    void uniqueCustomerIdConstraint() {
        entityManager.persistAndFlush(
                createCustomer("CUS-DUP-001", "dup1@test.com", "9900000009"));

        assertThatThrownBy(() -> {
            entityManager.persistAndFlush(
                    createCustomer("CUS-DUP-001", "dup2@test.com", "9900000010"));
        }).isInstanceOf(Exception.class);
    }
}
