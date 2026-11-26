package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "manual_reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManualReview {

    public enum ReviewPriority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum ReviewStatus {
        PENDING, IN_PROGRESS, DOCUMENTS_REQUESTED, APPROVED, REJECTED, ESCALATED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private InsuranceApplication application;

    @Column(length = 50)
    private String reviewType;

    @Column(length = 500)
    private String triggerReason;

    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private ReviewPriority priority = ReviewPriority.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_reviewer_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User assignedReviewer;

    private LocalDateTime assignedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private ReviewStatus status = ReviewStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String reviewComments;

    @Column(length = 50)
    private String decision;

    @Column(length = 1000)
    private String decisionReason;

    @Column(length = 1000)
    private String approvalConditions;

    private LocalDateTime reviewTimestamp;

    @Column(length = 1000)
    private String escalationRemarks;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
