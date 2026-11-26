package com.secureinsure.controller;

import com.secureinsure.dto.request.ApplicationRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.ApplicationResponse;
import com.secureinsure.service.ApplicationService;
import com.secureinsure.service.UnderwritingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UnderwritingService underwritingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> submitApplication(
            @Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse response = applicationService.submitApplication(request);
        underwritingService.performAutomatedRiskScoring(response.getId());
        ApplicationResponse updated = applicationService.getApplicationById(response.getId());
        return ResponseEntity.ok(ApiResponse.success("Application submitted successfully", updated));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','UNDERWRITER','QA')")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getAllApplications(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ApplicationResponse> apps = applicationService.getAllApplications(
                status, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(ApiResponse.success("Applications fetched", apps));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','UNDERWRITER','QA','CUSTOMER')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Application fetched",
                applicationService.getApplicationById(id)));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Applications fetched",
                applicationService.getApplicationsByCustomer(customerId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER')")
    public ResponseEntity<ApiResponse<Page<ApplicationResponse>>> getUnderwriterQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Underwriter queue fetched",
                applicationService.getUnderwriterQueue(
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> assignUnderwriter(
            @PathVariable Long id,
            @RequestParam Long underwriterId) {
        return ResponseEntity.ok(ApiResponse.success("Underwriter assigned",
                applicationService.assignUnderwriter(id, underwriterId)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String remarks) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                applicationService.updateStatus(id, status, remarks)));
    }
}
