package com.secureinsure.service;

import com.secureinsure.dto.request.CustomerRequest;
import com.secureinsure.dto.response.CustomerResponse;
import com.secureinsure.entity.*;
import com.secureinsure.repository.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(String search, String status, Pageable pageable) {
        Page<Customer> page;
        if (search != null && !search.isBlank()) {
            page = customerRepository.searchCustomers(search.trim(), pageable);
        } else if (status != null && !status.isBlank()) {
            page = customerRepository.findByStatus(Customer.CustomerStatus.valueOf(status), pageable);
        } else {
            page = customerRepository.findAll(pageable);
        }
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));
        return toDetailResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByCustomerId(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + customerId));
        return toDetailResponse(customer);
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }
        if (customerRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new IllegalArgumentException("Mobile number already registered: " + request.getMobileNumber());
        }

        Customer customer = Customer.builder()
                .customerId("CIS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .firstName(request.getFirstName())
                .middleName(request.getMiddleName())
                .lastName(request.getLastName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender() != null ? Customer.Gender.valueOf(request.getGender()) : null)
                .maritalStatus(request.getMaritalStatus() != null ? Customer.MaritalStatus.valueOf(request.getMaritalStatus()) : null)
                .nationality(request.getNationality())
                .occupation(request.getOccupation())
                .annualIncome(request.getAnnualIncome())
                .mobileNumber(request.getMobileNumber())
                .alternateMobile(request.getAlternateMobile())
                .email(request.getEmail())
                .notes(request.getNotes())
                .registrationDate(LocalDate.now())
                .status(Customer.CustomerStatus.ACTIVE)
                .build();

        if (request.getAddresses() != null) {
            for (CustomerRequest.AddressRequest addr : request.getAddresses()) {
                CustomerAddress address = CustomerAddress.builder()
                        .customer(customer)
                        .addressType(CustomerAddress.AddressType.valueOf(addr.getAddressType()))
                        .addressLine1(addr.getAddressLine1())
                        .addressLine2(addr.getAddressLine2())
                        .city(addr.getCity())
                        .state(addr.getState())
                        .country(addr.getCountry())
                        .pinCode(addr.getPinCode())
                        .sameAsPermanent(Boolean.TRUE.equals(addr.getSameAsPermanent()))
                        .build();
                customer.getAddresses().add(address);
            }
        }

        if (request.getKycDocuments() != null) {
            for (CustomerRequest.KycRequest kyc : request.getKycDocuments()) {
                CustomerKYC kycDoc = CustomerKYC.builder()
                        .customer(customer)
                        .documentType(CustomerKYC.DocumentType.valueOf(kyc.getDocumentType()))
                        .documentNumber(kyc.getDocumentNumber())
                        .kycStatus(CustomerKYC.KycStatus.PENDING)
                        .build();
                customer.getKycDocuments().add(kycDoc);
            }
        }

        if (request.getNominees() != null) {
            for (CustomerRequest.NomineeRequest nom : request.getNominees()) {
                Nominee nominee = Nominee.builder()
                        .customer(customer)
                        .fullName(nom.getFullName())
                        .relationship(nom.getRelationship())
                        .dateOfBirth(nom.getDateOfBirth())
                        .contactNumber(nom.getContactNumber())
                        .percentage(nom.getPercentage())
                        .address(nom.getAddress())
                        .guardianName(nom.getGuardianName())
                        .guardianRelationship(nom.getGuardianRelationship())
                        .build();
                customer.getNominees().add(nominee);
            }
        }

        Customer saved = customerRepository.save(customer);
        return toDetailResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));

        customer.setFirstName(request.getFirstName());
        customer.setMiddleName(request.getMiddleName());
        customer.setLastName(request.getLastName());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setGender(request.getGender() != null ? Customer.Gender.valueOf(request.getGender()) : null);
        customer.setMaritalStatus(request.getMaritalStatus() != null ? Customer.MaritalStatus.valueOf(request.getMaritalStatus()) : null);
        customer.setNationality(request.getNationality());
        customer.setOccupation(request.getOccupation());
        customer.setAnnualIncome(request.getAnnualIncome());
        customer.setMobileNumber(request.getMobileNumber());
        customer.setAlternateMobile(request.getAlternateMobile());
        customer.setNotes(request.getNotes());

        if (request.getAddresses() != null) {
            customer.getAddresses().clear();
            for (CustomerRequest.AddressRequest addr : request.getAddresses()) {
                CustomerAddress address = CustomerAddress.builder()
                        .customer(customer)
                        .addressType(CustomerAddress.AddressType.valueOf(addr.getAddressType()))
                        .addressLine1(addr.getAddressLine1())
                        .addressLine2(addr.getAddressLine2())
                        .city(addr.getCity())
                        .state(addr.getState())
                        .country(addr.getCountry())
                        .pinCode(addr.getPinCode())
                        .sameAsPermanent(Boolean.TRUE.equals(addr.getSameAsPermanent()))
                        .build();
                customer.getAddresses().add(address);
            }
        }

        if (request.getKycDocuments() != null) {
            customer.getKycDocuments().clear();
            for (CustomerRequest.KycRequest kyc : request.getKycDocuments()) {
                CustomerKYC kycDoc = CustomerKYC.builder()
                        .customer(customer)
                        .documentType(CustomerKYC.DocumentType.valueOf(kyc.getDocumentType()))
                        .documentNumber(kyc.getDocumentNumber())
                        .kycStatus(CustomerKYC.KycStatus.PENDING)
                        .build();
                customer.getKycDocuments().add(kycDoc);
            }
        }

        if (request.getNominees() != null) {
            customer.getNominees().clear();
            for (CustomerRequest.NomineeRequest nom : request.getNominees()) {
                Nominee nominee = Nominee.builder()
                        .customer(customer)
                        .fullName(nom.getFullName())
                        .relationship(nom.getRelationship())
                        .dateOfBirth(nom.getDateOfBirth())
                        .contactNumber(nom.getContactNumber())
                        .percentage(nom.getPercentage())
                        .address(nom.getAddress())
                        .build();
                customer.getNominees().add(nominee);
            }
        }

        Customer saved = customerRepository.save(customer);
        return toDetailResponse(saved);
    }

    @Transactional
    public CustomerResponse deactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));
        customer.setStatus(Customer.CustomerStatus.INACTIVE);
        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse activateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with id: " + id));
        customer.setStatus(Customer.CustomerStatus.ACTIVE);
        return toResponse(customerRepository.save(customer));
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .customerId(c.getCustomerId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .dateOfBirth(c.getDateOfBirth())
                .gender(c.getGender() != null ? c.getGender().name() : null)
                .mobileNumber(c.getMobileNumber())
                .email(c.getEmail())
                .status(c.getStatus().name())
                .registrationDate(c.getRegistrationDate())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private CustomerResponse toDetailResponse(Customer c) {
        CustomerResponse resp = toResponse(c);
        resp.setMiddleName(c.getMiddleName());
        resp.setMaritalStatus(c.getMaritalStatus() != null ? c.getMaritalStatus().name() : null);
        resp.setNationality(c.getNationality());
        resp.setOccupation(c.getOccupation());
        resp.setAnnualIncome(c.getAnnualIncome());
        resp.setAlternateMobile(c.getAlternateMobile());
        resp.setNotes(c.getNotes());

        resp.setAddresses(c.getAddresses() != null ? c.getAddresses().stream()
                .map(a -> CustomerResponse.AddressResponse.builder()
                        .id(a.getId())
                        .addressType(a.getAddressType().name())
                        .addressLine1(a.getAddressLine1())
                        .addressLine2(a.getAddressLine2())
                        .city(a.getCity())
                        .state(a.getState())
                        .country(a.getCountry())
                        .pinCode(a.getPinCode())
                        .sameAsPermanent(a.getSameAsPermanent())
                        .build()).toList() : new ArrayList<>());

        resp.setKycDocuments(c.getKycDocuments() != null ? c.getKycDocuments().stream()
                .map(k -> CustomerResponse.KycResponse.builder()
                        .id(k.getId())
                        .documentType(k.getDocumentType().name())
                        .documentNumber(k.getDocumentNumber())
                        .kycStatus(k.getKycStatus().name())
                        .verificationDate(k.getVerificationDate())
                        .verificationRemarks(k.getVerificationRemarks())
                        .build()).toList() : new ArrayList<>());

        resp.setNominees(c.getNominees() != null ? c.getNominees().stream()
                .map(n -> CustomerResponse.NomineeResponse.builder()
                        .id(n.getId())
                        .fullName(n.getFullName())
                        .relationship(n.getRelationship())
                        .dateOfBirth(n.getDateOfBirth())
                        .contactNumber(n.getContactNumber())
                        .percentage(n.getPercentage())
                        .address(n.getAddress())
                        .build()).toList() : new ArrayList<>());

        return resp;
    }
}
