package com.badwallet.transaction;

import com.badwallet.exception.TransactionNotFoundException;
import com.badwallet.exception.WalletNotFoundException;
import com.badwallet.wallet.Wallet;
import com.badwallet.wallet.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    
    public TransactionResponseDTO createTransaction(TransactionDTO transactionDTO) {
        Wallet wallet = walletRepository.findById(transactionDTO.getWalletId())
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with ID: " + transactionDTO.getWalletId()));

        Transaction transaction = Transaction.builder()
                .walletId(transactionDTO.getWalletId())
                .type(Transaction.TransactionType.valueOf(transactionDTO.getType().toUpperCase()))
                .amount(transactionDTO.getAmount())
                .status(Transaction.TransactionStatus.PENDING)
                .description(transactionDTO.getDescription())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return toResponseDTO(savedTransaction);
    }

    
    public TransactionResponseDTO getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with ID: " + id));
        return toResponseDTO(transaction);
    }

    
    public List<TransactionResponseDTO> getWalletTransactions(Long walletId) {
        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(walletId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    
    public List<TransactionResponseDTO> getTransactionsByPhoneNumber(String phoneNumber) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with phone number: " + phoneNumber));

        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    
    public void updateTransactionStatus(Long transactionId, String status) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with ID: " + transactionId));

        transaction.setStatus(Transaction.TransactionStatus.valueOf(status.toUpperCase()));
        transactionRepository.save(transaction);
    }

    
    private TransactionResponseDTO toResponseDTO(Transaction transaction) {
        return TransactionResponseDTO.builder()
                .id(transaction.getId())
                .walletId(transaction.getWalletId())
                .type(transaction.getType().toString())
                .amount(transaction.getAmount())
                .status(transaction.getStatus().toString())
                .description(transaction.getDescription())
                .reference(transaction.getReference())
                .fee(transaction.getFee())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
