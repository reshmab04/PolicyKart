package com.secureinsure.controller;

import com.secureinsure.dto.request.ClaimDecisionRequest;
import com.secureinsure.dto.request.ClaimRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.ClaimResponse;
import com.secureinsure.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> submitClaim(
            @Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Claim submitted",
                claimService.submitClaim(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER','FINANCE','QA')")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getAllClaims(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Claims fetched",
                claimService.getAllClaims(status,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canAccessClaim(#id)")
    public ResponseEntity<ApiResponse<ClaimResponse>> getClaimById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Claim fetched",
                claimService.getClaimById(id)));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("@ownership.canAccessCustomer(#customerId)")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Claims fetched",
                claimService.getClaimsByCustomer(customerId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/policy/{policyId}")
    @PreAuthorize("@ownership.canAccessPolicy(#policyId)")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getByPolicy(
            @PathVariable Long policyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Claims fetched",
                claimService.getClaimsByPolicy(policyId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER')")
    public ResponseEntity<ApiResponse<Page<ClaimResponse>>> getClaimsQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Claims queue fetched",
                claimService.getClaimsQueue(
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @PostMapping("/{id}/investigate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> startInvestigation(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success("Investigation started",
                claimService.startInvestigation(id, notes)));
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> submitDecision(
            @PathVariable Long id,
            @Valid @RequestBody ClaimDecisionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Decision submitted",
                claimService.submitDecision(id, request)));
    }

    @PostMapping("/{id}/settle")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> settleClaim(
            @PathVariable Long id,
            @RequestParam(required = false) String method) {
        return ResponseEntity.ok(ApiResponse.success("Claim settled",
                claimService.settleClaim(id, method)));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER')")
    public ResponseEntity<ApiResponse<ClaimResponse>> closeClaim(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Claim closed",
                claimService.closeClaim(id)));
    }
}
