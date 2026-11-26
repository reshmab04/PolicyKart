package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "insurance_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsuranceProduct {

    public enum ProductCategory {
        HEALTH, LIFE, TERM, MOTOR, TRAVEL
    }

    public enum ProductStatus {
        ACTIVE, INACTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String productCode;

    @Column(nullable = false, length = 150)
    private String productName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ProductCategory category;

    @Column(length = 2000)
    private String description;

    @Column(length = 150)
    private String insuranceProvider;

    @Column(length = 50)
    private String coverageType;

    private Integer minAge;

    private Integer maxAge;

    @Column(precision = 15, scale = 2)
    private BigDecimal minCoverageAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal maxCoverageAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal basePremium;

    private Integer policyDuration;

    private Integer waitingPeriod;

    @Column(precision = 12, scale = 2)
    private BigDecimal deductible;

    @Column(precision = 5, scale = 2)
    private BigDecimal coPayment;

    @Column(precision = 5, scale = 2)
    private BigDecimal taxPercentage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;

    private LocalDate effectiveDate;

    private LocalDate expiryDate;

    @Column(length = 5000)
    private String termsAndConditions;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ProductCoverage> coverages = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ProductRider> riders = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
