package com.secureinsure.service;

import com.secureinsure.dto.response.DashboardStatsResponse;
import com.secureinsure.entity.*;
import com.secureinsure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final PolicyRepository policyRepository;
    private final ClaimRepository claimRepository;
    private final PaymentRepository paymentRepository;
    private final InsuranceApplicationRepository applicationRepository;
    private final QuoteRepository quoteRepository;
    private final RenewalRepository renewalRepository;

    public DashboardStatsResponse getAdminStats() {
        return DashboardStatsResponse.builder()
                .totalCustomers(customerRepository.count())
                .totalPolicies(policyRepository.count())
                .activePolicies(policyRepository.countByStatus(Policy.PolicyStatus.ACTIVE))
                .pendingApplications(applicationRepository.countByStatus(
                        InsuranceApplication.ApplicationStatus.SUBMITTED) +
                        applicationRepository.countByStatus(
                                InsuranceApplication.ApplicationStatus.UNDERWRITING_PENDING))
                .pendingClaims(claimRepository.countByStatus(Claim.ClaimStatus.SUBMITTED) +
                        claimRepository.countByStatus(Claim.ClaimStatus.UNDER_INVESTIGATION))
                .totalPremiumCollected(paymentRepository.getTotalSuccessfulPayments())
                .totalClaimSettled(claimRepository.getTotalSettledAmount())
                .upcomingRenewals(renewalRepository.countByStatus(Renewal.RenewalStatus.UPCOMING))
                .totalQuotes(quoteRepository.count())
                .build();
    }

    public DashboardStatsResponse getCustomerStats(Long customerId) {
        List<Policy> activePolicies = policyRepository.findByCustomerIdAndStatus(
                customerId, Policy.PolicyStatus.ACTIVE);
        return DashboardStatsResponse.builder()
                .activePolicies(activePolicies.size())
                .pendingClaims(claimRepository.countByStatus(Claim.ClaimStatus.SUBMITTED))
                .totalPolicies(policyRepository.findByCustomerId(customerId,
                        org.springframework.data.domain.Pageable.unpaged()).getTotalElements())
                .build();
    }

    public DashboardStatsResponse getUnderwriterStats() {
        return DashboardStatsResponse.builder()
                .pendingApplications(applicationRepository.countByStatus(
                        InsuranceApplication.ApplicationStatus.UNDERWRITING_PENDING))
                .manualReviewRequired(applicationRepository.countByStatus(
                        InsuranceApplication.ApplicationStatus.MANUAL_REVIEW))
                .documentsRequired(applicationRepository.countByStatus(
                        InsuranceApplication.ApplicationStatus.DOCUMENTS_REQUIRED))
                .build();
    }

    public DashboardStatsResponse getClaimsStats() {
        return DashboardStatsResponse.builder()
                .pendingClaims(claimRepository.countByStatus(Claim.ClaimStatus.SUBMITTED))
                .claimsUnderInvestigation(claimRepository.countByStatus(
                        Claim.ClaimStatus.UNDER_INVESTIGATION))
                .claimsApproved(claimRepository.countByStatus(Claim.ClaimStatus.APPROVED))
                .claimsRejected(claimRepository.countByStatus(Claim.ClaimStatus.REJECTED))
                .settlementPending(claimRepository.countByStatus(Claim.ClaimStatus.SETTLEMENT_PENDING))
                .totalClaimSettled(claimRepository.getTotalSettledAmount())
                .build();
    }
}
