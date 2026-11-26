package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "renewals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Renewal {

    public enum RenewalStatus {
        UPCOMING, INITIATED, OFFER_GENERATED, PENDING_CONFIRMATION, PENDING_PAYMENT, RENEWED, NOT_RENEWED, EXPIRED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @Column(precision = 15, scale = 2)
    private BigDecimal previousCoverage;

    @Column(precision = 15, scale = 2)
    private BigDecimal renewalCoverage;

    @Column(precision = 12, scale = 2)
    private BigDecimal previousPremium;

    @Column(precision = 12, scale = 2)
    private BigDecimal renewalPremium;

    private LocalDate renewalDate;

    private LocalDate expiryDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal discount;

    @Column(length = 20)
    private String paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private RenewalStatus status = RenewalStatus.UPCOMING;

    @Builder.Default
    private Boolean reminderSent = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
