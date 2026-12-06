package com.secureinsure.service;

import com.secureinsure.dto.response.CustomerResponse;
import com.secureinsure.entity.Customer;
import com.secureinsure.repository.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock private CustomerRepository customerRepository;
    @InjectMocks private CustomerService customerService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .id(1L)
                .customerId("CUS-001")
                .firstName("John")
                .lastName("Doe")
                .email("john@test.com")
                .mobileNumber("9900000001")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Customer.Gender.MALE)
                .maritalStatus(Customer.MaritalStatus.SINGLE)
                .occupation("Engineer")
                .annualIncome(new BigDecimal("1200000"))
                .status(Customer.CustomerStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Get all customers with pagination")
    void getAllCustomers() {
        Page<Customer> page = new PageImpl<>(List.of(testCustomer));
        when(customerRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<CustomerResponse> result = customerService.getAllCustomers(
                null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    @DisplayName("Get customer by ID returns response")
    void getCustomerById() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        CustomerResponse result = customerService.getCustomerById(1L);
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getEmail()).isEqualTo("john@test.com");
    }

    @Test
    @DisplayName("Get nonexistent customer throws EntityNotFoundException")
    void getCustomerByIdNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("Deactivate customer sets status to INACTIVE")
    void deactivateCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        CustomerResponse result = customerService.deactivateCustomer(1L);
        assertThat(testCustomer.getStatus()).isEqualTo(Customer.CustomerStatus.INACTIVE);
    }

    @Test
    @DisplayName("Activate customer sets status to ACTIVE")
    void activateCustomer() {
        testCustomer.setStatus(Customer.CustomerStatus.INACTIVE);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        CustomerResponse result = customerService.activateCustomer(1L);
        assertThat(testCustomer.getStatus()).isEqualTo(Customer.CustomerStatus.ACTIVE);
    }

    @Test
    @DisplayName("Search customers by name delegates correctly")
    void searchCustomers() {
        Page<Customer> page = new PageImpl<>(List.of(testCustomer));
        when(customerRepository.searchCustomers(eq("John"), any(PageRequest.class))).thenReturn(page);

        Page<CustomerResponse> result = customerService.getAllCustomers(
                "John", null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        verify(customerRepository).searchCustomers(eq("John"), any());
    }

    @Test
    @DisplayName("Filter customers by status")
    void filterByStatus() {
        Page<Customer> page = new PageImpl<>(List.of(testCustomer));
        when(customerRepository.findByStatus(eq(Customer.CustomerStatus.ACTIVE), any(PageRequest.class)))
                .thenReturn(page);

        Page<CustomerResponse> result = customerService.getAllCustomers(
                null, "ACTIVE", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        verify(customerRepository).findByStatus(eq(Customer.CustomerStatus.ACTIVE), any());
    }
}
