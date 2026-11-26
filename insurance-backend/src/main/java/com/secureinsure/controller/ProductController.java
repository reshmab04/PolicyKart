package com.secureinsure.controller;

import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.PremiumBreakdownResponse;
import com.secureinsure.entity.InsuranceProduct;
import com.secureinsure.repository.InsuranceProductRepository;
import com.secureinsure.service.PremiumCalculationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final InsuranceProductRepository productRepository;
    private final PremiumCalculationService premiumService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<InsuranceProduct>>> getAllProducts(
            @RequestParam(required = false) InsuranceProduct.ProductCategory category) {
        List<InsuranceProduct> products;
        if (category != null) {
            products = productRepository.findByCategoryAndStatus(
                    category, InsuranceProduct.ProductStatus.ACTIVE);
        } else {
            products = productRepository.findByStatus(InsuranceProduct.ProductStatus.ACTIVE);
        }
        return ResponseEntity.ok(ApiResponse.<List<InsuranceProduct>>builder()
                .success(true).message("Products retrieved").data(products).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InsuranceProduct>> getProduct(@PathVariable Long id) {
        InsuranceProduct product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));
        return ResponseEntity.ok(ApiResponse.<InsuranceProduct>builder()
                .success(true).message("Product retrieved").data(product).build());
    }

    @GetMapping("/{id}/calculate-premium")
    public ResponseEntity<ApiResponse<PremiumBreakdownResponse>> calculatePremium(
            @PathVariable Long id,
            @RequestParam int customerAge,
            @RequestParam BigDecimal coverageAmount,
            @RequestParam(defaultValue = "1") int policyDuration,
            @RequestParam(defaultValue = "false") boolean hasRiders,
            @RequestParam(defaultValue = "false") boolean hasAddOns) {

        PremiumBreakdownResponse breakdown = premiumService.calculatePremium(
                id, customerAge, coverageAmount, policyDuration, hasRiders, hasAddOns);
        return ResponseEntity.ok(ApiResponse.<PremiumBreakdownResponse>builder()
                .success(true).message("Premium calculated").data(breakdown).build());
    }
}
