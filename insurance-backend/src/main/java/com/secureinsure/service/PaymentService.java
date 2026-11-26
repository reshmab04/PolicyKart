package com.secureinsure.service;

import com.secureinsure.dto.request.PaymentRequest;
import com.secureinsure.dto.response.PaymentResponse;
import com.secureinsure.entity.Payment;
import com.secureinsure.entity.Policy;
import com.secureinsure.repository.PaymentRepository;
import com.secureinsure.repository.PolicyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PolicyRepository policyRepository;

    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + request.getPolicyId()));

        BigDecimal premium = policy.getPremiumAmount();
        BigDecimal taxRate = new BigDecimal("0.18");
        BigDecimal taxAmount = premium.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = premium.add(taxAmount);

        Payment payment = Payment.builder()
                .paymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .invoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .customer(policy.getCustomer())
                .policy(policy)
                .quote(policy.getQuote())
                .premiumAmount(premium)
                .taxAmount(taxAmount)
                .paymentAmount(totalAmount)
                .paymentMethod(Payment.PaymentMethod.valueOf(request.getPaymentMethod()))
                .status(Payment.PaymentStatus.INITIATED)
                .build();

        Payment saved = paymentRepository.save(payment);
        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse processPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

        // Mock payment processing — always succeeds
        payment.setStatus(Payment.PaymentStatus.SUCCESSFUL);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setTransactionResponse("Mock payment processed successfully. Transaction ID: TXN-"
                + UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        Payment saved = paymentRepository.save(payment);

        // Activate the policy
        Policy policy = payment.getPolicy();
        if (policy != null) {
            policy.setStatus(Policy.PolicyStatus.ACTIVE);
            policy.setPaymentStatus(Policy.PaymentStatus.PAID);
            policyRepository.save(policy);
        }

        return toResponse(saved);
    }

    public Page<PaymentResponse> getAllPayments(String status, Pageable pageable) {
        Page<Payment> payments;
        if (status != null && !status.isBlank()) {
            payments = paymentRepository.findByStatus(Payment.PaymentStatus.valueOf(status), pageable);
        } else {
            payments = paymentRepository.findAll(pageable);
        }
        return payments.map(this::toResponse);
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + id));
        return toResponse(payment);
    }

    public Page<PaymentResponse> getPaymentsByPolicy(Long policyId, Pageable pageable) {
        return paymentRepository.findByPolicyId(policyId, pageable).map(this::toResponse);
    }

    public Page<PaymentResponse> getPaymentsByCustomer(Long customerId, Pageable pageable) {
        return paymentRepository.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .paymentReference(p.getPaymentReference())
                .invoiceNumber(p.getInvoiceNumber())
                .status(p.getStatus().name())
                .customerId(p.getCustomer().getId())
                .customerName(p.getCustomer().getFirstName() + " " + p.getCustomer().getLastName())
                .customerEmail(p.getCustomer().getEmail())
                .policyId(p.getPolicy() != null ? p.getPolicy().getId() : null)
                .policyNumber(p.getPolicy() != null ? p.getPolicy().getPolicyNumber() : null)
                .paymentAmount(p.getPaymentAmount())
                .premiumAmount(p.getPremiumAmount())
                .taxAmount(p.getTaxAmount())
                .paymentMethod(p.getPaymentMethod() != null ? p.getPaymentMethod().name() : null)
                .paymentDate(p.getPaymentDate())
                .transactionResponse(p.getTransactionResponse())
                .failureReason(p.getFailureReason())
                .retryCount(p.getRetryCount())
                .refundAmount(p.getRefundAmount())
                .refundDate(p.getRefundDate())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
