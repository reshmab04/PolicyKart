package com.secureinsure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {
    private Long id;
    private Long applicationId;
    private String applicationNumber;

    private String reviewType;
    private String triggerReason;
    private Integer riskScore;
    private String priority;
    private String status;

    private String assignedReviewerName;
    private LocalDateTime assignedDate;

    private String reviewComments;
    private String decision;
    private String decisionReason;
    private String approvalConditions;
    private LocalDateTime reviewTimestamp;

    private String escalationRemarks;
    private LocalDateTime createdAt;
}
