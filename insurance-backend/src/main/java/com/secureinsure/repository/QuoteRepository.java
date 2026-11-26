package com.secureinsure.repository;

import com.secureinsure.entity.Quote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {

    Optional<Quote> findByQuoteNumber(String quoteNumber);

    Page<Quote> findByCustomerId(Long customerId, Pageable pageable);

    List<Quote> findByCustomerIdAndStatus(Long customerId, Quote.QuoteStatus status);

    Page<Quote> findByStatus(Quote.QuoteStatus status, Pageable pageable);

    long countByStatus(Quote.QuoteStatus status);
}
