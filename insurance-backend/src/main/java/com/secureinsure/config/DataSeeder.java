package com.secureinsure.config;

import com.secureinsure.entity.*;
import com.secureinsure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final InsuranceProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final QuoteRepository quoteRepository;
    private final InsuranceApplicationRepository applicationRepository;
    private final ManualReviewRepository manualReviewRepository;
    private final PolicyRepository policyRepository;
    private final PaymentRepository paymentRepository;
    private final RenewalRepository renewalRepository;
    private final ClaimRepository claimRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
        }
        if (productRepository.count() == 0) {
            seedProducts();
        }
        if (customerRepository.count() == 0) {
            seedAllModules();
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

    private void seedAllModules() {
        log.info("Seeding comprehensive sample data for all modules...");

        List<User> users = userRepository.findAll();
        List<InsuranceProduct> products = productRepository.findAll();

        User johnUser = users.stream().filter(u -> u.getEmail().equals("john.doe@email.com")).findFirst().orElse(null);
        User janeUser = users.stream().filter(u -> u.getEmail().equals("jane.smith@email.com")).findFirst().orElse(null);
        User underwriter = users.stream().filter(u -> u.getEmail().equals("underwriter@cis.com")).findFirst().orElse(null);
        User claimsOfficer = users.stream().filter(u -> u.getEmail().equals("claims@cis.com")).findFirst().orElse(null);
        User admin = users.stream().filter(u -> u.getEmail().equals("admin@cis.com")).findFirst().orElse(null);
        User agent = users.stream().filter(u -> u.getEmail().equals("agent@cis.com")).findFirst().orElse(null);

        InsuranceProduct healthProduct = products.stream().filter(p -> p.getProductCode().equals("HEALTH-001")).findFirst().orElse(null);
        InsuranceProduct lifeProduct = products.stream().filter(p -> p.getProductCode().equals("LIFE-001")).findFirst().orElse(null);
        InsuranceProduct termProduct = products.stream().filter(p -> p.getProductCode().equals("TERM-001")).findFirst().orElse(null);
        InsuranceProduct motorProduct = products.stream().filter(p -> p.getProductCode().equals("MOTOR-001")).findFirst().orElse(null);
        InsuranceProduct travelProduct = products.stream().filter(p -> p.getProductCode().equals("TRAVEL-001")).findFirst().orElse(null);

        // --- Customers ---
        Customer customer1 = Customer.builder()
                .customerId("CUST-2024-001")
                .firstName("John").lastName("Doe")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Customer.Gender.MALE)
                .maritalStatus(Customer.MaritalStatus.MARRIED)
                .nationality("Indian").occupation("Software Engineer")
                .annualIncome(new BigDecimal("1800000"))
                .customerType("Individual")
                .mobileNumber("9876543210").alternateMobile("9876543211")
                .email("john.doe@email.com")
                .status(Customer.CustomerStatus.ACTIVE)
                .registrationDate(LocalDate.of(2024, 3, 10))
                .createdBy("agent@cis.com")
                .notes("Premium customer with multiple policies")
                .user(johnUser)
                .build();

        Customer customer2 = Customer.builder()
                .customerId("CUST-2024-002")
                .firstName("Jane").lastName("Smith")
                .dateOfBirth(LocalDate.of(1988, 9, 22))
                .gender(Customer.Gender.FEMALE)
                .maritalStatus(Customer.MaritalStatus.SINGLE)
                .nationality("Indian").occupation("Doctor")
                .annualIncome(new BigDecimal("2500000"))
                .customerType("Individual")
                .mobileNumber("9876543220")
                .email("jane.smith@email.com")
                .status(Customer.CustomerStatus.ACTIVE)
                .registrationDate(LocalDate.of(2024, 4, 5))
                .createdBy("agent@cis.com")
                .user(janeUser)
                .build();

        Customer customer3 = Customer.builder()
                .customerId("CUST-2024-003")
                .firstName("Rajesh").lastName("Verma")
                .dateOfBirth(LocalDate.of(1975, 12, 1))
                .gender(Customer.Gender.MALE)
                .maritalStatus(Customer.MaritalStatus.MARRIED)
                .nationality("Indian").occupation("Business Owner")
                .annualIncome(new BigDecimal("5000000"))
                .customerType("Individual")
                .mobileNumber("9876543230")
                .email("rajesh.verma@email.com")
                .status(Customer.CustomerStatus.ACTIVE)
                .registrationDate(LocalDate.of(2024, 1, 15))
                .createdBy("admin@cis.com")
                .notes("High-value customer")
                .build();

        Customer customer4 = Customer.builder()
                .customerId("CUST-2024-004")
                .firstName("Anita").lastName("Desai")
                .dateOfBirth(LocalDate.of(1995, 7, 18))
                .gender(Customer.Gender.FEMALE)
                .maritalStatus(Customer.MaritalStatus.SINGLE)
                .nationality("Indian").occupation("Teacher")
                .annualIncome(new BigDecimal("800000"))
                .customerType("Individual")
                .mobileNumber("9876543240")
                .email("anita.desai@email.com")
                .status(Customer.CustomerStatus.ACTIVE)
                .registrationDate(LocalDate.of(2024, 6, 20))
                .createdBy("agent@cis.com")
                .build();

        Customer customer5 = Customer.builder()
                .customerId("CUST-2024-005")
                .firstName("Vikram").lastName("Singh")
                .dateOfBirth(LocalDate.of(1982, 3, 25))
                .gender(Customer.Gender.MALE)
                .maritalStatus(Customer.MaritalStatus.MARRIED)
                .nationality("Indian").occupation("Manager")
                .annualIncome(new BigDecimal("1500000"))
                .customerType("Individual")
                .mobileNumber("9876543250")
                .email("vikram.singh@email.com")
                .status(Customer.CustomerStatus.INACTIVE)
                .registrationDate(LocalDate.of(2024, 2, 8))
                .createdBy("agent@cis.com")
                .notes("Policy expired, pending renewal")
                .build();

        customerRepository.saveAll(List.of(customer1, customer2, customer3, customer4, customer5));

        // --- Addresses ---
        addAddresses(customer1, "42 MG Road", "Apt 301", "Bangalore", "Karnataka", "560001",
                "15 Residency Road", null, "Bangalore", "Karnataka", "560025");
        addAddresses(customer2, "78 Park Street", "Floor 2", "Mumbai", "Maharashtra", "400001",
                null, null, null, null, null);
        addAddresses(customer3, "123 Civil Lines", null, "Delhi", "Delhi", "110001",
                "456 Sector 15", null, "Noida", "Uttar Pradesh", "201301");
        addAddresses(customer4, "56 Anna Nagar", "Block B", "Chennai", "Tamil Nadu", "600040",
                null, null, null, null, null);
        addAddresses(customer5, "90 Banjara Hills", null, "Hyderabad", "Telangana", "500034",
                null, null, null, null, null);

        customerRepository.saveAll(List.of(customer1, customer2, customer3, customer4, customer5));

        // --- KYC Documents ---
        addKyc(customer1, CustomerKYC.DocumentType.AADHAAR, "XXXX-XXXX-1234", CustomerKYC.KycStatus.VERIFIED, LocalDate.of(2024, 3, 12));
        addKyc(customer1, CustomerKYC.DocumentType.PAN, "ABCDE1234F", CustomerKYC.KycStatus.VERIFIED, LocalDate.of(2024, 3, 12));
        addKyc(customer2, CustomerKYC.DocumentType.AADHAAR, "XXXX-XXXX-5678", CustomerKYC.KycStatus.VERIFIED, LocalDate.of(2024, 4, 7));
        addKyc(customer2, CustomerKYC.DocumentType.PASSPORT, "J1234567", CustomerKYC.KycStatus.VERIFIED, LocalDate.of(2024, 4, 7));
        addKyc(customer3, CustomerKYC.DocumentType.PAN, "FGHIJ5678K", CustomerKYC.KycStatus.VERIFIED, LocalDate.of(2024, 1, 20));
        addKyc(customer3, CustomerKYC.DocumentType.DRIVING_LICENSE, "DL-0420241234567", CustomerKYC.KycStatus.VERIFIED, LocalDate.of(2024, 1, 20));
        addKyc(customer4, CustomerKYC.DocumentType.AADHAAR, "XXXX-XXXX-9012", CustomerKYC.KycStatus.PENDING, null);
        addKyc(customer5, CustomerKYC.DocumentType.VOTER_ID, "ABC1234567", CustomerKYC.KycStatus.REJECTED, LocalDate.of(2024, 2, 15));

        customerRepository.saveAll(List.of(customer1, customer2, customer3, customer4, customer5));

        // --- Nominees ---
        addNominee(customer1, "Priya Doe", "Spouse", LocalDate.of(1992, 8, 10), "9876543212", new BigDecimal("70.00"));
        addNominee(customer1, "Arjun Doe", "Son", LocalDate.of(2018, 2, 14), null, new BigDecimal("30.00"));
        addNominee(customer2, "Meera Smith", "Mother", LocalDate.of(1960, 1, 5), "9876543221", new BigDecimal("100.00"));
        addNominee(customer3, "Sunita Verma", "Spouse", LocalDate.of(1978, 6, 30), "9876543231", new BigDecimal("50.00"));
        addNominee(customer3, "Rohan Verma", "Son", LocalDate.of(2005, 11, 8), null, new BigDecimal("50.00"));
        addNominee(customer4, "Suresh Desai", "Father", LocalDate.of(1965, 4, 12), "9876543241", new BigDecimal("100.00"));

        customerRepository.saveAll(List.of(customer1, customer2, customer3, customer4, customer5));

        // --- Quotes ---
        Quote quote1 = Quote.builder()
                .quoteNumber("QT-2024-001").customer(customer1).product(healthProduct)
                .coverageAmount(new BigDecimal("500000")).policyDuration(12)
                .startDate(LocalDate.of(2024, 4, 1)).endDate(LocalDate.of(2025, 3, 31))
                .customerAge(34).deductible(new BigDecimal("5000")).coPayment(new BigDecimal("10"))
                .basePremium(new BigDecimal("8500")).ageLoading(new BigDecimal("850"))
                .riskLoading(new BigDecimal("0")).riderPremium(new BigDecimal("1200"))
                .addOnCharges(new BigDecimal("500")).discount(new BigDecimal("1000"))
                .taxAmount(new BigDecimal("1809")).finalPremium(new BigDecimal("11859"))
                .status(Quote.QuoteStatus.CONVERTED)
                .expiryDate(LocalDate.of(2024, 5, 1))
                .build();

        Quote quote2 = Quote.builder()
                .quoteNumber("QT-2024-002").customer(customer2).product(lifeProduct)
                .coverageAmount(new BigDecimal("5000000")).policyDuration(20)
                .startDate(LocalDate.of(2024, 5, 1)).endDate(LocalDate.of(2044, 4, 30))
                .customerAge(36).deductible(BigDecimal.ZERO).coPayment(BigDecimal.ZERO)
                .basePremium(new BigDecimal("12000")).ageLoading(new BigDecimal("2400"))
                .riskLoading(new BigDecimal("600")).riderPremium(new BigDecimal("0"))
                .addOnCharges(new BigDecimal("0")).discount(new BigDecimal("1500"))
                .taxAmount(new BigDecimal("2430")).finalPremium(new BigDecimal("15930"))
                .status(Quote.QuoteStatus.CONVERTED)
                .expiryDate(LocalDate.of(2024, 6, 1))
                .build();

        Quote quote3 = Quote.builder()
                .quoteNumber("QT-2024-003").customer(customer3).product(termProduct)
                .coverageAmount(new BigDecimal("10000000")).policyDuration(25)
                .startDate(LocalDate.of(2024, 2, 1)).endDate(LocalDate.of(2049, 1, 31))
                .customerAge(49).deductible(BigDecimal.ZERO).coPayment(BigDecimal.ZERO)
                .basePremium(new BigDecimal("5000")).ageLoading(new BigDecimal("3500"))
                .riskLoading(new BigDecimal("1000")).riderPremium(new BigDecimal("800"))
                .addOnCharges(new BigDecimal("0")).discount(new BigDecimal("500"))
                .taxAmount(new BigDecimal("1764")).finalPremium(new BigDecimal("11564"))
                .status(Quote.QuoteStatus.CONVERTED)
                .expiryDate(LocalDate.of(2024, 3, 1))
                .build();

        Quote quote4 = Quote.builder()
                .quoteNumber("QT-2024-004").customer(customer1).product(motorProduct)
                .coverageAmount(new BigDecimal("800000")).policyDuration(12)
                .startDate(LocalDate.of(2024, 6, 1)).endDate(LocalDate.of(2025, 5, 31))
                .customerAge(34).deductible(new BigDecimal("2000")).coPayment(BigDecimal.ZERO)
                .basePremium(new BigDecimal("6000")).ageLoading(new BigDecimal("0"))
                .riskLoading(new BigDecimal("300")).riderPremium(new BigDecimal("0"))
                .addOnCharges(new BigDecimal("1500")).discount(new BigDecimal("780"))
                .taxAmount(new BigDecimal("1263.60")).finalPremium(new BigDecimal("8283.60"))
                .status(Quote.QuoteStatus.CONVERTED)
                .expiryDate(LocalDate.of(2024, 7, 1))
                .build();

        Quote quote5 = Quote.builder()
                .quoteNumber("QT-2024-005").customer(customer4).product(travelProduct)
                .coverageAmount(new BigDecimal("1000000")).policyDuration(1)
                .startDate(LocalDate.of(2024, 8, 1)).endDate(LocalDate.of(2024, 8, 31))
                .customerAge(29).deductible(new BigDecimal("1000")).coPayment(BigDecimal.ZERO)
                .basePremium(new BigDecimal("2500")).ageLoading(new BigDecimal("0"))
                .riskLoading(new BigDecimal("0")).riderPremium(new BigDecimal("0"))
                .addOnCharges(new BigDecimal("800")).discount(new BigDecimal("330"))
                .taxAmount(new BigDecimal("534.60")).finalPremium(new BigDecimal("3504.60"))
                .status(Quote.QuoteStatus.APPROVED)
                .expiryDate(LocalDate.of(2024, 9, 1))
                .build();

        Quote quote6 = Quote.builder()
                .quoteNumber("QT-2024-006").customer(customer5).product(healthProduct)
                .coverageAmount(new BigDecimal("300000")).policyDuration(12)
                .startDate(LocalDate.of(2024, 3, 1)).endDate(LocalDate.of(2025, 2, 28))
                .customerAge(42).deductible(new BigDecimal("5000")).coPayment(new BigDecimal("10"))
                .basePremium(new BigDecimal("8500")).ageLoading(new BigDecimal("1700"))
                .riskLoading(new BigDecimal("425")).riderPremium(new BigDecimal("0"))
                .addOnCharges(new BigDecimal("0")).discount(new BigDecimal("0"))
                .taxAmount(new BigDecimal("1912.50")).finalPremium(new BigDecimal("12537.50"))
                .status(Quote.QuoteStatus.EXPIRED)
                .expiryDate(LocalDate.of(2024, 4, 1))
                .build();

        Quote quote7 = Quote.builder()
                .quoteNumber("QT-2024-007").customer(customer2).product(healthProduct)
                .coverageAmount(new BigDecimal("1000000")).policyDuration(12)
                .startDate(LocalDate.of(2024, 7, 1)).endDate(LocalDate.of(2025, 6, 30))
                .customerAge(36).deductible(new BigDecimal("5000")).coPayment(new BigDecimal("10"))
                .basePremium(new BigDecimal("8500")).ageLoading(new BigDecimal("1020"))
                .riskLoading(new BigDecimal("0")).riderPremium(new BigDecimal("2000"))
                .addOnCharges(new BigDecimal("0")).discount(new BigDecimal("1150"))
                .taxAmount(new BigDecimal("1866.60")).finalPremium(new BigDecimal("12236.60"))
                .status(Quote.QuoteStatus.PENDING_REVIEW)
                .expiryDate(LocalDate.of(2024, 8, 1))
                .build();

        quoteRepository.saveAll(List.of(quote1, quote2, quote3, quote4, quote5, quote6, quote7));

        // --- Insurance Applications ---
        InsuranceApplication app1 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-001").quote(quote1).customer(customer1).product(healthProduct)
                .medicalDeclaration("{\"smoker\":false,\"preExisting\":\"None\",\"familyHistory\":\"Diabetes\"}")
                .riskInformation("{\"riskLevel\":\"Low\",\"bmi\":24.5}")
                .kycStatus("VERIFIED")
                .submissionDate(LocalDateTime.of(2024, 3, 20, 10, 30))
                .assignedUnderwriter(underwriter).riskScore(25)
                .status(InsuranceApplication.ApplicationStatus.POLICY_ISSUED)
                .remarks("Approved after underwriting review. Low risk profile.")
                .build();

        InsuranceApplication app2 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-002").quote(quote2).customer(customer2).product(lifeProduct)
                .medicalDeclaration("{\"smoker\":false,\"preExisting\":\"None\",\"familyHistory\":\"None\"}")
                .riskInformation("{\"riskLevel\":\"Low\",\"bmi\":22.0}")
                .kycStatus("VERIFIED")
                .submissionDate(LocalDateTime.of(2024, 4, 15, 14, 0))
                .assignedUnderwriter(underwriter).riskScore(15)
                .status(InsuranceApplication.ApplicationStatus.POLICY_ISSUED)
                .remarks("Excellent health profile. Auto-approved.")
                .build();

        InsuranceApplication app3 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-003").quote(quote3).customer(customer3).product(termProduct)
                .medicalDeclaration("{\"smoker\":true,\"preExisting\":\"Hypertension\",\"familyHistory\":\"Heart Disease\"}")
                .riskInformation("{\"riskLevel\":\"High\",\"bmi\":28.5}")
                .previousInsurance("{\"provider\":\"OtherInsure\",\"policyNo\":\"OI-123456\"}")
                .previousClaimHistory("{\"claims\":1,\"totalAmount\":50000}")
                .kycStatus("VERIFIED")
                .submissionDate(LocalDateTime.of(2024, 1, 25, 9, 15))
                .assignedUnderwriter(underwriter).riskScore(72)
                .status(InsuranceApplication.ApplicationStatus.POLICY_ISSUED)
                .remarks("Approved with additional premium loading due to health risks.")
                .build();

        InsuranceApplication app4 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-004").quote(quote4).customer(customer1).product(motorProduct)
                .riskInformation("{\"vehicleType\":\"Sedan\",\"vehicleAge\":2,\"ncb\":20}")
                .kycStatus("VERIFIED")
                .submissionDate(LocalDateTime.of(2024, 5, 20, 11, 45))
                .assignedUnderwriter(underwriter).riskScore(18)
                .status(InsuranceApplication.ApplicationStatus.POLICY_ISSUED)
                .remarks("Motor policy approved. No claims bonus applied.")
                .build();

        InsuranceApplication app5 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-005").quote(quote5).customer(customer4).product(travelProduct)
                .riskInformation("{\"destination\":\"Europe\",\"duration\":30,\"adventureSports\":false}")
                .kycStatus("PENDING")
                .submissionDate(LocalDateTime.of(2024, 7, 10, 16, 30))
                .riskScore(10)
                .status(InsuranceApplication.ApplicationStatus.MANUAL_REVIEW)
                .remarks("Pending KYC verification before approval.")
                .build();

        InsuranceApplication app6 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-006").quote(quote7).customer(customer2).product(healthProduct)
                .medicalDeclaration("{\"smoker\":false,\"preExisting\":\"Asthma\",\"familyHistory\":\"None\"}")
                .riskInformation("{\"riskLevel\":\"Medium\",\"bmi\":23.0}")
                .kycStatus("VERIFIED")
                .submissionDate(LocalDateTime.of(2024, 7, 5, 10, 0))
                .assignedUnderwriter(underwriter).riskScore(45)
                .status(InsuranceApplication.ApplicationStatus.UNDERWRITING_PENDING)
                .remarks("Pre-existing condition requires underwriter review.")
                .build();

        InsuranceApplication app7 = InsuranceApplication.builder()
                .applicationNumber("APP-2024-007").customer(customer5).product(healthProduct)
                .medicalDeclaration("{\"smoker\":true,\"preExisting\":\"Diabetes\",\"familyHistory\":\"Cancer\"}")
                .riskInformation("{\"riskLevel\":\"Very High\",\"bmi\":32.0}")
                .kycStatus("REJECTED")
                .submissionDate(LocalDateTime.of(2024, 2, 20, 13, 0))
                .assignedUnderwriter(underwriter).riskScore(88)
                .status(InsuranceApplication.ApplicationStatus.REJECTED)
                .remarks("Application rejected due to high risk factors and failed KYC.")
                .build();

        applicationRepository.saveAll(List.of(app1, app2, app3, app4, app5, app6, app7));

        // --- Manual Reviews ---
        ManualReview review1 = ManualReview.builder()
                .application(app3).reviewType("Medical Underwriting")
                .triggerReason("High risk score (72) with pre-existing conditions and smoking history")
                .riskScore(72).priority(ManualReview.ReviewPriority.HIGH)
                .assignedReviewer(underwriter)
                .assignedDate(LocalDateTime.of(2024, 1, 26, 9, 0))
                .status(ManualReview.ReviewStatus.APPROVED)
                .reviewComments("Reviewed medical history. Hypertension is controlled with medication. Smoker surcharge applied.")
                .decision("APPROVED_WITH_CONDITIONS")
                .decisionReason("Risk acceptable with additional premium loading of 20%")
                .approvalConditions("Annual health checkup mandatory. Smoking cessation program recommended.")
                .reviewTimestamp(LocalDateTime.of(2024, 1, 28, 15, 30))
                .build();

        ManualReview review2 = ManualReview.builder()
                .application(app5).reviewType("KYC Verification")
                .triggerReason("KYC documents pending verification for travel insurance")
                .riskScore(10).priority(ManualReview.ReviewPriority.MEDIUM)
                .assignedReviewer(underwriter)
                .assignedDate(LocalDateTime.of(2024, 7, 11, 10, 0))
                .status(ManualReview.ReviewStatus.IN_PROGRESS)
                .reviewComments("Waiting for Aadhaar verification to complete.")
                .build();

        ManualReview review3 = ManualReview.builder()
                .application(app7).reviewType("Risk Assessment")
                .triggerReason("Extremely high risk score (88) with multiple risk factors")
                .riskScore(88).priority(ManualReview.ReviewPriority.CRITICAL)
                .assignedReviewer(underwriter)
                .assignedDate(LocalDateTime.of(2024, 2, 21, 9, 0))
                .status(ManualReview.ReviewStatus.REJECTED)
                .reviewComments("Multiple high-risk factors: smoking, diabetes, family history of cancer. BMI 32 indicates obesity.")
                .decision("REJECTED")
                .decisionReason("Cumulative risk too high for standard coverage. Referred to specialized high-risk pool.")
                .reviewTimestamp(LocalDateTime.of(2024, 2, 23, 11, 0))
                .build();

        ManualReview review4 = ManualReview.builder()
                .application(app6).reviewType("Medical Underwriting")
                .triggerReason("Pre-existing asthma condition requires medical review")
                .riskScore(45).priority(ManualReview.ReviewPriority.MEDIUM)
                .assignedReviewer(underwriter)
                .assignedDate(LocalDateTime.of(2024, 7, 6, 10, 0))
                .status(ManualReview.ReviewStatus.PENDING)
                .build();

        manualReviewRepository.saveAll(List.of(review1, review2, review3, review4));

        // --- Policies ---
        Policy policy1 = Policy.builder()
                .policyNumber("POL-2024-001").application(app1).quote(quote1)
                .customer(customer1).product(healthProduct)
                .policyType("Health").planName("SecureHealth Comprehensive")
                .coverageAmount(new BigDecimal("500000")).premiumAmount(new BigDecimal("11859"))
                .paymentStatus(Policy.PaymentStatus.PAID)
                .startDate(LocalDate.of(2024, 4, 1)).endDate(LocalDate.of(2025, 3, 31))
                .policyDuration(12).issueDate(LocalDate.of(2024, 3, 25))
                .status(Policy.PolicyStatus.ACTIVE)
                .riders("Critical Illness Cover").deductible(new BigDecimal("5000"))
                .coPayment(new BigDecimal("10"))
                .createdBy("underwriter@cis.com").approvedBy("underwriter@cis.com")
                .build();

        Policy policy2 = Policy.builder()
                .policyNumber("POL-2024-002").application(app2).quote(quote2)
                .customer(customer2).product(lifeProduct)
                .policyType("Life").planName("SecureLife Protection Plan")
                .coverageAmount(new BigDecimal("5000000")).premiumAmount(new BigDecimal("15930"))
                .paymentStatus(Policy.PaymentStatus.PAID)
                .startDate(LocalDate.of(2024, 5, 1)).endDate(LocalDate.of(2044, 4, 30))
                .policyDuration(240).issueDate(LocalDate.of(2024, 4, 20))
                .status(Policy.PolicyStatus.ACTIVE)
                .deductible(BigDecimal.ZERO).coPayment(BigDecimal.ZERO)
                .createdBy("underwriter@cis.com").approvedBy("underwriter@cis.com")
                .build();

        Policy policy3 = Policy.builder()
                .policyNumber("POL-2024-003").application(app3).quote(quote3)
                .customer(customer3).product(termProduct)
                .policyType("Term").planName("SecureTerm Pure Protection")
                .coverageAmount(new BigDecimal("10000000")).premiumAmount(new BigDecimal("11564"))
                .paymentStatus(Policy.PaymentStatus.PAID)
                .startDate(LocalDate.of(2024, 2, 1)).endDate(LocalDate.of(2049, 1, 31))
                .policyDuration(300).issueDate(LocalDate.of(2024, 1, 30))
                .status(Policy.PolicyStatus.ACTIVE)
                .riders("Accidental Death Benefit")
                .deductible(BigDecimal.ZERO).coPayment(BigDecimal.ZERO)
                .createdBy("underwriter@cis.com").approvedBy("underwriter@cis.com")
                .build();

        Policy policy4 = Policy.builder()
                .policyNumber("POL-2024-004").application(app4).quote(quote4)
                .customer(customer1).product(motorProduct)
                .policyType("Motor").planName("SecureMotor Comprehensive")
                .coverageAmount(new BigDecimal("800000")).premiumAmount(new BigDecimal("8283.60"))
                .paymentStatus(Policy.PaymentStatus.PAID)
                .startDate(LocalDate.of(2024, 6, 1)).endDate(LocalDate.of(2025, 5, 31))
                .policyDuration(12).issueDate(LocalDate.of(2024, 5, 25))
                .status(Policy.PolicyStatus.ACTIVE)
                .addOns("Roadside Assistance, Zero Depreciation")
                .deductible(new BigDecimal("2000")).coPayment(BigDecimal.ZERO)
                .createdBy("underwriter@cis.com").approvedBy("underwriter@cis.com")
                .build();

        Policy policy5 = Policy.builder()
                .policyNumber("POL-2024-005")
                .customer(customer5).product(healthProduct)
                .policyType("Health").planName("SecureHealth Comprehensive")
                .coverageAmount(new BigDecimal("300000")).premiumAmount(new BigDecimal("10500"))
                .paymentStatus(Policy.PaymentStatus.OVERDUE)
                .startDate(LocalDate.of(2023, 3, 1)).endDate(LocalDate.of(2024, 2, 29))
                .policyDuration(12).issueDate(LocalDate.of(2023, 2, 25))
                .status(Policy.PolicyStatus.EXPIRED)
                .deductible(new BigDecimal("5000")).coPayment(new BigDecimal("10"))
                .createdBy("agent@cis.com").approvedBy("underwriter@cis.com")
                .build();

        policyRepository.saveAll(List.of(policy1, policy2, policy3, policy4, policy5));

        // --- Payments ---
        Payment pay1 = Payment.builder()
                .paymentReference("PAY-2024-001").customer(customer1).quote(quote1).policy(policy1)
                .invoiceNumber("INV-2024-001")
                .paymentAmount(new BigDecimal("11859")).premiumAmount(new BigDecimal("10050"))
                .taxAmount(new BigDecimal("1809"))
                .paymentMethod(Payment.PaymentMethod.UPI)
                .paymentDate(LocalDateTime.of(2024, 3, 25, 10, 15))
                .status(Payment.PaymentStatus.SUCCESSFUL)
                .transactionResponse("{\"upiRef\":\"UPI123456789\",\"status\":\"SUCCESS\"}")
                .build();

        Payment pay2 = Payment.builder()
                .paymentReference("PAY-2024-002").customer(customer2).quote(quote2).policy(policy2)
                .invoiceNumber("INV-2024-002")
                .paymentAmount(new BigDecimal("15930")).premiumAmount(new BigDecimal("13500"))
                .taxAmount(new BigDecimal("2430"))
                .paymentMethod(Payment.PaymentMethod.NET_BANKING)
                .paymentDate(LocalDateTime.of(2024, 4, 20, 14, 30))
                .status(Payment.PaymentStatus.SUCCESSFUL)
                .transactionResponse("{\"bankRef\":\"NB987654321\",\"bank\":\"HDFC\",\"status\":\"SUCCESS\"}")
                .build();

        Payment pay3 = Payment.builder()
                .paymentReference("PAY-2024-003").customer(customer3).quote(quote3).policy(policy3)
                .invoiceNumber("INV-2024-003")
                .paymentAmount(new BigDecimal("11564")).premiumAmount(new BigDecimal("9800"))
                .taxAmount(new BigDecimal("1764"))
                .paymentMethod(Payment.PaymentMethod.CREDIT_CARD)
                .paymentDate(LocalDateTime.of(2024, 1, 30, 11, 0))
                .status(Payment.PaymentStatus.SUCCESSFUL)
                .transactionResponse("{\"cardRef\":\"CC456789012\",\"cardLast4\":\"4532\",\"status\":\"SUCCESS\"}")
                .build();

        Payment pay4 = Payment.builder()
                .paymentReference("PAY-2024-004").customer(customer1).quote(quote4).policy(policy4)
                .invoiceNumber("INV-2024-004")
                .paymentAmount(new BigDecimal("8283.60")).premiumAmount(new BigDecimal("7020"))
                .taxAmount(new BigDecimal("1263.60"))
                .paymentMethod(Payment.PaymentMethod.DEBIT_CARD)
                .paymentDate(LocalDateTime.of(2024, 5, 25, 16, 45))
                .status(Payment.PaymentStatus.SUCCESSFUL)
                .transactionResponse("{\"cardRef\":\"DC789012345\",\"cardLast4\":\"8871\",\"status\":\"SUCCESS\"}")
                .build();

        Payment pay5 = Payment.builder()
                .paymentReference("PAY-2024-005").customer(customer4).quote(quote5)
                .invoiceNumber("INV-2024-005")
                .paymentAmount(new BigDecimal("3504.60")).premiumAmount(new BigDecimal("2970"))
                .taxAmount(new BigDecimal("534.60"))
                .paymentMethod(Payment.PaymentMethod.UPI)
                .paymentDate(LocalDateTime.of(2024, 7, 12, 9, 30))
                .status(Payment.PaymentStatus.FAILED)
                .transactionResponse("{\"upiRef\":\"UPI999888777\",\"status\":\"FAILED\"}")
                .failureReason("Insufficient funds in linked bank account")
                .retryCount(1)
                .build();

        Payment pay6 = Payment.builder()
                .paymentReference("PAY-2024-006").customer(customer3).policy(policy3)
                .invoiceNumber("INV-2024-006")
                .paymentAmount(new BigDecimal("11564")).premiumAmount(new BigDecimal("9800"))
                .taxAmount(new BigDecimal("1764"))
                .paymentMethod(Payment.PaymentMethod.UPI)
                .paymentDate(LocalDateTime.of(2025, 1, 28, 10, 0))
                .status(Payment.PaymentStatus.SUCCESSFUL)
                .transactionResponse("{\"upiRef\":\"UPI202501001\",\"status\":\"SUCCESS\"}")
                .build();

        paymentRepository.saveAll(List.of(pay1, pay2, pay3, pay4, pay5, pay6));

        // --- Renewals ---
        Renewal renewal1 = Renewal.builder()
                .policy(policy1).customer(customer1)
                .previousCoverage(new BigDecimal("500000")).renewalCoverage(new BigDecimal("500000"))
                .previousPremium(new BigDecimal("11859")).renewalPremium(new BigDecimal("12450"))
                .renewalDate(LocalDate.of(2025, 4, 1)).expiryDate(LocalDate.of(2025, 3, 31))
                .discount(new BigDecimal("625")).paymentStatus("PENDING")
                .status(Renewal.RenewalStatus.UPCOMING)
                .reminderSent(true)
                .build();

        Renewal renewal2 = Renewal.builder()
                .policy(policy3).customer(customer3)
                .previousCoverage(new BigDecimal("10000000")).renewalCoverage(new BigDecimal("10000000"))
                .previousPremium(new BigDecimal("11564")).renewalPremium(new BigDecimal("11564"))
                .renewalDate(LocalDate.of(2025, 2, 1)).expiryDate(LocalDate.of(2025, 1, 31))
                .paymentStatus("PAID")
                .status(Renewal.RenewalStatus.RENEWED)
                .reminderSent(true)
                .build();

        Renewal renewal3 = Renewal.builder()
                .policy(policy4).customer(customer1)
                .previousCoverage(new BigDecimal("800000")).renewalCoverage(new BigDecimal("900000"))
                .previousPremium(new BigDecimal("8283.60")).renewalPremium(new BigDecimal("8700"))
                .renewalDate(LocalDate.of(2025, 6, 1)).expiryDate(LocalDate.of(2025, 5, 31))
                .discount(new BigDecimal("870")).paymentStatus("PENDING")
                .status(Renewal.RenewalStatus.INITIATED)
                .reminderSent(false)
                .build();

        Renewal renewal4 = Renewal.builder()
                .policy(policy5).customer(customer5)
                .previousCoverage(new BigDecimal("300000")).renewalCoverage(new BigDecimal("300000"))
                .previousPremium(new BigDecimal("10500")).renewalPremium(new BigDecimal("11025"))
                .renewalDate(LocalDate.of(2024, 3, 1)).expiryDate(LocalDate.of(2024, 2, 29))
                .paymentStatus("OVERDUE")
                .status(Renewal.RenewalStatus.EXPIRED)
                .reminderSent(true)
                .build();

        renewalRepository.saveAll(List.of(renewal1, renewal2, renewal3, renewal4));

        // --- Claims ---
        Claim claim1 = Claim.builder()
                .claimNumber("CLM-2024-001").policy(policy1).customer(customer1)
                .claimType("Hospitalization").claimCategory("Health")
                .incidentDate(LocalDate.of(2024, 8, 10))
                .submissionDate(LocalDateTime.of(2024, 8, 12, 10, 0))
                .incidentLocation("Apollo Hospital, Bangalore")
                .incidentDescription("Emergency hospitalization due to acute appendicitis. Underwent appendectomy surgery. 3-day hospital stay.")
                .claimAmount(new BigDecimal("185000")).requestedAmount(new BigDecimal("185000"))
                .approvedAmount(new BigDecimal("175000"))
                .status(Claim.ClaimStatus.SETTLED)
                .assignedOfficer(claimsOfficer)
                .investigationNotes("All documents verified. Hospital bills confirmed. Cashless claim at network hospital.")
                .decision("APPROVED")
                .settlementMethod("Direct Settlement").settlementDate(LocalDate.of(2024, 8, 25))
                .paymentReference("CLMPAY-2024-001")
                .closureDate(LocalDate.of(2024, 8, 26))
                .build();

        Claim claim2 = Claim.builder()
                .claimNumber("CLM-2024-002").policy(policy4).customer(customer1)
                .claimType("Accident").claimCategory("Motor")
                .incidentDate(LocalDate.of(2024, 10, 5))
                .submissionDate(LocalDateTime.of(2024, 10, 7, 14, 30))
                .incidentLocation("MG Road, Bangalore")
                .incidentDescription("Minor collision at traffic signal. Front bumper and headlight damage. No injuries reported. Third-party vehicle also damaged.")
                .claimAmount(new BigDecimal("45000")).requestedAmount(new BigDecimal("45000"))
                .status(Claim.ClaimStatus.UNDER_INVESTIGATION)
                .assignedOfficer(claimsOfficer)
                .investigationNotes("Surveyor dispatched. Damage assessment in progress. Waiting for third-party claim details.")
                .build();

        Claim claim3 = Claim.builder()
                .claimNumber("CLM-2024-003").policy(policy2).customer(customer2)
                .claimType("Critical Illness").claimCategory("Life")
                .incidentDate(LocalDate.of(2024, 11, 1))
                .submissionDate(LocalDateTime.of(2024, 11, 5, 11, 0))
                .incidentLocation("Fortis Hospital, Mumbai")
                .incidentDescription("Diagnosed with early-stage breast cancer. Claim for treatment expenses and critical illness benefit.")
                .claimAmount(new BigDecimal("500000")).requestedAmount(new BigDecimal("500000"))
                .status(Claim.ClaimStatus.PENDING_DOCUMENTS)
                .assignedOfficer(claimsOfficer)
                .investigationNotes("Initial review complete. Requesting additional medical reports and biopsy results.")
                .build();

        Claim claim4 = Claim.builder()
                .claimNumber("CLM-2024-004").policy(policy3).customer(customer3)
                .claimType("Death Benefit").claimCategory("Term")
                .incidentDate(LocalDate.of(2024, 9, 15))
                .submissionDate(LocalDateTime.of(2024, 9, 20, 9, 0))
                .incidentDescription("Claim filed by nominee. Requesting death benefit payout under term insurance policy.")
                .claimAmount(new BigDecimal("10000000")).requestedAmount(new BigDecimal("10000000"))
                .status(Claim.ClaimStatus.MANUAL_REVIEW)
                .assignedOfficer(claimsOfficer)
                .investigationNotes("High-value claim. Requires thorough investigation and document verification.")
                .fraudFlags("HIGH_VALUE_CLAIM")
                .build();

        Claim claim5 = Claim.builder()
                .claimNumber("CLM-2024-005").policy(policy1).customer(customer1)
                .claimType("OPD").claimCategory("Health")
                .incidentDate(LocalDate.of(2024, 6, 20))
                .submissionDate(LocalDateTime.of(2024, 6, 22, 15, 0))
                .incidentLocation("City Clinic, Bangalore")
                .incidentDescription("Outpatient dental treatment — root canal procedure.")
                .claimAmount(new BigDecimal("12000")).requestedAmount(new BigDecimal("12000"))
                .approvedAmount(BigDecimal.ZERO)
                .status(Claim.ClaimStatus.REJECTED)
                .assignedOfficer(claimsOfficer)
                .decision("REJECTED")
                .rejectionReason("Dental treatment not covered under the base health plan. Dental add-on was not opted.")
                .closureDate(LocalDate.of(2024, 6, 25))
                .build();

        claimRepository.saveAll(List.of(claim1, claim2, claim3, claim4, claim5));

        // --- Notifications ---
        List<Notification> notifications = new ArrayList<>();

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.REGISTRATION)
                .title("Welcome to PolicyKart!").message("Your account has been created successfully. Complete your profile to get started.")
                .entityType("User").entityId(johnUser.getId()).read(true).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.KYC_STATUS)
                .title("KYC Verified").message("Your KYC documents (Aadhaar, PAN) have been verified successfully.")
                .entityType("Customer").entityId(customer1.getId()).read(true).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.POLICY_ISSUED)
                .title("Policy Issued — POL-2024-001").message("Your SecureHealth Comprehensive policy has been issued. Coverage: ₹5,00,000.")
                .entityType("Policy").entityId(policy1.getId()).read(true).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.PAYMENT_SUCCESS)
                .title("Payment Successful").message("Payment of ₹11,859 received for policy POL-2024-001 via UPI.")
                .entityType("Payment").entityId(pay1.getId()).read(true).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.CLAIM_APPROVED)
                .title("Claim Approved — CLM-2024-001").message("Your claim for ₹1,75,000 has been approved. Settlement in progress.")
                .entityType("Claim").entityId(claim1.getId()).read(true).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.CLAIM_SETTLEMENT)
                .title("Claim Settled — CLM-2024-001").message("Your claim has been settled. ₹1,75,000 paid via Direct Settlement.")
                .entityType("Claim").entityId(claim1.getId()).read(false).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.RENEWAL_REMINDER)
                .title("Renewal Due — POL-2024-001").message("Your health policy expires on 31 Mar 2025. Renew now to continue coverage.")
                .entityType("Policy").entityId(policy1.getId()).read(false).build());

        notifications.add(Notification.builder().user(johnUser).type(Notification.NotificationType.CLAIM_SUBMITTED)
                .title("Claim Submitted — CLM-2024-002").message("Your motor claim has been submitted and is under review.")
                .entityType("Claim").entityId(claim2.getId()).read(false).build());

        notifications.add(Notification.builder().user(janeUser).type(Notification.NotificationType.REGISTRATION)
                .title("Welcome to PolicyKart!").message("Your account has been created. Start exploring insurance plans.")
                .entityType("User").entityId(janeUser.getId()).read(true).build());

        notifications.add(Notification.builder().user(janeUser).type(Notification.NotificationType.POLICY_ISSUED)
                .title("Policy Issued — POL-2024-002").message("Your SecureLife Protection Plan has been issued. Coverage: ₹50,00,000.")
                .entityType("Policy").entityId(policy2.getId()).read(true).build());

        notifications.add(Notification.builder().user(janeUser).type(Notification.NotificationType.CLAIM_SUBMITTED)
                .title("Claim Submitted — CLM-2024-003").message("Your critical illness claim has been submitted. We will review it shortly.")
                .entityType("Claim").entityId(claim3.getId()).read(false).build());

        notifications.add(Notification.builder().user(janeUser).type(Notification.NotificationType.DOCUMENTS_REQUESTED)
                .title("Documents Requested — CLM-2024-003").message("Please upload additional medical reports for your claim.")
                .entityType("Claim").entityId(claim3.getId()).read(false).build());

        if (underwriter != null) {
            notifications.add(Notification.builder().user(underwriter).type(Notification.NotificationType.MANUAL_REVIEW)
                    .title("New Review Assigned").message("Application APP-2024-006 requires medical underwriting review.")
                    .entityType("InsuranceApplication").entityId(app6.getId()).read(false).build());

            notifications.add(Notification.builder().user(underwriter).type(Notification.NotificationType.APPLICATION_SUBMITTED)
                    .title("Application Pending — APP-2024-005").message("Travel insurance application pending KYC verification.")
                    .entityType("InsuranceApplication").entityId(app5.getId()).read(false).build());
        }

        if (claimsOfficer != null) {
            notifications.add(Notification.builder().user(claimsOfficer).type(Notification.NotificationType.CLAIM_SUBMITTED)
                    .title("New Claim — CLM-2024-004").message("High-value death benefit claim (₹1,00,00,000) requires investigation.")
                    .entityType("Claim").entityId(claim4.getId()).read(false).build());

            notifications.add(Notification.builder().user(claimsOfficer).type(Notification.NotificationType.CLAIM_STATUS_CHANGED)
                    .title("Claim Under Investigation — CLM-2024-002").message("Motor accident claim moved to investigation. Surveyor assigned.")
                    .entityType("Claim").entityId(claim2.getId()).read(true).build());
        }

        if (admin != null) {
            notifications.add(Notification.builder().user(admin).type(Notification.NotificationType.APPLICATION_REJECTED)
                    .title("Application Rejected — APP-2024-007").message("Application for Vikram Singh rejected due to high risk factors.")
                    .entityType("InsuranceApplication").entityId(app7.getId()).read(true).build());
        }

        notificationRepository.saveAll(notifications);

        // --- Audit Logs ---
        List<AuditLog> auditLogs = List.of(
            AuditLog.builder().userId(admin != null ? admin.getId() : 2L).userEmail("admin@cis.com").userRole("ADMIN")
                .action("CREATE").entityType("User").entityId(johnUser != null ? johnUser.getId() : 3L)
                .newValue("{\"email\":\"john.doe@email.com\",\"role\":\"CUSTOMER\"}")
                .ipAddress("192.168.1.100").comments("New customer account created").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(agent != null ? agent.getId() : 5L).userEmail("agent@cis.com").userRole("AGENT")
                .action("CREATE").entityType("Customer").entityId(customer1.getId())
                .newValue("{\"customerId\":\"CUST-2024-001\",\"name\":\"John Doe\"}")
                .ipAddress("192.168.1.101").comments("Customer profile created by agent").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(admin != null ? admin.getId() : 2L).userEmail("admin@cis.com").userRole("ADMIN")
                .action("VERIFY_KYC").entityType("CustomerKYC").entityId(1L)
                .oldValue("{\"kycStatus\":\"PENDING\"}").newValue("{\"kycStatus\":\"VERIFIED\"}")
                .ipAddress("192.168.1.100").comments("Aadhaar verified for CUST-2024-001").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(johnUser != null ? johnUser.getId() : 3L).userEmail("john.doe@email.com").userRole("CUSTOMER")
                .action("CREATE").entityType("Quote").entityId(quote1.getId())
                .newValue("{\"quoteNumber\":\"QT-2024-001\",\"product\":\"HEALTH-001\",\"premium\":11859}")
                .ipAddress("10.0.0.50").comments("Health insurance quote generated").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(johnUser != null ? johnUser.getId() : 3L).userEmail("john.doe@email.com").userRole("CUSTOMER")
                .action("SUBMIT").entityType("InsuranceApplication").entityId(app1.getId())
                .newValue("{\"applicationNumber\":\"APP-2024-001\",\"status\":\"SUBMITTED\"}")
                .ipAddress("10.0.0.50").comments("Health insurance application submitted").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(underwriter != null ? underwriter.getId() : 6L).userEmail("underwriter@cis.com").userRole("UNDERWRITER")
                .action("APPROVE").entityType("InsuranceApplication").entityId(app1.getId())
                .oldValue("{\"status\":\"UNDERWRITING_PENDING\"}").newValue("{\"status\":\"APPROVED\"}")
                .ipAddress("192.168.1.102").comments("Application approved after underwriting review").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(underwriter != null ? underwriter.getId() : 6L).userEmail("underwriter@cis.com").userRole("UNDERWRITER")
                .action("CREATE").entityType("Policy").entityId(policy1.getId())
                .newValue("{\"policyNumber\":\"POL-2024-001\",\"status\":\"ACTIVE\"}")
                .ipAddress("192.168.1.102").comments("Policy issued for approved application").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(johnUser != null ? johnUser.getId() : 3L).userEmail("john.doe@email.com").userRole("CUSTOMER")
                .action("PAYMENT").entityType("Payment").entityId(pay1.getId())
                .newValue("{\"paymentReference\":\"PAY-2024-001\",\"amount\":11859,\"method\":\"UPI\"}")
                .ipAddress("10.0.0.50").comments("Premium payment successful").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(johnUser != null ? johnUser.getId() : 3L).userEmail("john.doe@email.com").userRole("CUSTOMER")
                .action("SUBMIT").entityType("Claim").entityId(claim1.getId())
                .newValue("{\"claimNumber\":\"CLM-2024-001\",\"amount\":185000}")
                .ipAddress("10.0.0.50").comments("Health claim submitted for hospitalization").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(claimsOfficer != null ? claimsOfficer.getId() : 7L).userEmail("claims@cis.com").userRole("CLAIMS_OFFICER")
                .action("APPROVE").entityType("Claim").entityId(claim1.getId())
                .oldValue("{\"status\":\"UNDER_INVESTIGATION\"}").newValue("{\"status\":\"APPROVED\",\"approvedAmount\":175000}")
                .ipAddress("192.168.1.103").comments("Claim approved after document verification").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(claimsOfficer != null ? claimsOfficer.getId() : 7L).userEmail("claims@cis.com").userRole("CLAIMS_OFFICER")
                .action("SETTLE").entityType("Claim").entityId(claim1.getId())
                .oldValue("{\"status\":\"APPROVED\"}").newValue("{\"status\":\"SETTLED\",\"settlementAmount\":175000}")
                .ipAddress("192.168.1.103").comments("Claim settled via direct settlement").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(underwriter != null ? underwriter.getId() : 6L).userEmail("underwriter@cis.com").userRole("UNDERWRITER")
                .action("REJECT").entityType("InsuranceApplication").entityId(app7.getId())
                .oldValue("{\"status\":\"MANUAL_REVIEW\"}").newValue("{\"status\":\"REJECTED\"}")
                .ipAddress("192.168.1.102").comments("Application rejected — high risk score 88").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(admin != null ? admin.getId() : 2L).userEmail("admin@cis.com").userRole("ADMIN")
                .action("LOGIN").entityType("User").entityId(admin != null ? admin.getId() : 2L)
                .ipAddress("192.168.1.100").comments("Admin login successful").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(johnUser != null ? johnUser.getId() : 3L).userEmail("john.doe@email.com").userRole("CUSTOMER")
                .action("LOGIN").entityType("User").entityId(johnUser != null ? johnUser.getId() : 3L)
                .ipAddress("10.0.0.50").comments("Customer login").actionResult("SUCCESS").build(),

            AuditLog.builder().userId(claimsOfficer != null ? claimsOfficer.getId() : 7L).userEmail("claims@cis.com").userRole("CLAIMS_OFFICER")
                .action("REJECT").entityType("Claim").entityId(claim5.getId())
                .oldValue("{\"status\":\"SUBMITTED\"}").newValue("{\"status\":\"REJECTED\"}")
                .ipAddress("192.168.1.103").comments("Dental claim rejected — not covered under base plan").actionResult("SUCCESS").build()
        );

        auditLogRepository.saveAll(auditLogs);

        log.info("Seeded comprehensive sample data: 5 customers, 7 quotes, 7 applications, 4 manual reviews, 5 policies, 6 payments, 4 renewals, 5 claims, {} notifications, {} audit logs",
                notifications.size(), auditLogs.size());
    }

    private void addAddresses(Customer customer, String line1, String line2, String city, String state, String pin,
                              String commLine1, String commLine2, String commCity, String commState, String commPin) {
        CustomerAddress permanent = CustomerAddress.builder()
                .customer(customer).addressType(CustomerAddress.AddressType.PERMANENT)
                .addressLine1(line1).addressLine2(line2)
                .city(city).state(state).country("India").pinCode(pin)
                .build();
        customer.getAddresses().add(permanent);

        if (commLine1 != null) {
            CustomerAddress communication = CustomerAddress.builder()
                    .customer(customer).addressType(CustomerAddress.AddressType.COMMUNICATION)
                    .addressLine1(commLine1).addressLine2(commLine2)
                    .city(commCity).state(commState).country("India").pinCode(commPin)
                    .build();
            customer.getAddresses().add(communication);
        } else {
            CustomerAddress communication = CustomerAddress.builder()
                    .customer(customer).addressType(CustomerAddress.AddressType.COMMUNICATION)
                    .addressLine1(line1).addressLine2(line2)
                    .city(city).state(state).country("India").pinCode(pin)
                    .sameAsPermanent(true)
                    .build();
            customer.getAddresses().add(communication);
        }
    }

    private void addKyc(Customer customer, CustomerKYC.DocumentType docType, String docNumber,
                         CustomerKYC.KycStatus status, LocalDate verificationDate) {
        CustomerKYC kyc = CustomerKYC.builder()
                .customer(customer).documentType(docType).documentNumber(docNumber)
                .kycStatus(status).verificationDate(verificationDate)
                .verificationRemarks(status == CustomerKYC.KycStatus.VERIFIED ? "Document verified successfully" :
                        status == CustomerKYC.KycStatus.REJECTED ? "Document unclear, re-upload required" : null)
                .build();
        customer.getKycDocuments().add(kyc);
    }

    private void addNominee(Customer customer, String name, String relationship, LocalDate dob,
                             String contact, BigDecimal percentage) {
        Nominee nominee = Nominee.builder()
                .customer(customer).fullName(name).relationship(relationship)
                .dateOfBirth(dob).contactNumber(contact).percentage(percentage)
                .build();
        customer.getNominees().add(nominee);
    }
}
