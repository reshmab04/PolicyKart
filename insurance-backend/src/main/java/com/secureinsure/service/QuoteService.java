package com.secureinsure.service;

import com.secureinsure.dto.request.QuoteRequest;
import com.secureinsure.dto.response.PremiumBreakdownResponse;
import com.secureinsure.dto.response.QuoteResponse;
import com.secureinsure.entity.Customer;
import com.secureinsure.entity.InsuranceProduct;
import com.secureinsure.entity.Quote;
import com.secureinsure.repository.CustomerRepository;
import com.secureinsure.repository.InsuranceProductRepository;
import com.secureinsure.repository.QuoteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository productRepository;
    private final PremiumCalculationService premiumCalculationService;

    @Transactional
    public QuoteResponse generateQuote(QuoteRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + request.getCustomerId()));

        InsuranceProduct product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + request.getProductId()));

        int duration = request.getPolicyDuration() != null ? request.getPolicyDuration() : 1;
        boolean hasRiders = Boolean.TRUE.equals(request.getHasRiders());
        boolean hasAddOns = Boolean.TRUE.equals(request.getHasAddOns());

        PremiumBreakdownResponse breakdown = premiumCalculationService.calculatePremium(
                product.getId(), request.getCustomerAge(), request.getCoverageAmount(),
                duration, hasRiders, hasAddOns);

        LocalDate start = request.getStartDate() != null ? request.getStartDate() : LocalDate.now().plusDays(7);
        LocalDate end = start.plusMonths(duration * 12L);

        Quote quote = Quote.builder()
                .quoteNumber("QT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .customer(customer)
                .product(product)
                .coverageAmount(request.getCoverageAmount())
                .policyDuration(duration)
                .startDate(start)
                .endDate(end)
                .customerAge(request.getCustomerAge())
                .deductible(request.getDeductible())
                .coPayment(request.getCoPayment())
                .basePremium(breakdown.getBasePremium())
                .ageLoading(breakdown.getAgeLoading())
                .riskLoading(breakdown.getRiskLoading())
                .riderPremium(breakdown.getRiderPremium())
                .addOnCharges(breakdown.getAddOnCharges())
                .discount(breakdown.getDiscount())
                .taxAmount(breakdown.getTaxAmount())
                .finalPremium(breakdown.getFinalPremium())
                .status(Quote.QuoteStatus.GENERATED)
                .expiryDate(LocalDate.now().plusDays(30))
                .build();

        Quote saved = quoteRepository.save(quote);
        return toResponse(saved);
    }

    public Page<QuoteResponse> getAllQuotes(String status, Pageable pageable) {
        Page<Quote> quotes;
        if (status != null && !status.isBlank()) {
            quotes = quoteRepository.findByStatus(Quote.QuoteStatus.valueOf(status), pageable);
        } else {
            quotes = quoteRepository.findAll(pageable);
        }
        return quotes.map(this::toResponse);
    }

    public QuoteResponse getQuoteById(Long id) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Quote not found: " + id));
        return toResponse(quote);
    }

    public Page<QuoteResponse> getQuotesByCustomer(Long customerId, Pageable pageable) {
        return quoteRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    @Transactional
    public QuoteResponse updateQuoteStatus(Long id, String newStatus) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Quote not found: " + id));
        quote.setStatus(Quote.QuoteStatus.valueOf(newStatus));
        return toResponse(quoteRepository.save(quote));
    }

    private QuoteResponse toResponse(Quote q) {
        return QuoteResponse.builder()
                .id(q.getId())
                .quoteNumber(q.getQuoteNumber())
                .status(q.getStatus().name())
                .customerId(q.getCustomer().getId())
                .customerName(q.getCustomer().getFirstName() + " " + q.getCustomer().getLastName())
                .customerEmail(q.getCustomer().getEmail())
                .productId(q.getProduct().getId())
                .productName(q.getProduct().getProductName())
                .productCategory(q.getProduct().getCategory().name())
                .coverageAmount(q.getCoverageAmount())
                .policyDuration(q.getPolicyDuration())
                .startDate(q.getStartDate())
                .endDate(q.getEndDate())
                .customerAge(q.getCustomerAge())
                .deductible(q.getDeductible())
                .coPayment(q.getCoPayment())
                .basePremium(q.getBasePremium())
                .ageLoading(q.getAgeLoading())
                .riskLoading(q.getRiskLoading())
                .riderPremium(q.getRiderPremium())
                .addOnCharges(q.getAddOnCharges())
                .discount(q.getDiscount())
                .taxAmount(q.getTaxAmount())
                .finalPremium(q.getFinalPremium())
                .createdDate(q.getCreatedDate())
                .expiryDate(q.getExpiryDate())
                .build();
    }
}
