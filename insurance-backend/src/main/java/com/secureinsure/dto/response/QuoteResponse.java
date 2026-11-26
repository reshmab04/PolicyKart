package com.secureinsure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteResponse {
    private Long id;
    private String quoteNumber;
    private String status;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private Long productId;
    private String productName;
    private String productCategory;

    private BigDecimal coverageAmount;
    private Integer policyDuration;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer customerAge;

    private BigDecimal deductible;
    private BigDecimal coPayment;

    private BigDecimal basePremium;
    private BigDecimal ageLoading;
    private BigDecimal riskLoading;
    private BigDecimal riderPremium;
    private BigDecimal addOnCharges;
    private BigDecimal discount;
    private BigDecimal taxAmount;
    private BigDecimal finalPremium;

    private LocalDateTime createdDate;
    private LocalDate expiryDate;
}
