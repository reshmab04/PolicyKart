package com.secureinsure.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationRequest {

    @NotNull(message = "Quote ID is required")
    private Long quoteId;

    private String medicalDeclaration;
    private String riskInformation;
    private String previousInsurance;
    private String previousClaimHistory;
}
