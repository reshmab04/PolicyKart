package com.secureinsure.service;

import com.secureinsure.dto.response.PremiumBreakdownResponse;
import com.secureinsure.entity.InsuranceProduct;
import com.secureinsure.repository.InsuranceProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * DEMONSTRATION RULES ONLY — not actual insurer pricing.
 */
@Service
@RequiredArgsConstructor
public class PremiumCalculationService {

    private final InsuranceProductRepository productRepository;

    public PremiumBreakdownResponse calculatePremium(
            Long productId, int customerAge, BigDecimal coverageAmount,
            int policyDuration, boolean hasRiders, boolean hasAddOns) {

        InsuranceProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));

        BigDecimal basePremium = calculateBasePremium(product, coverageAmount, policyDuration);
        BigDecimal ageLoading = calculateAgeLoading(basePremium, customerAge, product);
        BigDecimal riskLoading = calculateRiskLoading(basePremium, product);
        BigDecimal riderPremium = hasRiders ? calculateRiderPremium(basePremium) : BigDecimal.ZERO;
        BigDecimal addOnCharges = hasAddOns ? calculateAddOnCharges(basePremium) : BigDecimal.ZERO;
        BigDecimal discount = calculateDiscount(basePremium, policyDuration);

        BigDecimal subtotal = basePremium
                .add(ageLoading)
                .add(riskLoading)
                .add(riderPremium)
                .add(addOnCharges)
                .subtract(discount);

        BigDecimal taxRate = product.getTaxPercentage().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal taxAmount = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalPremium = subtotal.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        return PremiumBreakdownResponse.builder()
                .productId(productId)
                .productName(product.getProductName())
                .coverageAmount(coverageAmount)
                .policyDuration(policyDuration)
                .customerAge(customerAge)
                .basePremium(basePremium.setScale(2, RoundingMode.HALF_UP))
                .ageLoading(ageLoading.setScale(2, RoundingMode.HALF_UP))
                .riskLoading(riskLoading.setScale(2, RoundingMode.HALF_UP))
                .riderPremium(riderPremium.setScale(2, RoundingMode.HALF_UP))
                .addOnCharges(addOnCharges.setScale(2, RoundingMode.HALF_UP))
                .discount(discount.setScale(2, RoundingMode.HALF_UP))
                .subtotal(subtotal.setScale(2, RoundingMode.HALF_UP))
                .taxPercentage(product.getTaxPercentage())
                .taxAmount(taxAmount)
                .finalPremium(finalPremium)
                .build();
    }

    private BigDecimal calculateBasePremium(InsuranceProduct product, BigDecimal coverageAmount, int duration) {
        BigDecimal base = product.getBasePremium();
        BigDecimal coverageMultiplier = coverageAmount
                .divide(product.getMinCoverageAmount(), 4, RoundingMode.HALF_UP);
        BigDecimal durationMultiplier = BigDecimal.valueOf(duration)
                .divide(BigDecimal.valueOf(product.getPolicyDuration()), 4, RoundingMode.HALF_UP);
        return base.multiply(coverageMultiplier).multiply(durationMultiplier);
    }

    private BigDecimal calculateAgeLoading(BigDecimal basePremium, int age, InsuranceProduct product) {
        BigDecimal loadingPercent;
        if (age <= 25) {
            loadingPercent = new BigDecimal("0.00");
        } else if (age <= 35) {
            loadingPercent = new BigDecimal("0.05");
        } else if (age <= 45) {
            loadingPercent = new BigDecimal("0.15");
        } else if (age <= 55) {
            loadingPercent = new BigDecimal("0.30");
        } else {
            loadingPercent = new BigDecimal("0.50");
        }
        return basePremium.multiply(loadingPercent);
    }

    private BigDecimal calculateRiskLoading(BigDecimal basePremium, InsuranceProduct product) {
        BigDecimal riskPercent = switch (product.getCategory()) {
            case HEALTH -> new BigDecimal("0.10");
            case LIFE -> new BigDecimal("0.08");
            case TERM -> new BigDecimal("0.05");
            case MOTOR -> new BigDecimal("0.12");
            case TRAVEL -> new BigDecimal("0.07");
        };
        return basePremium.multiply(riskPercent);
    }

    private BigDecimal calculateRiderPremium(BigDecimal basePremium) {
        return basePremium.multiply(new BigDecimal("0.08"));
    }

    private BigDecimal calculateAddOnCharges(BigDecimal basePremium) {
        return basePremium.multiply(new BigDecimal("0.05"));
    }

    private BigDecimal calculateDiscount(BigDecimal basePremium, int duration) {
        BigDecimal discountPercent;
        if (duration >= 3) {
            discountPercent = new BigDecimal("0.10");
        } else if (duration >= 2) {
            discountPercent = new BigDecimal("0.05");
        } else {
            discountPercent = BigDecimal.ZERO;
        }
        return basePremium.multiply(discountPercent);
    }
}
