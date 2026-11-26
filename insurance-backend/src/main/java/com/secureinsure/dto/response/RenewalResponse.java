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
public class RenewalResponse {
    private Long id;
    private String status;

    private Long policyId;
    private String policyNumber;
    private String policyStatus;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private String productName;
    private String productCategory;

    private BigDecimal previousCoverage;
    private BigDecimal renewalCoverage;
    private BigDecimal previousPremium;
    private BigDecimal renewalPremium;
    private BigDecimal discount;

    private LocalDate renewalDate;
    private LocalDate expiryDate;
    private String paymentStatus;
    private Boolean reminderSent;

    private LocalDateTime createdAt;
}
