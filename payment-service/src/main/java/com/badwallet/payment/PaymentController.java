package com.badwallet.payment;

import com.badwallet.payment.PaymentStatusUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    
    @PostMapping("/process")
    public ResponseEntity<PaymentResponseDTO> processPayment(@Valid @RequestBody PaymentDTO paymentDTO) {
        PaymentResponseDTO payment = paymentService.processPayment(paymentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    
    @GetMapping("/status/{reference}")
    public ResponseEntity<PaymentResponseDTO> getPaymentStatus(@PathVariable("reference") String reference) {
        PaymentResponseDTO payment = paymentService.getPaymentStatus(reference);
        return ResponseEntity.ok(payment);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(@PathVariable("id") Long id) {
        PaymentResponseDTO payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }

    
    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<PaymentResponseDTO>> getWalletPayments(@PathVariable("walletId") String walletId) {
        List<PaymentResponseDTO> payments = paymentService.getWalletPayments(walletId);
        return ResponseEntity.ok(payments);
    }

    
    @GetMapping("/service/{serviceId}")
    public ResponseEntity<List<PaymentResponseDTO>> getServicePayments(@PathVariable("serviceId") String serviceId) {
        List<PaymentResponseDTO> payments = paymentService.getServicePayments(serviceId);
        return ResponseEntity.ok(payments);
    }

    
    @PatchMapping("/{reference}/status")
    public ResponseEntity<String> updatePaymentStatus(
            @PathVariable("reference") String reference,
            @Valid @RequestBody PaymentStatusUpdateRequest request) {
        paymentService.updatePaymentStatus(reference, request.getStatus());
        return ResponseEntity.ok("Payment status updated");
    }
}
