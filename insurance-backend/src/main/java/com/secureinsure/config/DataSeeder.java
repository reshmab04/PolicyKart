package com.secureinsure.config;

import com.secureinsure.entity.*;
import com.secureinsure.repository.InsuranceProductRepository;
import com.secureinsure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final InsuranceProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
        }
        if (productRepository.count() == 0) {
            seedProducts();
        }
    }

    private void seedUsers() {
        log.info("Seeding demo users...");

        List<User> users = List.of(
            User.builder()
                .email("superadmin@cis.com").password(passwordEncoder.encode("Admin@123"))
                .firstName("Super").lastName("Admin").role(User.Role.SUPER_ADMIN).active(true).build(),
            User.builder()
                .email("admin@cis.com").password(passwordEncoder.encode("Admin@123"))
                .firstName("System").lastName("Admin").role(User.Role.ADMIN).active(true).build(),
            User.builder()
                .email("john.doe@email.com").password(passwordEncoder.encode("Customer@123"))
                .firstName("John").lastName("Doe").role(User.Role.CUSTOMER).active(true).build(),
            User.builder()
                .email("jane.smith@email.com").password(passwordEncoder.encode("Customer@123"))
                .firstName("Jane").lastName("Smith").role(User.Role.CUSTOMER).active(true).build(),
            User.builder()
                .email("agent@cis.com").password(passwordEncoder.encode("Agent@123"))
                .firstName("Rahul").lastName("Sharma").role(User.Role.AGENT).active(true).build(),
            User.builder()
                .email("underwriter@cis.com").password(passwordEncoder.encode("Under@123"))
                .firstName("Priya").lastName("Patel").role(User.Role.UNDERWRITER).active(true).build(),
            User.builder()
                .email("claims@cis.com").password(passwordEncoder.encode("Claims@123"))
                .firstName("Amit").lastName("Kumar").role(User.Role.CLAIMS_OFFICER).active(true).build(),
            User.builder()
                .email("finance@cis.com").password(passwordEncoder.encode("Finance@123"))
                .firstName("Neha").lastName("Gupta").role(User.Role.FINANCE).active(true).build(),
            User.builder()
                .email("qa@cis.com").password(passwordEncoder.encode("Tester@123"))
                .firstName("QA").lastName("Tester").role(User.Role.QA).active(true).build()
        );

        userRepository.saveAll(users);
        log.info("Seeded {} demo users", users.size());
    }

    private void seedProducts() {
        log.info("Seeding insurance products...");

        List<InsuranceProduct> products = List.of(
            InsuranceProduct.builder()
                .productCode("HEALTH-001").productName("SecureHealth Comprehensive")
                .category(InsuranceProduct.ProductCategory.HEALTH)
                .description("Comprehensive health insurance covering hospitalization, surgery, and critical illness. Includes cashless treatment at 5000+ network hospitals.")
                .insuranceProvider("SecureInsure Health").coverageType("Individual & Family")
                .minAge(18).maxAge(65)
                .minCoverageAmount(new BigDecimal("100000")).maxCoverageAmount(new BigDecimal("5000000"))
                .basePremium(new BigDecimal("8500")).policyDuration(12)
                .waitingPeriod(30).deductible(new BigDecimal("5000"))
                .coPayment(new BigDecimal("10")).taxPercentage(new BigDecimal("18"))
                .status(InsuranceProduct.ProductStatus.ACTIVE)
                .effectiveDate(LocalDate.of(2024, 1, 1))
                .expiryDate(LocalDate.of(2026, 12, 31))
                .termsAndConditions("Standard health insurance terms apply. Pre-existing conditions covered after 2-year waiting period. DEMONSTRATION RULES ONLY — not actual insurer pricing.")
                .build(),

            InsuranceProduct.builder()
                .productCode("LIFE-001").productName("SecureLife Protection Plan")
                .category(InsuranceProduct.ProductCategory.LIFE)
                .description("Life insurance plan with guaranteed returns and life cover. Provides financial security to your family with maturity benefits.")
                .insuranceProvider("SecureInsure Life").coverageType("Individual")
                .minAge(21).maxAge(55)
                .minCoverageAmount(new BigDecimal("500000")).maxCoverageAmount(new BigDecimal("20000000"))
                .basePremium(new BigDecimal("12000")).policyDuration(20)
                .waitingPeriod(0).deductible(BigDecimal.ZERO)
                .coPayment(BigDecimal.ZERO).taxPercentage(new BigDecimal("18"))
                .status(InsuranceProduct.ProductStatus.ACTIVE)
                .effectiveDate(LocalDate.of(2024, 1, 1))
                .expiryDate(LocalDate.of(2026, 12, 31))
                .termsAndConditions("Life insurance terms apply. Suicide clause for first year. DEMONSTRATION RULES ONLY.")
                .build(),

            InsuranceProduct.builder()
                .productCode("TERM-001").productName("SecureTerm Pure Protection")
                .category(InsuranceProduct.ProductCategory.TERM)
                .description("Pure term life insurance providing maximum coverage at the lowest premium. No maturity benefit — pure risk cover for your family's protection.")
                .insuranceProvider("SecureInsure Life").coverageType("Individual")
                .minAge(18).maxAge(60)
                .minCoverageAmount(new BigDecimal("2500000")).maxCoverageAmount(new BigDecimal("50000000"))
                .basePremium(new BigDecimal("5000")).policyDuration(30)
                .waitingPeriod(0).deductible(BigDecimal.ZERO)
                .coPayment(BigDecimal.ZERO).taxPercentage(new BigDecimal("18"))
                .status(InsuranceProduct.ProductStatus.ACTIVE)
                .effectiveDate(LocalDate.of(2024, 1, 1))
                .expiryDate(LocalDate.of(2026, 12, 31))
                .termsAndConditions("Term insurance terms apply. DEMONSTRATION RULES ONLY.")
                .build(),

            InsuranceProduct.builder()
                .productCode("MOTOR-001").productName("SecureMotor Comprehensive")
                .category(InsuranceProduct.ProductCategory.MOTOR)
                .description("Comprehensive motor insurance covering own damage, third-party liability, personal accident, and roadside assistance.")
                .insuranceProvider("SecureInsure General").coverageType("Vehicle")
                .minAge(18).maxAge(70)
                .minCoverageAmount(new BigDecimal("50000")).maxCoverageAmount(new BigDecimal("5000000"))
                .basePremium(new BigDecimal("6000")).policyDuration(12)
                .waitingPeriod(0).deductible(new BigDecimal("2000"))
                .coPayment(BigDecimal.ZERO).taxPercentage(new BigDecimal("18"))
                .status(InsuranceProduct.ProductStatus.ACTIVE)
                .effectiveDate(LocalDate.of(2024, 1, 1))
                .expiryDate(LocalDate.of(2026, 12, 31))
                .termsAndConditions("Motor insurance terms per IRDAI guidelines. DEMONSTRATION RULES ONLY.")
                .build(),

            InsuranceProduct.builder()
                .productCode("TRAVEL-001").productName("SecureTravel Global Cover")
                .category(InsuranceProduct.ProductCategory.TRAVEL)
                .description("International travel insurance covering medical emergencies, trip cancellation, baggage loss, and flight delays worldwide.")
                .insuranceProvider("SecureInsure General").coverageType("Individual & Family")
                .minAge(1).maxAge(70)
                .minCoverageAmount(new BigDecimal("250000")).maxCoverageAmount(new BigDecimal("10000000"))
                .basePremium(new BigDecimal("2500")).policyDuration(1)
                .waitingPeriod(0).deductible(new BigDecimal("1000"))
                .coPayment(BigDecimal.ZERO).taxPercentage(new BigDecimal("18"))
                .status(InsuranceProduct.ProductStatus.ACTIVE)
                .effectiveDate(LocalDate.of(2024, 1, 1))
                .expiryDate(LocalDate.of(2026, 12, 31))
                .termsAndConditions("Travel insurance terms apply. Adventure sports require add-on. DEMONSTRATION RULES ONLY.")
                .build()
        );

        productRepository.saveAll(products);
        log.info("Seeded {} insurance products", products.size());
    }
}
