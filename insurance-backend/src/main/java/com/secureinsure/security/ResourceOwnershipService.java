package com.secureinsure.security;

import com.secureinsure.entity.*;
import com.secureinsure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("ownership")
@RequiredArgsConstructor
public class ResourceOwnershipService {

    private final PolicyRepository policyRepository;
    private final ClaimRepository claimRepository;
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public boolean canAccessPolicy(Long policyId) {
        if (hasStaffRole()) return true;
        Long customerId = getAuthenticatedCustomerId();
        if (customerId == null) return false;
        return policyRepository.findById(policyId)
                .map(p -> p.getCustomer().getId().equals(customerId))
                .orElse(false);
    }

    public boolean canAccessClaim(Long claimId) {
        if (hasStaffRole()) return true;
        Long customerId = getAuthenticatedCustomerId();
        if (customerId == null) return false;
        return claimRepository.findById(claimId)
                .map(c -> c.getPolicy().getCustomer().getId().equals(customerId))
                .orElse(false);
    }

    public boolean canAccessPayment(Long paymentId) {
        if (hasStaffRole()) return true;
        Long customerId = getAuthenticatedCustomerId();
        if (customerId == null) return false;
        return paymentRepository.findById(paymentId)
                .map(p -> p.getPolicy().getCustomer().getId().equals(customerId))
                .orElse(false);
    }

    public boolean canAccessCustomer(Long customerId) {
        if (hasStaffRole()) return true;
        Long authCustomerId = getAuthenticatedCustomerId();
        return authCustomerId != null && authCustomerId.equals(customerId);
    }

    private boolean hasStaffRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_SUPER_ADMIN") || a.equals("ROLE_ADMIN")
                        || a.equals("ROLE_AGENT") || a.equals("ROLE_UNDERWRITER")
                        || a.equals("ROLE_CLAIMS_OFFICER") || a.equals("ROLE_FINANCE")
                        || a.equals("ROLE_QA"));
    }

    private Long getAuthenticatedCustomerId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .map(User::getCustomer)
                .map(Customer::getId)
                .orElse(null);
    }
}
