package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Claim {

    public enum ClaimStatus {
        DRAFT, SUBMITTED, PENDING_DOCUMENTS, UNDER_INVESTIGATION, MANUAL_REVIEW, APPROVED, REJECTED, SETTLEMENT_PENDING, SETTLED, CLOSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String claimNumber;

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

    @Column(length = 50)
    private String claimType;

    @Column(length = 50)
    private String claimCategory;

    private LocalDate incidentDate;

    private LocalDateTime submissionDate;

    @Column(length = 255)
    private String incidentLocation;

    @Column(columnDefinition = "TEXT")
    private String incidentDescription;

    @Column(precision = 12, scale = 2)
    private BigDecimal claimAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal requestedAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal approvedAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private ClaimStatus status = ClaimStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_officer_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User assignedOfficer;

    @Column(columnDefinition = "TEXT")
    private String investigationNotes;

    @Column(length = 255)
    private String fraudFlags;

    @Column(length = 50)
    private String decision;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(length = 50)
    private String settlementMethod;

    private LocalDate settlementDate;

    @Column(length = 50)
    private String paymentReference;

    private LocalDate closureDate;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
