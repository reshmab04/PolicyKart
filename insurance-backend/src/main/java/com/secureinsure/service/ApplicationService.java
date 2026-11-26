package com.secureinsure.service;

import com.secureinsure.dto.request.ApplicationRequest;
import com.secureinsure.dto.response.ApplicationResponse;
import com.secureinsure.entity.*;
import com.secureinsure.repository.InsuranceApplicationRepository;
import com.secureinsure.repository.QuoteRepository;
import com.secureinsure.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final InsuranceApplicationRepository applicationRepository;
    private final QuoteRepository quoteRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApplicationResponse submitApplication(ApplicationRequest request) {
        Quote quote = quoteRepository.findById(request.getQuoteId())
                .orElseThrow(() -> new EntityNotFoundException("Quote not found: " + request.getQuoteId()));

        if (quote.getStatus() != Quote.QuoteStatus.GENERATED && quote.getStatus() != Quote.QuoteStatus.APPROVED) {
            throw new IllegalStateException("Quote is not in a valid state for application: " + quote.getStatus());
        }

        InsuranceApplication application = InsuranceApplication.builder()
                .applicationNumber("APP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .quote(quote)
                .customer(quote.getCustomer())
                .product(quote.getProduct())
                .medicalDeclaration(request.getMedicalDeclaration())
                .riskInformation(request.getRiskInformation())
                .previousInsurance(request.getPreviousInsurance())
                .previousClaimHistory(request.getPreviousClaimHistory())
                .kycStatus("PENDING")
                .status(InsuranceApplication.ApplicationStatus.SUBMITTED)
                .submissionDate(LocalDateTime.now())
                .build();

        quote.setStatus(Quote.QuoteStatus.CONVERTED);
        quoteRepository.save(quote);

        InsuranceApplication saved = applicationRepository.save(application);
        return toResponse(saved);
    }

    public Page<ApplicationResponse> getAllApplications(String status, Pageable pageable) {
        Page<InsuranceApplication> apps;
        if (status != null && !status.isBlank()) {
            apps = applicationRepository.findByStatus(
                    InsuranceApplication.ApplicationStatus.valueOf(status), pageable);
        } else {
            apps = applicationRepository.findAll(pageable);
        }
        return apps.map(this::toResponse);
    }

    public ApplicationResponse getApplicationById(Long id) {
        InsuranceApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
        return toResponse(app);
    }

    public Page<ApplicationResponse> getApplicationsByCustomer(Long customerId, Pageable pageable) {
        return applicationRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getUnderwriterQueue(Pageable pageable) {
        List<InsuranceApplication.ApplicationStatus> statuses = List.of(
                InsuranceApplication.ApplicationStatus.SUBMITTED,
                InsuranceApplication.ApplicationStatus.UNDERWRITING_PENDING,
                InsuranceApplication.ApplicationStatus.MANUAL_REVIEW,
                InsuranceApplication.ApplicationStatus.DOCUMENTS_REQUIRED
        );
        return applicationRepository.findByStatusIn(statuses, pageable).map(this::toResponse);
    }

    @Transactional
    public ApplicationResponse assignUnderwriter(Long applicationId, Long underwriterId) {
        InsuranceApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + applicationId));

        User underwriter = userRepository.findById(underwriterId)
                .orElseThrow(() -> new EntityNotFoundException("Underwriter not found: " + underwriterId));

        if (underwriter.getRole() != User.Role.UNDERWRITER) {
            throw new IllegalArgumentException("User is not an underwriter");
        }

        app.setAssignedUnderwriter(underwriter);
        app.setStatus(InsuranceApplication.ApplicationStatus.UNDERWRITING_PENDING);
        return toResponse(applicationRepository.save(app));
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, String newStatus, String remarks) {
        InsuranceApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + id));
        app.setStatus(InsuranceApplication.ApplicationStatus.valueOf(newStatus));
        if (remarks != null) {
            app.setRemarks(remarks);
        }
        return toResponse(applicationRepository.save(app));
    }

    private ApplicationResponse toResponse(InsuranceApplication app) {
        String riskLevel = null;
        if (app.getRiskScore() != null) {
            if (app.getRiskScore() <= 30) riskLevel = "LOW";
            else if (app.getRiskScore() <= 60) riskLevel = "MEDIUM";
            else if (app.getRiskScore() <= 80) riskLevel = "HIGH";
            else riskLevel = "CRITICAL";
        }

        return ApplicationResponse.builder()
                .id(app.getId())
                .applicationNumber(app.getApplicationNumber())
                .status(app.getStatus().name())
                .quoteId(app.getQuote() != null ? app.getQuote().getId() : null)
                .quoteNumber(app.getQuote() != null ? app.getQuote().getQuoteNumber() : null)
                .customerId(app.getCustomer().getId())
                .customerName(app.getCustomer().getFirstName() + " " + app.getCustomer().getLastName())
                .customerEmail(app.getCustomer().getEmail())
                .productId(app.getProduct().getId())
                .productName(app.getProduct().getProductName())
                .productCategory(app.getProduct().getCategory().name())
                .coverageAmount(app.getQuote() != null ? app.getQuote().getCoverageAmount() : null)
                .finalPremium(app.getQuote() != null ? app.getQuote().getFinalPremium() : null)
                .medicalDeclaration(app.getMedicalDeclaration())
                .riskInformation(app.getRiskInformation())
                .previousInsurance(app.getPreviousInsurance())
                .previousClaimHistory(app.getPreviousClaimHistory())
                .kycStatus(app.getKycStatus())
                .riskScore(app.getRiskScore())
                .riskLevel(riskLevel)
                .assignedUnderwriterName(app.getAssignedUnderwriter() != null
                        ? app.getAssignedUnderwriter().getFirstName() + " " + app.getAssignedUnderwriter().getLastName()
                        : null)
                .remarks(app.getRemarks())
                .submissionDate(app.getSubmissionDate())
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
}
