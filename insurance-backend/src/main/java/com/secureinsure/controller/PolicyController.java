package com.secureinsure.controller;

import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.PolicyResponse;
import com.secureinsure.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @PostMapping("/issue/{applicationId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER')")
    public ResponseEntity<ApiResponse<PolicyResponse>> issuePolicy(@PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success("Policy issued successfully",
                policyService.issuePolicy(applicationId)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','UNDERWRITER','FINANCE','QA','CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getAllPolicies(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Policies fetched",
                policyService.getAllPolicies(status,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canAccessPolicy(#id)")
    public ResponseEntity<ApiResponse<PolicyResponse>> getPolicyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Policy fetched",
                policyService.getPolicyById(id)));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("@ownership.canAccessCustomer(#customerId)")
    public ResponseEntity<ApiResponse<Page<PolicyResponse>>> getByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Policies fetched",
                policyService.getPoliciesByCustomer(customerId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<PolicyResponse>> activatePolicy(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Policy activated",
                policyService.activatePolicy(id)));
    }

    @GetMapping("/{id}/document")
    @PreAuthorize("@ownership.canAccessPolicy(#id)")
    public ResponseEntity<byte[]> downloadPolicyDocument(@PathVariable Long id) {
        PolicyResponse policy = policyService.getPolicyById(id);
        String doc = policyService.generatePolicyCertificate(policy);
        byte[] bytes = doc.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Policy_" + policy.getPolicyNumber() + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .contentLength(bytes.length)
                .body(bytes);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<PolicyResponse>> cancelPolicy(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(ApiResponse.success("Policy cancelled",
                policyService.cancelPolicy(id, reason)));
    }
}
