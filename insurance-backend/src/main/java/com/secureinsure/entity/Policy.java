package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {

    public enum PolicyStatus {
        PENDING_ISSUANCE, ACTIVE, PENDING_PAYMENT, SUSPENDED, CANCELLED, EXPIRED, RENEWED
    }

    public enum PaymentStatus {
        PENDING, PAID, OVERDUE, PARTIAL
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String policyNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private InsuranceApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Quote quote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private InsuranceProduct product;

    @Column(length = 50)
    private String policyType;

    @Column(length = 100)
    private String planName;

    @Column(precision = 15, scale = 2)
    private BigDecimal coverageAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal premiumAmount;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer policyDuration;

    private LocalDate issueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PolicyStatus status = PolicyStatus.PENDING_ISSUANCE;

    @Column(columnDefinition = "TEXT")
    private String riders;

    @Column(columnDefinition = "TEXT")
    private String addOns;

    @Column(precision = 12, scale = 2)
    private BigDecimal deductible;

    @Column(precision = 5, scale = 2)
    private BigDecimal coPayment;

    @Builder.Default
    private Integer policyVersion = 1;

    @Column(length = 100)
    private String createdBy;

    @Column(length = 100)
    private String approvedBy;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
