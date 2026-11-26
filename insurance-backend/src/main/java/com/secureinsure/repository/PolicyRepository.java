package com.secureinsure.repository;

import com.secureinsure.entity.Policy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    Optional<Policy> findByPolicyNumber(String policyNumber);

    Page<Policy> findByCustomerId(Long customerId, Pageable pageable);

    Page<Policy> findByStatus(Policy.PolicyStatus status, Pageable pageable);

    List<Policy> findByCustomerIdAndStatus(Long customerId, Policy.PolicyStatus status);

    @Query("SELECT p FROM Policy p WHERE p.endDate BETWEEN :start AND :end AND p.status = 'ACTIVE'")
    List<Policy> findPoliciesExpiringBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countByStatus(Policy.PolicyStatus status);

    @Query("SELECT COALESCE(SUM(p.premiumAmount), 0) FROM Policy p WHERE p.status = 'ACTIVE'")
    java.math.BigDecimal getTotalActivePremium();
}
