package com.secureinsure.service;

import com.secureinsure.dto.request.ReviewDecisionRequest;
import com.secureinsure.dto.response.ReviewResponse;
import com.secureinsure.entity.InsuranceApplication;
import com.secureinsure.entity.ManualReview;
import com.secureinsure.entity.User;
import com.secureinsure.repository.InsuranceApplicationRepository;
import com.secureinsure.repository.ManualReviewRepository;
import com.secureinsure.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UnderwritingService {

    private final ManualReviewRepository reviewRepository;
    private final InsuranceApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Transactional
    public int performAutomatedRiskScoring(Long applicationId) {
        InsuranceApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Application not found: " + applicationId));

        int score = 0;

        // Age-based scoring from quote
        if (app.getQuote() != null && app.getQuote().getCustomerAge() != null) {
            int age = app.getQuote().getCustomerAge();
            if (age < 25) score += 15;
            else if (age < 35) score += 5;
            else if (age < 45) score += 10;
            else if (age < 55) score += 20;
            else if (age < 65) score += 35;
            else score += 50;
        }

        // Medical declaration scoring
        if (app.getMedicalDeclaration() != null && !app.getMedicalDeclaration().isBlank()) {
            String medical = app.getMedicalDeclaration().toLowerCase();
            if (medical.contains("diabetes") || medical.contains("heart") || medical.contains("cancer")) {
                score += 25;
            } else if (medical.contains("asthma") || medical.contains("bp") || medical.contains("hypertension")) {
                score += 15;
            } else if (!medical.equals("none") && !medical.equals("nil") && !medical.equals("n/a")) {
                score += 10;
            }
        }

        // Previous claim history scoring
        if (app.getPreviousClaimHistory() != null && !app.getPreviousClaimHistory().isBlank()) {
            String claims = app.getPreviousClaimHistory().toLowerCase();
            if (claims.contains("multiple") || claims.contains("frequent")) {
                score += 20;
            } else if (!claims.equals("none") && !claims.equals("nil") && !claims.equals("n/a")) {
                score += 10;
            }
        }

        // Coverage amount scoring
        if (app.getQuote() != null && app.getQuote().getCoverageAmount() != null) {
            double coverage = app.getQuote().getCoverageAmount().doubleValue();
            if (coverage > 5000000) score += 15;
            else if (coverage > 2000000) score += 10;
            else if (coverage > 1000000) score += 5;
        }

        score = Math.min(score, 100);
        app.setRiskScore(score);

        if (score > 60) {
            app.setStatus(InsuranceApplication.ApplicationStatus.MANUAL_REVIEW);
            applicationRepository.save(app);
            createManualReview(app, score);
        } else {
            app.setStatus(InsuranceApplication.ApplicationStatus.APPROVED);
            applicationRepository.save(app);
        }

        return score;
    }

    private void createManualReview(InsuranceApplication app, int riskScore) {
        ManualReview.ReviewPriority priority;
        if (riskScore > 80) priority = ManualReview.ReviewPriority.CRITICAL;
        else if (riskScore > 70) priority = ManualReview.ReviewPriority.HIGH;
        else priority = ManualReview.ReviewPriority.MEDIUM;

        String triggerReason = riskScore > 80
                ? "Critical risk score (" + riskScore + ") - requires senior review"
                : "Elevated risk score (" + riskScore + ") - manual assessment needed";

        List<User> underwriters = userRepository.findByRole(User.Role.UNDERWRITER);
        User assignedReviewer = underwriters.isEmpty() ? null : underwriters.get(0);

        ManualReview review = ManualReview.builder()
                .application(app)
                .reviewType("RISK_ASSESSMENT")
                .triggerReason(triggerReason)
                .riskScore(riskScore)
                .priority(priority)
                .assignedReviewer(assignedReviewer)
                .assignedDate(assignedReviewer != null ? LocalDateTime.now() : null)
                .status(ManualReview.ReviewStatus.PENDING)
                .build();

        reviewRepository.save(review);

        if (assignedReviewer != null) {
            app.setAssignedUnderwriter(assignedReviewer);
            applicationRepository.save(app);
        }
    }

    public Page<ReviewResponse> getReviewQueue(String status, Pageable pageable) {
        Page<ManualReview> reviews;
        if (status != null && !status.isBlank()) {
            reviews = reviewRepository.findByStatus(ManualReview.ReviewStatus.valueOf(status), pageable);
        } else {
            reviews = reviewRepository.findAll(pageable);
        }
        return reviews.map(this::toResponse);
    }

    public ReviewResponse getReviewById(Long id) {
        ManualReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found: " + id));
        return toResponse(review);
    }

    public List<ReviewResponse> getReviewsByApplication(Long applicationId) {
        return reviewRepository.findByApplicationId(applicationId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReviewResponse submitDecision(Long reviewId, ReviewDecisionRequest request) {
        ManualReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review not found: " + reviewId));

        review.setDecision(request.getDecision());
        review.setDecisionReason(request.getDecisionReason());
        review.setApprovalConditions(request.getApprovalConditions());
        review.setReviewComments(request.getReviewComments());
        review.setReviewTimestamp(LocalDateTime.now());

        InsuranceApplication app = review.getApplication();

        switch (request.getDecision().toUpperCase()) {
            case "APPROVED" -> {
                review.setStatus(ManualReview.ReviewStatus.APPROVED);
                app.setStatus(InsuranceApplication.ApplicationStatus.APPROVED);
                app.setRemarks("Approved by underwriter: " + request.getDecisionReason());
            }
            case "REJECTED" -> {
                review.setStatus(ManualReview.ReviewStatus.REJECTED);
                app.setStatus(InsuranceApplication.ApplicationStatus.REJECTED);
                app.setRemarks("Rejected: " + request.getDecisionReason());
            }
            case "DOCUMENTS_REQUESTED" -> {
                review.setStatus(ManualReview.ReviewStatus.DOCUMENTS_REQUESTED);
                app.setStatus(InsuranceApplication.ApplicationStatus.DOCUMENTS_REQUIRED);
                app.setRemarks("Additional documents required: " + request.getDecisionReason());
            }
            case "ESCALATED" -> {
                review.setStatus(ManualReview.ReviewStatus.ESCALATED);
                review.setEscalationRemarks(request.getDecisionReason());
            }
            default -> throw new IllegalArgumentException("Invalid decision: " + request.getDecision());
        }

        applicationRepository.save(app);
        ManualReview saved = reviewRepository.save(review);
        return toResponse(saved);
    }

    private ReviewResponse toResponse(ManualReview r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .applicationId(r.getApplication().getId())
                .applicationNumber(r.getApplication().getApplicationNumber())
                .reviewType(r.getReviewType())
                .triggerReason(r.getTriggerReason())
                .riskScore(r.getRiskScore())
                .priority(r.getPriority().name())
                .status(r.getStatus().name())
                .assignedReviewerName(r.getAssignedReviewer() != null
                        ? r.getAssignedReviewer().getFirstName() + " " + r.getAssignedReviewer().getLastName()
                        : null)
                .assignedDate(r.getAssignedDate())
                .reviewComments(r.getReviewComments())
                .decision(r.getDecision())
                .decisionReason(r.getDecisionReason())
                .approvalConditions(r.getApprovalConditions())
                .reviewTimestamp(r.getReviewTimestamp())
                .escalationRemarks(r.getEscalationRemarks())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
