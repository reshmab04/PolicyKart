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
public class PolicyResponse {
    private Long id;
    private String policyNumber;
    private String status;
    private String paymentStatus;

    private Long applicationId;
    private String applicationNumber;
    private Long quoteId;
    private String quoteNumber;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private Long productId;
    private String productName;
    private String productCategory;

    private String policyType;
    private String planName;
    private BigDecimal coverageAmount;
    private BigDecimal premiumAmount;
    private Integer policyDuration;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate issueDate;

    private BigDecimal deductible;
    private BigDecimal coPayment;
    private Integer policyVersion;

    private String createdBy;
    private String approvedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
