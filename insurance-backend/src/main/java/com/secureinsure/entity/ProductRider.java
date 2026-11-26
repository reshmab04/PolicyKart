package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product_riders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private InsuranceProduct product;

    @Column(nullable = false, length = 150)
    private String riderName;

    @Column(length = 500)
    private String riderDescription;

    @Column(precision = 12, scale = 2)
    private BigDecimal riderPremium;

    @Builder.Default
    private Boolean isOptional = true;
}
