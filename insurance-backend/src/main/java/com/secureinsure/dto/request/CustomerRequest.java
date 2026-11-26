package com.secureinsure.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String middleName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private String gender;

    private String maritalStatus;

    @Size(max = 50)
    private String nationality;

    @Size(max = 100)
    private String occupation;

    private BigDecimal annualIncome;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Invalid mobile number")
    private String mobileNumber;

    @Size(max = 15)
    private String alternateMobile;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    private String email;

    @Size(max = 500)
    private String notes;

    @Valid
    private List<AddressRequest> addresses;

    @Valid
    private List<KycRequest> kycDocuments;

    @Valid
    private List<NomineeRequest> nominees;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddressRequest {
        @NotBlank private String addressType;
        @NotBlank private String addressLine1;
        private String addressLine2;
        @NotBlank private String city;
        @NotBlank private String state;
        @NotBlank private String country;
        @NotBlank private String pinCode;
        private Boolean sameAsPermanent;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class KycRequest {
        @NotBlank private String documentType;
        @NotBlank private String documentNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NomineeRequest {
        @NotBlank private String fullName;
        @NotBlank private String relationship;
        private LocalDate dateOfBirth;
        private String contactNumber;
        private BigDecimal percentage;
        private String address;
        private String guardianName;
        private String guardianRelationship;
    }
}
