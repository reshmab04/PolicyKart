package com.secureinsure.repository;

import com.secureinsure.entity.ManualReview;
import com.secureinsure.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ManualReviewRepository extends JpaRepository<ManualReview, Long> {

    Page<ManualReview> findByStatus(ManualReview.ReviewStatus status, Pageable pageable);

    Page<ManualReview> findByAssignedReviewer(User reviewer, Pageable pageable);

    List<ManualReview> findByApplicationId(Long applicationId);

    Page<ManualReview> findByStatusIn(List<ManualReview.ReviewStatus> statuses, Pageable pageable);

    long countByStatus(ManualReview.ReviewStatus status);
}
