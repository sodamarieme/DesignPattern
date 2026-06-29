package com.badwallet.payment;

import com.badwallet.payment.exception.PaymentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;

    
    public PaymentResponseDTO processPayment(PaymentDTO paymentDTO) {
        if (paymentRepository.findByReference(paymentDTO.getReference()).isPresent()) {
            throw new IllegalArgumentException("Payment with this reference already exists");
        }

        Payment payment = Payment.builder()
                .reference(paymentDTO.getReference())
                .walletId(paymentDTO.getWalletId())
                .serviceId(paymentDTO.getServiceId())
                .amount(paymentDTO.getAmount())
                .status(Payment.PaymentStatus.PENDING)
                .description(paymentDTO.getDescription())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        return toResponseDTO(savedPayment);
    }

    
    public PaymentResponseDTO getPaymentStatus(String reference) {
        Payment payment = paymentRepository.findByReference(reference)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with reference: " + reference));
        return toResponseDTO(payment);
    }

    
    public PaymentResponseDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));
        return toResponseDTO(payment);
    }

    
    public List<PaymentResponseDTO> getWalletPayments(String walletId) {
        return paymentRepository.findByWalletId(walletId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    
    public List<PaymentResponseDTO> getServicePayments(String serviceId) {
        return paymentRepository.findByServiceId(serviceId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    
    public void updatePaymentStatus(String reference, String status) {
        Payment payment = paymentRepository.findByReference(reference)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with reference: " + reference));

        payment.setStatus(Payment.PaymentStatus.valueOf(status.toUpperCase()));
        if (Payment.PaymentStatus.COMPLETED.toString().equals(status.toUpperCase())) {
            payment.setProcessedAt(LocalDateTime.now());
        }
        paymentRepository.save(payment);
    }

    
    private PaymentResponseDTO toResponseDTO(Payment payment) {
        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .reference(payment.getReference())
                .walletId(payment.getWalletId())
                .serviceId(payment.getServiceId())
                .amount(payment.getAmount())
                .status(payment.getStatus().toString())
                .description(payment.getDescription())
                .createdAt(payment.getCreatedAt())
                .processedAt(payment.getProcessedAt())
                .build();
    }
}
