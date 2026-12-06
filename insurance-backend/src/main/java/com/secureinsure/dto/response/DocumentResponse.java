package com.secureinsure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private Long customerId;
    private Long applicationId;
    private Long policyId;
    private Long claimId;
    private String documentType;
    private String fileName;
    private String fileFormat;
    private Long fileSize;
    private LocalDateTime uploadDate;
    private String uploadedBy;
    private String verificationStatus;
    private String verificationRemarks;
}
