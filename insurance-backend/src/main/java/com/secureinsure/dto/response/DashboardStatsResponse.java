package com.secureinsure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    @Builder.Default private long totalCustomers = 0;
    @Builder.Default private long totalPolicies = 0;
    @Builder.Default private long activePolicies = 0;
    @Builder.Default private long pendingApplications = 0;
    @Builder.Default private long manualReviewRequired = 0;
    @Builder.Default private long documentsRequired = 0;
    @Builder.Default private long pendingClaims = 0;
    @Builder.Default private long claimsUnderInvestigation = 0;
    @Builder.Default private long claimsApproved = 0;
    @Builder.Default private long claimsRejected = 0;
    @Builder.Default private long settlementPending = 0;
    @Builder.Default private long upcomingRenewals = 0;
    @Builder.Default private long totalQuotes = 0;
    @Builder.Default private BigDecimal totalPremiumCollected = BigDecimal.ZERO;
    @Builder.Default private BigDecimal totalClaimSettled = BigDecimal.ZERO;
}
