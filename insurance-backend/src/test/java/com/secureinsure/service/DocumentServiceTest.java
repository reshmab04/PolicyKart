package com.secureinsure.service;

import com.secureinsure.dto.response.DocumentResponse;
import com.secureinsure.entity.Customer;
import com.secureinsure.entity.Document;
import com.secureinsure.repository.CustomerRepository;
import com.secureinsure.repository.DocumentRepository;
import com.secureinsure.security.FileUploadValidator;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock private DocumentRepository documentRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private FileUploadValidator fileUploadValidator;
    @InjectMocks private DocumentService documentService;

    @TempDir Path tempDir;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(documentService, "uploadDir", tempDir.toString());

        testCustomer = Customer.builder()
                .id(1L)
                .customerId("CUS-001")
                .firstName("Test")
                .lastName("User")
                .build();
    }

    @Test
    @DisplayName("Upload document stores file and returns response")
    void uploadDocumentSuccess() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> {
            Document doc = inv.getArgument(0);
            doc.setId(1L);
            return doc;
        });

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "content".getBytes());

        DocumentResponse response = documentService.uploadDocument(
                file, 1L, "IDENTITY", null, null, null, "admin@cis.com");

        assertThat(response.getFileName()).isEqualTo("test.pdf");
        assertThat(response.getDocumentType()).isEqualTo("IDENTITY");
        assertThat(response.getCustomerId()).isEqualTo(1L);
        verify(fileUploadValidator).validate(file);
        verify(documentRepository).save(any(Document.class));
    }

    @Test
    @DisplayName("Upload document with nonexistent customer throws")
    void uploadDocumentCustomerNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "content".getBytes());

        assertThatThrownBy(() -> documentService.uploadDocument(
                file, 999L, "IDENTITY", null, null, null, "admin"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("Get documents by customer delegates to repository")
    void getByCustomer() {
        Document doc = Document.builder()
                .id(1L).customer(testCustomer)
                .documentType(Document.DocumentType.IDENTITY)
                .fileName("test.pdf").fileFormat("application/pdf").fileSize(1024L)
                .verificationStatus(Document.VerificationStatus.PENDING)
                .build();
        when(documentRepository.findByCustomerId(1L)).thenReturn(List.of(doc));

        List<DocumentResponse> result = documentService.getByCustomer(1L);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFileName()).isEqualTo("test.pdf");
    }

    @Test
    @DisplayName("Verify document updates status")
    void verifyDocument() {
        Document doc = Document.builder()
                .id(1L).customer(testCustomer)
                .documentType(Document.DocumentType.KYC)
                .fileName("kyc.pdf").fileFormat("application/pdf").fileSize(2048L)
                .verificationStatus(Document.VerificationStatus.PENDING)
                .build();

        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(Document.class))).thenReturn(doc);

        DocumentResponse response = documentService.verifyDocument(1L, "VERIFIED", "Looks good");
        assertThat(response.getVerificationStatus()).isEqualTo("VERIFIED");
    }

    @Test
    @DisplayName("Verify nonexistent document throws")
    void verifyDocumentNotFound() {
        when(documentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.verifyDocument(999L, "VERIFIED", "remarks"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("Delete document removes from repo")
    void deleteDocument() {
        Document doc = Document.builder()
                .id(1L).customer(testCustomer)
                .filePath(tempDir.resolve("nonexistent.pdf").toString())
                .build();
        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));

        documentService.deleteDocument(1L);
        verify(documentRepository).delete(doc);
    }
}
