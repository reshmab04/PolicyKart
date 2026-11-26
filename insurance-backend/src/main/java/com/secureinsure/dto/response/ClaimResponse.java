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
public class ClaimResponse {
    private Long id;
    private String claimNumber;
    private String status;

    private Long policyId;
    private String policyNumber;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private String productName;
    private String productCategory;

    private String claimType;
    private String claimCategory;
    private LocalDate incidentDate;
    private LocalDateTime submissionDate;
    private String incidentLocation;
    private String incidentDescription;

    private BigDecimal claimAmount;
    private BigDecimal requestedAmount;
    private BigDecimal approvedAmount;

    private Long assignedOfficerId;
    private String assignedOfficerName;

    private String investigationNotes;
    private String fraudFlags;
    private String decision;
    private String rejectionReason;

    private String settlementMethod;
    private LocalDate settlementDate;
    private String paymentReference;
    private LocalDate closureDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
