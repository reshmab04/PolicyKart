package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product_coverages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductCoverage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private InsuranceProduct product;

    @Column(nullable = false, length = 150)
    private String coverageName;

    @Column(length = 500)
    private String coverageDescription;

    @Column(precision = 15, scale = 2)
    private BigDecimal coverageAmount;

    @Builder.Default
    private Boolean isIncluded = true;
}
