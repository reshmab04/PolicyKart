package com.secureinsure.service;

import com.secureinsure.dto.response.PolicyResponse;
import com.secureinsure.entity.*;
import com.secureinsure.repository.InsuranceApplicationRepository;
import com.secureinsure.repository.PolicyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final InsuranceApplicationRepository applicationRepository;

    @Transactional
    public PolicyResponse issuePolicy(Long applicationId) {
        InsuranceApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + applicationId));

        if (app.getStatus() != InsuranceApplication.ApplicationStatus.APPROVED) {
            throw new IllegalStateException("Application must be APPROVED to issue policy, current: " + app.getStatus());
        }

        Quote quote = app.getQuote();

        Policy policy = Policy.builder()
                .policyNumber("POL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .application(app)
                .quote(quote)
                .customer(app.getCustomer())
                .product(app.getProduct())
                .policyType(app.getProduct().getCategory().name())
                .planName(app.getProduct().getProductName())
                .coverageAmount(quote != null ? quote.getCoverageAmount() : null)
                .premiumAmount(quote != null ? quote.getFinalPremium() : null)
                .policyDuration(quote != null ? quote.getPolicyDuration() : 1)
                .startDate(quote != null && quote.getStartDate() != null ? quote.getStartDate() : LocalDate.now())
                .endDate(quote != null && quote.getEndDate() != null ? quote.getEndDate() : LocalDate.now().plusYears(1))
                .issueDate(LocalDate.now())
                .deductible(quote != null ? quote.getDeductible() : null)
                .coPayment(quote != null ? quote.getCoPayment() : null)
                .status(Policy.PolicyStatus.PENDING_PAYMENT)
                .paymentStatus(Policy.PaymentStatus.PENDING)
                .build();

        Policy saved = policyRepository.save(policy);

        app.setStatus(InsuranceApplication.ApplicationStatus.POLICY_ISSUED);
        applicationRepository.save(app);

        return toResponse(saved);
    }

    public Page<PolicyResponse> getAllPolicies(String status, Pageable pageable) {
        Page<Policy> policies;
        if (status != null && !status.isBlank()) {
            policies = policyRepository.findByStatus(Policy.PolicyStatus.valueOf(status), pageable);
        } else {
            policies = policyRepository.findAll(pageable);
        }
        return policies.map(this::toResponse);
    }

    public PolicyResponse getPolicyById(Long id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + id));
        return toResponse(policy);
    }

    public Page<PolicyResponse> getPoliciesByCustomer(Long customerId, Pageable pageable) {
        return policyRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    @Transactional
    public PolicyResponse activatePolicy(Long id) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + id));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setPaymentStatus(Policy.PaymentStatus.PAID);
        return toResponse(policyRepository.save(policy));
    }

    @Transactional
    public PolicyResponse cancelPolicy(Long id, String reason) {
        Policy policy = policyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + id));
        policy.setStatus(Policy.PolicyStatus.CANCELLED);
        return toResponse(policyRepository.save(policy));
    }

    public String generatePolicyCertificate(PolicyResponse p) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("                   POLICYKART\n");
        sb.append("            INSURANCE POLICY CERTIFICATE\n");
        sb.append("═══════════════════════════════════════════════════════════\n\n");
        sb.append("Policy Number  : ").append(p.getPolicyNumber()).append("\n");
        sb.append("Status         : ").append(p.getStatus()).append("\n");
        sb.append("Issue Date     : ").append(p.getIssueDate() != null ? p.getIssueDate() : "N/A").append("\n\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("                   POLICYHOLDER\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("Name           : ").append(p.getCustomerName()).append("\n");
        sb.append("Email          : ").append(p.getCustomerEmail()).append("\n\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("                   PLAN DETAILS\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("Product        : ").append(p.getProductName()).append("\n");
        sb.append("Category       : ").append(p.getProductCategory()).append("\n");
        sb.append("Plan           : ").append(p.getPlanName()).append("\n");
        sb.append("Type           : ").append(p.getPolicyType()).append("\n");
        sb.append("Duration       : ").append(p.getPolicyDuration()).append(" year(s)\n\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("                   COVERAGE & PREMIUM\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("Coverage Amount: ₹").append(p.getCoverageAmount()).append("\n");
        sb.append("Annual Premium : ₹").append(p.getPremiumAmount()).append("\n");
        if (p.getDeductible() != null) sb.append("Deductible     : ₹").append(p.getDeductible()).append("\n");
        if (p.getCoPayment() != null) sb.append("Co-payment     : ").append(p.getCoPayment()).append("%\n");
        sb.append("\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("                   POLICY PERIOD\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("Start Date     : ").append(p.getStartDate() != null ? p.getStartDate() : "N/A").append("\n");
        sb.append("End Date       : ").append(p.getEndDate() != null ? p.getEndDate() : "N/A").append("\n\n");
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("This is a system-generated document from PolicyKart.\n");
        sb.append("For queries, contact support@policykart.com\n");
        sb.append("═══════════════════════════════════════════════════════════\n");
        return sb.toString();
    }

    private PolicyResponse toResponse(Policy p) {
        return PolicyResponse.builder()
                .id(p.getId())
                .policyNumber(p.getPolicyNumber())
                .status(p.getStatus().name())
                .paymentStatus(p.getPaymentStatus() != null ? p.getPaymentStatus().name() : null)
                .applicationId(p.getApplication() != null ? p.getApplication().getId() : null)
                .applicationNumber(p.getApplication() != null ? p.getApplication().getApplicationNumber() : null)
                .quoteId(p.getQuote() != null ? p.getQuote().getId() : null)
                .quoteNumber(p.getQuote() != null ? p.getQuote().getQuoteNumber() : null)
                .customerId(p.getCustomer().getId())
                .customerName(p.getCustomer().getFirstName() + " " + p.getCustomer().getLastName())
                .customerEmail(p.getCustomer().getEmail())
                .productId(p.getProduct().getId())
                .productName(p.getProduct().getProductName())
                .productCategory(p.getProduct().getCategory().name())
                .policyType(p.getPolicyType())
                .planName(p.getPlanName())
                .coverageAmount(p.getCoverageAmount())
                .premiumAmount(p.getPremiumAmount())
                .policyDuration(p.getPolicyDuration())
                .startDate(p.getStartDate())
                .endDate(p.getEndDate())
                .issueDate(p.getIssueDate())
                .deductible(p.getDeductible())
                .coPayment(p.getCoPayment())
                .policyVersion(p.getPolicyVersion())
                .createdBy(p.getCreatedBy())
                .approvedBy(p.getApprovedBy())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
