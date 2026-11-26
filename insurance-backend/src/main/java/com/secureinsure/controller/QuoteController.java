package com.secureinsure.controller;

import com.secureinsure.dto.request.QuoteRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.QuoteResponse;
import com.secureinsure.service.QuoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quotes")
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteService quoteService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<QuoteResponse>> generateQuote(
            @Valid @RequestBody QuoteRequest request) {
        QuoteResponse quote = quoteService.generateQuote(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<QuoteResponse>builder()
                        .success(true).message("Quote generated successfully").data(quote).build());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'AGENT', 'UNDERWRITER', 'QA')")
    public ResponseEntity<ApiResponse<Page<QuoteResponse>>> getAllQuotes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<QuoteResponse> quotes = quoteService.getAllQuotes(status,
                PageRequest.of(page, size, sort));

        return ResponseEntity.ok(ApiResponse.<Page<QuoteResponse>>builder()
                .success(true).message("Quotes retrieved").data(quotes).build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'AGENT', 'UNDERWRITER', 'QA', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<QuoteResponse>> getQuote(@PathVariable Long id) {
        QuoteResponse quote = quoteService.getQuoteById(id);
        return ResponseEntity.ok(ApiResponse.<QuoteResponse>builder()
                .success(true).message("Quote retrieved").data(quote).build());
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'AGENT', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<QuoteResponse>>> getCustomerQuotes(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<QuoteResponse> quotes = quoteService.getQuotesByCustomer(customerId,
                PageRequest.of(page, size, Sort.by("createdDate").descending()));
        return ResponseEntity.ok(ApiResponse.<Page<QuoteResponse>>builder()
                .success(true).message("Customer quotes retrieved").data(quotes).build());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'AGENT')")
    public ResponseEntity<ApiResponse<QuoteResponse>> updateStatus(
            @PathVariable Long id, @RequestParam String status) {
        QuoteResponse quote = quoteService.updateQuoteStatus(id, status);
        return ResponseEntity.ok(ApiResponse.<QuoteResponse>builder()
                .success(true).message("Quote status updated").data(quote).build());
    }
}
