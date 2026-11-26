package com.secureinsure.service;

import com.secureinsure.dto.request.ClaimDecisionRequest;
import com.secureinsure.dto.request.ClaimRequest;
import com.secureinsure.dto.response.ClaimResponse;
import com.secureinsure.entity.*;
import com.secureinsure.repository.ClaimRepository;
import com.secureinsure.repository.PolicyRepository;
import com.secureinsure.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final UserRepository userRepository;

    @Transactional
    public ClaimResponse submitClaim(ClaimRequest request) {
        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + request.getPolicyId()));

        if (policy.getStatus() != Policy.PolicyStatus.ACTIVE) {
            throw new IllegalStateException("Claims can only be filed on ACTIVE policies, current: " + policy.getStatus());
        }

        User officer = userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.CLAIMS_OFFICER && u.getActive())
                .findFirst().orElse(null);

        Claim claim = Claim.builder()
                .claimNumber("CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .policy(policy)
                .customer(policy.getCustomer())
                .claimType(request.getClaimType())
                .claimCategory(request.getClaimCategory())
                .incidentDate(request.getIncidentDate())
                .incidentLocation(request.getIncidentLocation())
                .incidentDescription(request.getIncidentDescription())
                .requestedAmount(request.getRequestedAmount())
                .claimAmount(request.getRequestedAmount())
                .submissionDate(LocalDateTime.now())
                .assignedOfficer(officer)
                .status(Claim.ClaimStatus.SUBMITTED)
                .build();

        return toResponse(claimRepository.save(claim));
    }

    public Page<ClaimResponse> getAllClaims(String status, Pageable pageable) {
        Page<Claim> claims;
        if (status != null && !status.isBlank()) {
            claims = claimRepository.findByStatus(Claim.ClaimStatus.valueOf(status), pageable);
        } else {
            claims = claimRepository.findAll(pageable);
        }
        return claims.map(this::toResponse);
    }

    public ClaimResponse getClaimById(Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));
        return toResponse(claim);
    }

    public Page<ClaimResponse> getClaimsByCustomer(Long customerId, Pageable pageable) {
        return claimRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    public Page<ClaimResponse> getClaimsByPolicy(Long policyId, Pageable pageable) {
        return claimRepository.findByPolicyId(policyId, pageable).map(this::toResponse);
    }

    public Page<ClaimResponse> getClaimsQueue(Pageable pageable) {
        List<Claim.ClaimStatus> queueStatuses = List.of(
                Claim.ClaimStatus.SUBMITTED,
                Claim.ClaimStatus.PENDING_DOCUMENTS,
                Claim.ClaimStatus.UNDER_INVESTIGATION,
                Claim.ClaimStatus.MANUAL_REVIEW
        );
        return claimRepository.findByStatusIn(queueStatuses, pageable).map(this::toResponse);
    }

    @Transactional
    public ClaimResponse startInvestigation(Long id, String notes) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));
        claim.setStatus(Claim.ClaimStatus.UNDER_INVESTIGATION);
        if (notes != null) {
            claim.setInvestigationNotes(notes);
        }
        return toResponse(claimRepository.save(claim));
    }

    @Transactional
    public ClaimResponse submitDecision(Long id, ClaimDecisionRequest request) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        claim.setDecision(request.getDecision());

        if (request.getInvestigationNotes() != null) {
            claim.setInvestigationNotes(request.getInvestigationNotes());
        }

        switch (request.getDecision().toUpperCase()) {
            case "APPROVE":
                claim.setStatus(Claim.ClaimStatus.APPROVED);
                claim.setApprovedAmount(request.getApprovedAmount() != null
                        ? request.getApprovedAmount() : claim.getRequestedAmount());
                break;
            case "REJECT":
                claim.setStatus(Claim.ClaimStatus.REJECTED);
                claim.setRejectionReason(request.getRejectionReason());
                break;
            case "REQUEST_DOCUMENTS":
                claim.setStatus(Claim.ClaimStatus.PENDING_DOCUMENTS);
                break;
            default:
                throw new IllegalArgumentException("Invalid decision: " + request.getDecision());
        }

        return toResponse(claimRepository.save(claim));
    }

    @Transactional
    public ClaimResponse settleClaim(Long id, String settlementMethod) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));

        if (claim.getStatus() != Claim.ClaimStatus.APPROVED) {
            throw new IllegalStateException("Claim must be APPROVED to settle, current: " + claim.getStatus());
        }

        claim.setStatus(Claim.ClaimStatus.SETTLED);
        claim.setSettlementMethod(settlementMethod != null ? settlementMethod : "BANK_TRANSFER");
        claim.setSettlementDate(LocalDate.now());
        claim.setPaymentReference("STL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return toResponse(claimRepository.save(claim));
    }

    @Transactional
    public ClaimResponse closeClaim(Long id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Claim not found: " + id));
        claim.setStatus(Claim.ClaimStatus.CLOSED);
        claim.setClosureDate(LocalDate.now());
        return toResponse(claimRepository.save(claim));
    }

    private ClaimResponse toResponse(Claim c) {
        Policy p = c.getPolicy();
        Customer cust = c.getCustomer();
        return ClaimResponse.builder()
                .id(c.getId())
                .claimNumber(c.getClaimNumber())
                .status(c.getStatus().name())
                .policyId(p.getId())
                .policyNumber(p.getPolicyNumber())
                .customerId(cust.getId())
                .customerName(cust.getFirstName() + " " + cust.getLastName())
                .customerEmail(cust.getEmail())
                .productName(p.getProduct().getProductName())
                .productCategory(p.getProduct().getCategory().name())
                .claimType(c.getClaimType())
                .claimCategory(c.getClaimCategory())
                .incidentDate(c.getIncidentDate())
                .submissionDate(c.getSubmissionDate())
                .incidentLocation(c.getIncidentLocation())
                .incidentDescription(c.getIncidentDescription())
                .claimAmount(c.getClaimAmount())
                .requestedAmount(c.getRequestedAmount())
                .approvedAmount(c.getApprovedAmount())
                .assignedOfficerId(c.getAssignedOfficer() != null ? c.getAssignedOfficer().getId() : null)
                .assignedOfficerName(c.getAssignedOfficer() != null
                        ? c.getAssignedOfficer().getFirstName() + " " + c.getAssignedOfficer().getLastName() : null)
                .investigationNotes(c.getInvestigationNotes())
                .fraudFlags(c.getFraudFlags())
                .decision(c.getDecision())
                .rejectionReason(c.getRejectionReason())
                .settlementMethod(c.getSettlementMethod())
                .settlementDate(c.getSettlementDate())
                .paymentReference(c.getPaymentReference())
                .closureDate(c.getClosureDate())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
