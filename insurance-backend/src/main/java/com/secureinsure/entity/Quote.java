package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Quote {

    public enum QuoteStatus {
        DRAFT, GENERATED, SUBMITTED, PENDING_REVIEW, APPROVED, REJECTED, EXPIRED, CONVERTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String quoteNumber;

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

    @Column(precision = 15, scale = 2)
    private BigDecimal coverageAmount;

    private Integer policyDuration;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer customerAge;

    @Column(columnDefinition = "TEXT")
    private String selectedRiders;

    @Column(columnDefinition = "TEXT")
    private String selectedAddOns;

    @Column(precision = 12, scale = 2)
    private BigDecimal deductible;

    @Column(precision = 5, scale = 2)
    private BigDecimal coPayment;

    @Column(precision = 12, scale = 2)
    private BigDecimal basePremium;

    @Column(precision = 12, scale = 2)
    private BigDecimal ageLoading;

    @Column(precision = 12, scale = 2)
    private BigDecimal riskLoading;

    @Column(precision = 12, scale = 2)
    private BigDecimal riderPremium;

    @Column(precision = 12, scale = 2)
    private BigDecimal addOnCharges;

    @Column(precision = 12, scale = 2)
    private BigDecimal discount;

    @Column(precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal finalPremium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private QuoteStatus status = QuoteStatus.DRAFT;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdDate;

    private LocalDate expiryDate;
}
