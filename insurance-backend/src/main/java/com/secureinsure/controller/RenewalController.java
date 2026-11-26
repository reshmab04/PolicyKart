package com.secureinsure.controller;

import com.secureinsure.dto.request.RenewalOfferRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.RenewalResponse;
import com.secureinsure.service.RenewalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/renewals")
@RequiredArgsConstructor
public class RenewalController {

    private final RenewalService renewalService;

    @PostMapping("/generate-offer")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT')")
    public ResponseEntity<ApiResponse<RenewalResponse>> generateOffer(
            @Valid @RequestBody RenewalOfferRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Renewal offer generated",
                renewalService.generateOffer(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','FINANCE','QA')")
    public ResponseEntity<ApiResponse<Page<RenewalResponse>>> getAllRenewals(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Renewals fetched",
                renewalService.getAllRenewals(status,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RenewalResponse>> getRenewalById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Renewal fetched",
                renewalService.getRenewalById(id)));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<Page<RenewalResponse>>> getByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Renewals fetched",
                renewalService.getRenewalsByCustomer(customerId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<RenewalResponse>> confirmRenewal(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Renewal confirmed and policy renewed",
                renewalService.confirmRenewal(id)));
    }

    @PostMapping("/{id}/decline")
    public ResponseEntity<ApiResponse<RenewalResponse>> declineRenewal(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Renewal declined",
                renewalService.declineRenewal(id)));
    }
}
