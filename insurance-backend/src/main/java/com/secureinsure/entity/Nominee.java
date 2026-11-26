package com.secureinsure.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "nominees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Nominee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    @Column(nullable = false, length = 200)
    private String fullName;

    @Column(nullable = false, length = 50)
    private String relationship;

    private LocalDate dateOfBirth;

    @Column(length = 15)
    private String contactNumber;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentage;

    @Column(length = 500)
    private String address;

    @Column(length = 200)
    private String guardianName;

    @Column(length = 50)
    private String guardianRelationship;
}
