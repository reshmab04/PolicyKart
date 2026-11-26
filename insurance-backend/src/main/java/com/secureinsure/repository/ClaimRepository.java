package com.secureinsure.repository;

import com.secureinsure.entity.Claim;
import com.secureinsure.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClaimNumber(String claimNumber);

    Page<Claim> findByCustomerId(Long customerId, Pageable pageable);

    Page<Claim> findByPolicyId(Long policyId, Pageable pageable);

    Page<Claim> findByStatus(Claim.ClaimStatus status, Pageable pageable);

    Page<Claim> findByAssignedOfficer(User officer, Pageable pageable);

    Page<Claim> findByStatusIn(java.util.List<Claim.ClaimStatus> statuses, Pageable pageable);

    long countByStatus(Claim.ClaimStatus status);

    @Query("SELECT COALESCE(SUM(c.approvedAmount), 0) FROM Claim c WHERE c.status = 'SETTLED'")
    java.math.BigDecimal getTotalSettledAmount();
}
