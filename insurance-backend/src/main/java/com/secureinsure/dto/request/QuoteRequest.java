package com.secureinsure.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Coverage amount is required")
    @Min(value = 1, message = "Coverage amount must be positive")
    private BigDecimal coverageAmount;

    @Min(value = 1, message = "Policy duration must be at least 1")
    private Integer policyDuration;

    private LocalDate startDate;

    @NotNull(message = "Customer age is required")
    @Min(value = 1, message = "Customer age must be positive")
    private Integer customerAge;

    @Builder.Default
    private Boolean hasRiders = false;

    @Builder.Default
    private Boolean hasAddOns = false;

    private BigDecimal deductible;

    private BigDecimal coPayment;
}
