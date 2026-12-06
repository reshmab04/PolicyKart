package com.secureinsure.repository;

import com.secureinsure.entity.Customer;
import com.secureinsure.entity.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class DocumentRepositoryTest {

    @Autowired private DocumentRepository documentRepository;
    @Autowired private TestEntityManager entityManager;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = entityManager.persistAndFlush(Customer.builder()
                .customerId("CUS-DOC-001")
                .firstName("Doc")
                .lastName("Test")
                .email("doctest@test.com")
                .mobileNumber("9800000001")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Customer.Gender.MALE)
                .maritalStatus(Customer.MaritalStatus.SINGLE)
                .occupation("Engineer")
                .annualIncome(new BigDecimal("1200000"))
                .status(Customer.CustomerStatus.ACTIVE)
                .build());
    }

    @Test
    @DisplayName("Save and retrieve document")
    void saveAndRetrieve() {
        Document doc = Document.builder()
                .customer(customer)
                .documentType(Document.DocumentType.IDENTITY)
                .fileName("id-proof.pdf")
                .fileFormat("application/pdf")
                .fileSize(1024L)
                .filePath("/tmp/test/id-proof.pdf")
                .uploadedBy("admin")
                .build();

        Document saved = entityManager.persistAndFlush(doc);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVerificationStatus()).isEqualTo(Document.VerificationStatus.PENDING);
    }

    @Test
    @DisplayName("Find documents by customerId")
    void findByCustomerId() {
        entityManager.persistAndFlush(Document.builder()
                .customer(customer).documentType(Document.DocumentType.IDENTITY)
                .fileName("id.pdf").fileFormat("application/pdf").fileSize(1024L)
                .filePath("/tmp/test/id.pdf").uploadedBy("admin").build());

        entityManager.persistAndFlush(Document.builder()
                .customer(customer).documentType(Document.DocumentType.KYC)
                .fileName("kyc.pdf").fileFormat("application/pdf").fileSize(2048L)
                .filePath("/tmp/test/kyc.pdf").uploadedBy("admin").build());

        List<Document> docs = documentRepository.findByCustomerId(customer.getId());
        assertThat(docs).hasSize(2);
    }

    @Test
    @DisplayName("Find documents by applicationId")
    void findByApplicationId() {
        entityManager.persistAndFlush(Document.builder()
                .customer(customer).documentType(Document.DocumentType.APPLICATION)
                .fileName("app-doc.pdf").fileFormat("application/pdf").fileSize(1024L)
                .filePath("/tmp/test/app.pdf").applicationId(100L).uploadedBy("agent").build());

        List<Document> docs = documentRepository.findByApplicationId(100L);
        assertThat(docs).hasSize(1);
        assertThat(docs.get(0).getApplicationId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("Find documents by policyId")
    void findByPolicyId() {
        entityManager.persistAndFlush(Document.builder()
                .customer(customer).documentType(Document.DocumentType.POLICY)
                .fileName("policy.pdf").fileFormat("application/pdf").fileSize(1024L)
                .filePath("/tmp/test/policy.pdf").policyId(200L).uploadedBy("admin").build());

        List<Document> docs = documentRepository.findByPolicyId(200L);
        assertThat(docs).hasSize(1);
    }

    @Test
    @DisplayName("Find documents by claimId")
    void findByClaimId() {
        entityManager.persistAndFlush(Document.builder()
                .customer(customer).documentType(Document.DocumentType.CLAIM)
                .fileName("claim.pdf").fileFormat("application/pdf").fileSize(3072L)
                .filePath("/tmp/test/claim.pdf").claimId(300L).uploadedBy("agent").build());

        List<Document> docs = documentRepository.findByClaimId(300L);
        assertThat(docs).hasSize(1);
        assertThat(docs.get(0).getClaimId()).isEqualTo(300L);
    }

    @Test
    @DisplayName("Default verification status is PENDING")
    void defaultVerificationStatus() {
        Document doc = entityManager.persistAndFlush(Document.builder()
                .customer(customer).documentType(Document.DocumentType.SUPPORTING)
                .fileName("support.pdf").fileFormat("application/pdf").fileSize(512L)
                .filePath("/tmp/test/support.pdf").uploadedBy("admin").build());

        assertThat(doc.getVerificationStatus()).isEqualTo(Document.VerificationStatus.PENDING);
    }
}
