package com.badwallet.transaction;

import com.badwallet.exception.TransactionNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;

    
    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(@Valid @RequestBody TransactionDTO transactionDTO) {
        TransactionResponseDTO transaction = transactionService.createTransaction(transactionDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> getTransactionById(@PathVariable("id") Long id) {
        TransactionResponseDTO transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    
    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<TransactionResponseDTO>> getWalletTransactions(@PathVariable("walletId") Long walletId) {
        List<TransactionResponseDTO> transactions = transactionService.getWalletTransactions(walletId);
        return ResponseEntity.ok(transactions);
    }

    
    @GetMapping("/phone/{phoneNumber}")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactionsByPhoneNumber(@PathVariable("phoneNumber") String phoneNumber) {
        List<TransactionResponseDTO> transactions = transactionService.getTransactionsByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(transactions);
    }

    
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateTransactionStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        transactionService.updateTransactionStatus(id, request.getStatus());
        return ResponseEntity.ok("Transaction status updated");
    }
}
