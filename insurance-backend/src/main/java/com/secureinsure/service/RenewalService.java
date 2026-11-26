package com.secureinsure.service;

import com.secureinsure.dto.request.RenewalOfferRequest;
import com.secureinsure.dto.response.RenewalResponse;
import com.secureinsure.entity.*;
import com.secureinsure.repository.PolicyRepository;
import com.secureinsure.repository.RenewalRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class RenewalService {

    private final RenewalRepository renewalRepository;
    private final PolicyRepository policyRepository;

    @Transactional
    public RenewalResponse generateOffer(RenewalOfferRequest request) {
        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + request.getPolicyId()));

        if (policy.getStatus() != Policy.PolicyStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE policies can be renewed, current: " + policy.getStatus());
        }

        BigDecimal previousPremium = policy.getPremiumAmount();
        BigDecimal previousCoverage = policy.getCoverageAmount();
        BigDecimal renewalCoverage = request.getRenewalCoverage() != null
                ? request.getRenewalCoverage() : previousCoverage;

        BigDecimal discount = request.getDiscount() != null
                ? request.getDiscount() : BigDecimal.ZERO;

        BigDecimal renewalPremium = previousPremium
                .multiply(BigDecimal.valueOf(1.05))
                .multiply(renewalCoverage)
                .divide(previousCoverage, 2, RoundingMode.HALF_UP)
                .subtract(discount);

        if (renewalPremium.compareTo(BigDecimal.ZERO) < 0) {
            renewalPremium = BigDecimal.ONE;
        }

        Renewal renewal = Renewal.builder()
                .policy(policy)
                .customer(policy.getCustomer())
                .previousCoverage(previousCoverage)
                .renewalCoverage(renewalCoverage)
                .previousPremium(previousPremium)
                .renewalPremium(renewalPremium)
                .discount(discount)
                .renewalDate(policy.getEndDate())
                .expiryDate(policy.getEndDate())
                .status(Renewal.RenewalStatus.OFFER_GENERATED)
                .build();

        return toResponse(renewalRepository.save(renewal));
    }

    public Page<RenewalResponse> getAllRenewals(String status, Pageable pageable) {
        Page<Renewal> renewals;
        if (status != null && !status.isBlank()) {
            renewals = renewalRepository.findByStatus(Renewal.RenewalStatus.valueOf(status), pageable);
        } else {
            renewals = renewalRepository.findAll(pageable);
        }
        return renewals.map(this::toResponse);
    }

    public RenewalResponse getRenewalById(Long id) {
        Renewal renewal = renewalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Renewal not found: " + id));
        return toResponse(renewal);
    }

    public Page<RenewalResponse> getRenewalsByCustomer(Long customerId, Pageable pageable) {
        return renewalRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    @Transactional
    public RenewalResponse confirmRenewal(Long id) {
        Renewal renewal = renewalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Renewal not found: " + id));

        if (renewal.getStatus() != Renewal.RenewalStatus.OFFER_GENERATED) {
            throw new IllegalStateException("Renewal must be in OFFER_GENERATED status to confirm");
        }

        renewal.setStatus(Renewal.RenewalStatus.PENDING_PAYMENT);
        renewal.setPaymentStatus("PENDING");

        Policy policy = renewal.getPolicy();
        policy.setStatus(Policy.PolicyStatus.RENEWED);
        policy.setCoverageAmount(renewal.getRenewalCoverage());
        policy.setPremiumAmount(renewal.getRenewalPremium());
        policy.setStartDate(renewal.getRenewalDate());
        policy.setEndDate(renewal.getRenewalDate().plusYears(policy.getPolicyDuration() != null ? policy.getPolicyDuration() : 1));
        policy.setPolicyVersion(policy.getPolicyVersion() + 1);
        policyRepository.save(policy);

        renewal.setStatus(Renewal.RenewalStatus.RENEWED);
        renewal.setPaymentStatus("PAID");

        return toResponse(renewalRepository.save(renewal));
    }

    @Transactional
    public RenewalResponse declineRenewal(Long id) {
        Renewal renewal = renewalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Renewal not found: " + id));
        renewal.setStatus(Renewal.RenewalStatus.NOT_RENEWED);
        return toResponse(renewalRepository.save(renewal));
    }

    private RenewalResponse toResponse(Renewal r) {
        Policy p = r.getPolicy();
        Customer c = r.getCustomer();
        return RenewalResponse.builder()
                .id(r.getId())
                .status(r.getStatus().name())
                .policyId(p.getId())
                .policyNumber(p.getPolicyNumber())
                .policyStatus(p.getStatus().name())
                .customerId(c.getId())
                .customerName(c.getFirstName() + " " + c.getLastName())
                .customerEmail(c.getEmail())
                .productName(p.getProduct().getProductName())
                .productCategory(p.getProduct().getCategory().name())
                .previousCoverage(r.getPreviousCoverage())
                .renewalCoverage(r.getRenewalCoverage())
                .previousPremium(r.getPreviousPremium())
                .renewalPremium(r.getRenewalPremium())
                .discount(r.getDiscount())
                .renewalDate(r.getRenewalDate())
                .expiryDate(r.getExpiryDate())
                .paymentStatus(r.getPaymentStatus())
                .reminderSent(r.getReminderSent())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
