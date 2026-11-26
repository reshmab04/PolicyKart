package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "insurance_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsuranceApplication {

    public enum ApplicationStatus {
        DRAFT, SUBMITTED, UNDERWRITING_PENDING, MANUAL_REVIEW, DOCUMENTS_REQUIRED, APPROVED, REJECTED, POLICY_ISSUED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String applicationNumber;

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

    @Column(columnDefinition = "TEXT")
    private String medicalDeclaration;

    @Column(columnDefinition = "TEXT")
    private String riskInformation;

    @Column(columnDefinition = "TEXT")
    private String previousInsurance;

    @Column(columnDefinition = "TEXT")
    private String previousClaimHistory;

    @Column(length = 20)
    private String kycStatus;

    private LocalDateTime submissionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_underwriter_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User assignedUnderwriter;

    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @Column(length = 1000)
    private String remarks;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
