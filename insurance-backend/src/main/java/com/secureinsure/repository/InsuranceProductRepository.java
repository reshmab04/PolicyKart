package com.secureinsure.repository;

import com.secureinsure.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {

    Optional<InsuranceProduct> findByProductCode(String productCode);

    List<InsuranceProduct> findByCategory(InsuranceProduct.ProductCategory category);

    List<InsuranceProduct> findByStatus(InsuranceProduct.ProductStatus status);

    List<InsuranceProduct> findByCategoryAndStatus(
            InsuranceProduct.ProductCategory category,
            InsuranceProduct.ProductStatus status);

    boolean existsByProductCode(String productCode);
}
