package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "customer_kyc")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerKYC {

    public enum DocumentType {
        AADHAAR, PAN, PASSPORT, DRIVING_LICENSE, VOTER_ID
    }

    public enum KycStatus {
        PENDING, VERIFIED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DocumentType documentType;

    @Column(nullable = false, length = 50)
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private KycStatus kycStatus = KycStatus.PENDING;

    private LocalDate verificationDate;

    @Column(length = 500)
    private String verificationRemarks;
}
