package com.secureinsure.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ClaimRequest {
    @NotNull(message = "Policy ID is required")
    private Long policyId;

    @NotBlank(message = "Claim type is required")
    private String claimType;

    private String claimCategory;

    @NotNull(message = "Incident date is required")
    private LocalDate incidentDate;

    private String incidentLocation;

    @NotBlank(message = "Incident description is required")
    private String incidentDescription;

    @NotNull(message = "Requested amount is required")
    private BigDecimal requestedAmount;
}
