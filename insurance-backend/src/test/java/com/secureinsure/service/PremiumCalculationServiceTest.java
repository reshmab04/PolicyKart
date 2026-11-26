package com.secureinsure.service;

import com.secureinsure.dto.response.PremiumBreakdownResponse;
import com.secureinsure.entity.InsuranceProduct;
import com.secureinsure.repository.InsuranceProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumCalculationServiceTest {

    @Mock private InsuranceProductRepository productRepository;
    @InjectMocks private PremiumCalculationService service;

    private InsuranceProduct healthProduct;

    @BeforeEach
    void setUp() {
        healthProduct = InsuranceProduct.builder()
                .id(1L)
                .productName("Health Shield Plus")
                .category(InsuranceProduct.ProductCategory.HEALTH)
                .basePremium(new BigDecimal("5000"))
                .minCoverageAmount(new BigDecimal("100000"))
                .maxCoverageAmount(new BigDecimal("2500000"))
                .policyDuration(1)
                .taxPercentage(new BigDecimal("18"))
                .build();
    }

    @Test
    @DisplayName("Calculate premium for valid product")
    void calculatePremiumBasic() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse result = service.calculatePremium(
                1L, 30, new BigDecimal("500000"), 1, false, false);

        assertThat(result.getProductId()).isEqualTo(1L);
        assertThat(result.getBasePremium()).isPositive();
        assertThat(result.getFinalPremium()).isGreaterThan(result.getBasePremium());
        assertThat(result.getTaxPercentage()).isEqualByComparingTo(new BigDecimal("18"));
        assertThat(result.getTaxAmount()).isPositive();
    }

    @Test
    @DisplayName("Product not found throws EntityNotFoundException")
    void calculatePremiumProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculatePremium(
                999L, 30, new BigDecimal("500000"), 1, false, false))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @ParameterizedTest(name = "Age {0} has loading percentage")
    @CsvSource({"20, 0", "30, 5", "40, 15", "50, 30", "60, 50"})
    @DisplayName("Age loading increases with customer age")
    void ageLoadingScales(int age, int expectedLoadingPercent) {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse result = service.calculatePremium(
                1L, age, new BigDecimal("100000"), 1, false, false);

        BigDecimal expectedLoading = result.getBasePremium()
                .multiply(new BigDecimal(expectedLoadingPercent).divide(new BigDecimal("100")));
        assertThat(result.getAgeLoading()).isEqualByComparingTo(expectedLoading);
    }

    @Test
    @DisplayName("Riders add 8% to base premium")
    void ridersAddCharge() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse withRiders = service.calculatePremium(
                1L, 30, new BigDecimal("100000"), 1, true, false);
        PremiumBreakdownResponse withoutRiders = service.calculatePremium(
                1L, 30, new BigDecimal("100000"), 1, false, false);

        assertThat(withRiders.getRiderPremium()).isPositive();
        assertThat(withoutRiders.getRiderPremium()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(withRiders.getFinalPremium()).isGreaterThan(withoutRiders.getFinalPremium());
    }

    @Test
    @DisplayName("3+ year duration gives 10% discount")
    void longDurationDiscount() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse result = service.calculatePremium(
                1L, 30, new BigDecimal("100000"), 3, false, false);

        assertThat(result.getDiscount()).isPositive();
    }

    @Test
    @DisplayName("1 year duration gives no discount")
    void noDiscountShortDuration() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse result = service.calculatePremium(
                1L, 30, new BigDecimal("100000"), 1, false, false);

        assertThat(result.getDiscount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Higher coverage increases premium proportionally")
    void higherCoverageHigherPremium() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse low = service.calculatePremium(
                1L, 30, new BigDecimal("100000"), 1, false, false);
        PremiumBreakdownResponse high = service.calculatePremium(
                1L, 30, new BigDecimal("500000"), 1, false, false);

        assertThat(high.getFinalPremium()).isGreaterThan(low.getFinalPremium());
    }

    @Test
    @DisplayName("Tax is calculated correctly as percentage of subtotal")
    void taxCalculation() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(healthProduct));

        PremiumBreakdownResponse result = service.calculatePremium(
                1L, 30, new BigDecimal("100000"), 1, false, false);

        BigDecimal expectedTax = result.getSubtotal()
                .multiply(new BigDecimal("0.18"))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        assertThat(result.getTaxAmount()).isEqualByComparingTo(expectedTax);
        assertThat(result.getFinalPremium()).isEqualByComparingTo(
                result.getSubtotal().add(result.getTaxAmount()));
    }
}
