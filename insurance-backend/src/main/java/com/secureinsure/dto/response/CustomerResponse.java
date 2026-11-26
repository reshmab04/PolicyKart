package com.secureinsure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponse {
    private Long id;
    private String customerId;
    private String firstName;
    private String middleName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String maritalStatus;
    private String nationality;
    private String occupation;
    private BigDecimal annualIncome;
    private String mobileNumber;
    private String alternateMobile;
    private String email;
    private String status;
    private LocalDate registrationDate;
    private String notes;
    private LocalDateTime createdAt;

    private List<AddressResponse> addresses;
    private List<KycResponse> kycDocuments;
    private List<NomineeResponse> nominees;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddressResponse {
        private Long id;
        private String addressType;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String country;
        private String pinCode;
        private Boolean sameAsPermanent;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class KycResponse {
        private Long id;
        private String documentType;
        private String documentNumber;
        private String kycStatus;
        private LocalDate verificationDate;
        private String verificationRemarks;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class NomineeResponse {
        private Long id;
        private String fullName;
        private String relationship;
        private LocalDate dateOfBirth;
        private String contactNumber;
        private BigDecimal percentage;
        private String address;
    }
}
