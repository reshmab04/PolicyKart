package com.secureinsure.controller;

import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.DashboardStatsResponse;
import com.secureinsure.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getAdminDashboard() {
        DashboardStatsResponse stats = dashboardService.getAdminStats();
        return ResponseEntity.ok(ApiResponse.<DashboardStatsResponse>builder()
                .success(true).message("Admin dashboard stats").data(stats).build());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getCustomerDashboard(
            @PathVariable Long customerId) {
        DashboardStatsResponse stats = dashboardService.getCustomerStats(customerId);
        return ResponseEntity.ok(ApiResponse.<DashboardStatsResponse>builder()
                .success(true).message("Customer dashboard stats").data(stats).build());
    }

    @GetMapping("/underwriter")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'UNDERWRITER')")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getUnderwriterDashboard() {
        DashboardStatsResponse stats = dashboardService.getUnderwriterStats();
        return ResponseEntity.ok(ApiResponse.<DashboardStatsResponse>builder()
                .success(true).message("Underwriter dashboard stats").data(stats).build());
    }

    @GetMapping("/claims")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'CLAIMS_OFFICER')")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getClaimsDashboard() {
        DashboardStatsResponse stats = dashboardService.getClaimsStats();
        return ResponseEntity.ok(ApiResponse.<DashboardStatsResponse>builder()
                .success(true).message("Claims dashboard stats").data(stats).build());
    }
}
