package com.secureinsure.controller;

import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.DocumentResponse;
import com.secureinsure.entity.Document;
import com.secureinsure.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER')")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("customerId") Long customerId,
            @RequestParam("documentType") String documentType,
            @RequestParam(value = "applicationId", required = false) Long applicationId,
            @RequestParam(value = "policyId", required = false) Long policyId,
            @RequestParam(value = "claimId", required = false) Long claimId,
            Authentication authentication) {

        DocumentResponse response = documentService.uploadDocument(
                file, customerId, documentType, applicationId, policyId, claimId,
                authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", response));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER','QA')")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success("Documents fetched",
                documentService.getByCustomer(customerId)));
    }

    @GetMapping("/application/{applicationId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','UNDERWRITER','QA')")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getByApplication(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success("Documents fetched",
                documentService.getByApplication(applicationId)));
    }

    @GetMapping("/claim/{claimId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','CLAIMS_OFFICER','QA')")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getByClaim(
            @PathVariable Long claimId) {
        return ResponseEntity.ok(ApiResponse.success("Documents fetched",
                documentService.getByClaim(claimId)));
    }

    @GetMapping("/policy/{policyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','QA')")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getByPolicy(
            @PathVariable Long policyId) {
        return ResponseEntity.ok(ApiResponse.success("Documents fetched",
                documentService.getByPolicy(policyId)));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AGENT','CUSTOMER','UNDERWRITER','CLAIMS_OFFICER','QA')")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Document doc = documentService.getDocumentEntity(id);
        Resource resource = documentService.downloadDocument(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        doc.getFileFormat() != null ? doc.getFileFormat() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getFileName() + "\"")
                .body(resource);
    }

    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<DocumentResponse>> verifyDocument(
            @PathVariable Long id,
            @RequestParam("status") String status,
            @RequestParam(value = "remarks", required = false) String remarks) {
        return ResponseEntity.ok(ApiResponse.success("Document verification updated",
                documentService.verifyDocument(id, status, remarks)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success("Document deleted"));
    }
}
