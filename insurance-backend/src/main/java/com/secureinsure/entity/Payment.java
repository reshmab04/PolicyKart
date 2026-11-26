package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    public enum PaymentMethod {
        CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI
    }

    public enum PaymentStatus {
        INITIATED, PENDING, SUCCESSFUL, FAILED, CANCELLED, REFUNDED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String paymentReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Quote quote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Policy policy;

    @Column(length = 30)
    private String invoiceNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal paymentAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal premiumAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private PaymentMethod paymentMethod;

    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.INITIATED;

    @Column(length = 500)
    private String transactionResponse;

    @Column(length = 500)
    private String failureReason;

    @Builder.Default
    private Integer retryCount = 0;

    @Column(precision = 12, scale = 2)
    private BigDecimal refundAmount;

    private LocalDate refundDate;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
