package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    public enum NotificationType {
        REGISTRATION, KYC_STATUS, QUOTE_GENERATED, APPLICATION_SUBMITTED, MANUAL_REVIEW,
        DOCUMENTS_REQUESTED, APPLICATION_APPROVED, APPLICATION_REJECTED, POLICY_ISSUED,
        PAYMENT_SUCCESS, PAYMENT_FAILED, RENEWAL_REMINDER, CLAIM_SUBMITTED,
        CLAIM_STATUS_CHANGED, CLAIM_APPROVED, CLAIM_REJECTED, CLAIM_SETTLEMENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String message;

    @Column(length = 50)
    private String entityType;

    private Long entityId;

    @Column(name = "is_read")
    @Builder.Default
    private Boolean read = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
