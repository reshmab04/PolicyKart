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
public class PaymentResponse {
    private Long id;
    private String paymentReference;
    private String invoiceNumber;
    private String status;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private Long policyId;
    private String policyNumber;

    private BigDecimal paymentAmount;
    private BigDecimal premiumAmount;
    private BigDecimal taxAmount;

    private String paymentMethod;
    private LocalDateTime paymentDate;

    private String transactionResponse;
    private String failureReason;
    private Integer retryCount;

    private BigDecimal refundAmount;
    private LocalDate refundDate;

    private LocalDateTime createdAt;
}
