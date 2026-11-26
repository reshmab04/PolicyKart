package com.secureinsure.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClaimDecisionRequest {
    @NotBlank(message = "Decision is required")
    private String decision;

    private BigDecimal approvedAmount;
    private String rejectionReason;
    private String investigationNotes;
    private String settlementMethod;
}
