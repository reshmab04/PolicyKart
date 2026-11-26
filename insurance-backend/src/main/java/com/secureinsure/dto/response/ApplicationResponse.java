package com.secureinsure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {
    private Long id;
    private String applicationNumber;
    private String status;

    private Long quoteId;
    private String quoteNumber;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private Long productId;
    private String productName;
    private String productCategory;

    private BigDecimal coverageAmount;
    private BigDecimal finalPremium;

    private String medicalDeclaration;
    private String riskInformation;
    private String previousInsurance;
    private String previousClaimHistory;
    private String kycStatus;

    private Integer riskScore;
    private String riskLevel;

    private String assignedUnderwriterName;
    private String remarks;

    private LocalDateTime submissionDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
