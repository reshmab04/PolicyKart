package com.secureinsure.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDecisionRequest {

    @NotBlank(message = "Decision is required")
    private String decision;

    private String decisionReason;
    private String approvalConditions;
    private String reviewComments;
}
