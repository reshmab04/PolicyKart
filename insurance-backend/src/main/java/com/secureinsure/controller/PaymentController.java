package com.secureinsure.controller;

import com.secureinsure.dto.request.PaymentRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.PaymentResponse;
import com.secureinsure.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment initiated",
                paymentService.initiatePayment(request)));
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully",
                paymentService.processPayment(id)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','FINANCE','QA')")
    public ResponseEntity<ApiResponse<Page<PaymentResponse>>> getAllPayments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Payments fetched",
                paymentService.getAllPayments(status,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canAccessPayment(#id)")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payment fetched",
                paymentService.getPaymentById(id)));
    }

    @GetMapping("/policy/{policyId}")
    @PreAuthorize("@ownership.canAccessPolicy(#policyId)")
    public ResponseEntity<ApiResponse<Page<PaymentResponse>>> getByPolicy(
            @PathVariable Long policyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Payments fetched",
                paymentService.getPaymentsByPolicy(policyId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("@ownership.canAccessCustomer(#customerId)")
    public ResponseEntity<ApiResponse<Page<PaymentResponse>>> getByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Payments fetched",
                paymentService.getPaymentsByCustomer(customerId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }
}
