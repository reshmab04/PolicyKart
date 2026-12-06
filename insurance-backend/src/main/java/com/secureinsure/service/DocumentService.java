package com.secureinsure.service;

import com.secureinsure.dto.response.DocumentResponse;
import com.secureinsure.entity.Customer;
import com.secureinsure.entity.Document;
import com.secureinsure.repository.CustomerRepository;
import com.secureinsure.repository.DocumentRepository;
import com.secureinsure.security.FileUploadValidator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final CustomerRepository customerRepository;
    private final FileUploadValidator fileUploadValidator;

    @Value("${app.upload.dir:${user.home}/policykart-uploads}")
    private String uploadDir;

    @Transactional
    public DocumentResponse uploadDocument(MultipartFile file, Long customerId,
                                           String documentType, Long applicationId,
                                           Long policyId, Long claimId, String uploadedBy) {
        fileUploadValidator.validate(file);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + customerId));

        Path uploadPath = Paths.get(uploadDir, customerId.toString());
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf('.'))
                : "";
        String storedFilename = UUID.randomUUID() + extension;

        Path targetPath = uploadPath.resolve(storedFilename);
        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Could not store file", e);
        }

        Document document = Document.builder()
                .customer(customer)
                .documentType(Document.DocumentType.valueOf(documentType))
                .fileName(originalFilename)
                .fileFormat(file.getContentType())
                .fileSize(file.getSize())
                .filePath(targetPath.toString())
                .applicationId(applicationId)
                .policyId(policyId)
                .claimId(claimId)
                .uploadedBy(uploadedBy)
                .build();

        Document saved = documentRepository.save(document);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getByCustomer(Long customerId) {
        return documentRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getByApplication(Long applicationId) {
        return documentRepository.findByApplicationId(applicationId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getByClaim(Long claimId) {
        return documentRepository.findByClaimId(claimId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getByPolicy(Long policyId) {
        return documentRepository.findByPolicyId(policyId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Resource downloadDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + documentId));

        Path filePath = Paths.get(document.getFilePath());
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File not found on disk: " + document.getFileName());
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read file", e);
        }
    }

    @Transactional(readOnly = true)
    public Document getDocumentEntity(Long documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + documentId));
    }

    @Transactional
    public DocumentResponse verifyDocument(Long documentId, String status, String remarks) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + documentId));
        document.setVerificationStatus(Document.VerificationStatus.valueOf(status));
        document.setVerificationRemarks(remarks);
        return toResponse(documentRepository.save(document));
    }

    @Transactional
    public void deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException("Document not found: " + documentId));

        try {
            Files.deleteIfExists(Paths.get(document.getFilePath()));
        } catch (IOException e) {
            // log but don't fail — DB cleanup is more important
        }
        documentRepository.delete(document);
    }

    private DocumentResponse toResponse(Document d) {
        return DocumentResponse.builder()
                .id(d.getId())
                .customerId(d.getCustomer() != null ? d.getCustomer().getId() : null)
                .applicationId(d.getApplicationId())
                .policyId(d.getPolicyId())
                .claimId(d.getClaimId())
                .documentType(d.getDocumentType().name())
                .fileName(d.getFileName())
                .fileFormat(d.getFileFormat())
                .fileSize(d.getFileSize())
                .uploadDate(d.getUploadDate())
                .uploadedBy(d.getUploadedBy())
                .verificationStatus(d.getVerificationStatus().name())
                .verificationRemarks(d.getVerificationRemarks())
                .build();
    }
}
