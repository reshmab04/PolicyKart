package com.secureinsure.controller;

import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.AuditLogResponse;
import com.secureinsure.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','QA')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("Audit logs fetched",
                auditService.getAllLogs(PageRequest.of(page, size,
                        Sort.by(Sort.Direction.DESC, "timestamp")))));
    }

    @GetMapping("/entity/{entityType}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','QA')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getByEntity(
            @PathVariable String entityType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("Audit logs fetched",
                auditService.getLogsByEntity(entityType,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")))));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','QA')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("Audit logs fetched",
                auditService.getLogsByUser(userId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp")))));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<String>> createLog(
            @RequestParam Long userId,
            @RequestParam String userEmail,
            @RequestParam(required = false) String userRole,
            @RequestParam String action,
            @RequestParam String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String comments) {
        auditService.log(userId, userEmail, userRole, action, entityType, entityId, null, null, comments);
        return ResponseEntity.ok(ApiResponse.success("Audit log created"));
    }
}
