package com.secureinsure.repository;

import com.secureinsure.entity.Renewal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RenewalRepository extends JpaRepository<Renewal, Long> {

    Page<Renewal> findByCustomerId(Long customerId, Pageable pageable);

    Page<Renewal> findByStatus(Renewal.RenewalStatus status, Pageable pageable);

    List<Renewal> findByPolicyId(Long policyId);

    long countByStatus(Renewal.RenewalStatus status);
}
