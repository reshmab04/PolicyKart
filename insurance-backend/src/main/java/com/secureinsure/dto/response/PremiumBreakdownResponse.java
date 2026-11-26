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
public class PremiumBreakdownResponse {
    private Long productId;
    private String productName;
    private BigDecimal coverageAmount;
    private int policyDuration;
    private int customerAge;
    private BigDecimal basePremium;
    private BigDecimal ageLoading;
    private BigDecimal riskLoading;
    private BigDecimal riderPremium;
    private BigDecimal addOnCharges;
    private BigDecimal discount;
    private BigDecimal subtotal;
    private BigDecimal taxPercentage;
    private BigDecimal taxAmount;
    private BigDecimal finalPremium;
}
