package com.secureinsure.repository;

import com.secureinsure.entity.InsuranceApplication;
import com.secureinsure.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InsuranceApplicationRepository extends JpaRepository<InsuranceApplication, Long> {

    Optional<InsuranceApplication> findByApplicationNumber(String applicationNumber);

    Page<InsuranceApplication> findByCustomerId(Long customerId, Pageable pageable);

    Page<InsuranceApplication> findByStatus(InsuranceApplication.ApplicationStatus status, Pageable pageable);

    Page<InsuranceApplication> findByAssignedUnderwriter(User underwriter, Pageable pageable);

    Page<InsuranceApplication> findByStatusIn(
            java.util.List<InsuranceApplication.ApplicationStatus> statuses, Pageable pageable);

    long countByStatus(InsuranceApplication.ApplicationStatus status);
}
