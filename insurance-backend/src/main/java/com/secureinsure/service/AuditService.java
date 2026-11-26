package com.secureinsure.service;

import com.secureinsure.dto.response.AuditLogResponse;
import com.secureinsure.entity.AuditLog;
import com.secureinsure.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(Long userId, String userEmail, String userRole,
                    String action, String entityType, Long entityId,
                    String oldValue, String newValue, String comments) {
        AuditLog entry = AuditLog.builder()
                .userId(userId)
                .userEmail(userEmail)
                .userRole(userRole)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .comments(comments)
                .actionResult("SUCCESS")
                .build();
        auditLogRepository.save(entry);
    }

    public Page<AuditLogResponse> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable)
                .map(this::toResponse);
    }

    public Page<AuditLogResponse> getLogsByEntity(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityType(entityType, pageable)
                .map(this::toResponse);
    }

    public Page<AuditLogResponse> getLogsByUser(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable)
                .map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog a) {
        return AuditLogResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .userEmail(a.getUserEmail())
                .userRole(a.getUserRole())
                .action(a.getAction())
                .entityType(a.getEntityType())
                .entityId(a.getEntityId())
                .oldValue(a.getOldValue())
                .newValue(a.getNewValue())
                .timestamp(a.getTimestamp())
                .ipAddress(a.getIpAddress())
                .comments(a.getComments())
                .actionResult(a.getActionResult())
                .build();
    }
}
