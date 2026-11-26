package com.secureinsure.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RenewalOfferRequest {
    @NotNull(message = "Policy ID is required")
    private Long policyId;

    private BigDecimal renewalCoverage;

    private BigDecimal discount;
}
