package com.secureinsure.controller;

import com.secureinsure.dto.request.ReviewDecisionRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.ReviewResponse;
import com.secureinsure.service.UnderwritingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/underwriting")
@RequiredArgsConstructor
public class UnderwritingController {

    private final UnderwritingService underwritingService;

    @GetMapping("/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER')")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getReviewQueue(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ReviewResponse> reviews = underwritingService.getReviewQueue(
                status, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(ApiResponse.success("Reviews fetched", reviews));
    }

    @GetMapping("/reviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Review fetched",
                underwritingService.getReviewById(id)));
    }

    @GetMapping("/reviews/application/{applicationId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER','QA')")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByApplication(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success("Reviews fetched",
                underwritingService.getReviewsByApplication(applicationId)));
    }

    @PostMapping("/reviews/{id}/decision")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','UNDERWRITER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> submitDecision(
            @PathVariable Long id,
            @Valid @RequestBody ReviewDecisionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Decision submitted",
                underwritingService.submitDecision(id, request)));
    }
}
