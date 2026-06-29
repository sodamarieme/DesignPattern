package com.badwallet.wallet;

import com.badwallet.exception.WalletNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;

    
    public WalletResponseDTO createWallet(WalletDTO walletDTO) {
        if (walletRepository.existsByPhoneNumber(walletDTO.getPhoneNumber())) {
            throw new IllegalArgumentException("Wallet with this phone number already exists");
        }

        Wallet wallet = Wallet.builder()
                .phoneNumber(walletDTO.getPhoneNumber())
                .email(walletDTO.getEmail())
                .code(walletDTO.getCode())
                .balance(walletDTO.getInitialBalance())
                .currency(walletDTO.getCurrency())
                .build();

        Wallet savedWallet = walletRepository.save(wallet);
        return toResponseDTO(savedWallet);
    }

    
    public WalletResponseDTO getWalletByPhoneNumber(String phoneNumber) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with phone number: " + phoneNumber));
        return toResponseDTO(wallet);
    }

    
    public BigDecimal getBalance(String phoneNumber) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with phone number: " + phoneNumber));
        return wallet.getBalance();
    }

    
    public WalletResponseDTO getWalletById(Long id) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with ID: " + id));
        return toResponseDTO(wallet);
    }

    
    public Page<WalletResponseDTO> listWallets(Pageable pageable) {
        return walletRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    
    public WalletResponseDTO deposit(Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with ID: " + walletId));

        wallet.setBalance(wallet.getBalance().add(amount));
        Wallet updatedWallet = walletRepository.save(wallet);
        return toResponseDTO(updatedWallet);
    }

    
    public WalletResponseDTO withdraw(String phoneNumber, BigDecimal amount) {
        Wallet wallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with phone number: " + phoneNumber));

        BigDecimal fee = amount.multiply(BigDecimal.valueOf(0.01)); 
        BigDecimal totalDeduction = amount.add(fee);

        if (wallet.getBalance().compareTo(totalDeduction) < 0) {
            throw new IllegalArgumentException("Insufficient balance. Required: " + totalDeduction + ", Available: " + wallet.getBalance());
        }

        wallet.setBalance(wallet.getBalance().subtract(totalDeduction));
        Wallet updatedWallet = walletRepository.save(wallet);
        return toResponseDTO(updatedWallet);
    }

    
    public void transfer(String senderPhone, String receiverPhone, BigDecimal amount) {
        Wallet sender = walletRepository.findByPhoneNumber(senderPhone)
                .orElseThrow(() -> new WalletNotFoundException("Sender wallet not found with phone number: " + senderPhone));

        Wallet receiver = walletRepository.findByPhoneNumber(receiverPhone)
                .orElseThrow(() -> new WalletNotFoundException("Receiver wallet not found with phone number: " + receiverPhone));

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance. Required: " + amount + ", Available: " + sender.getBalance());
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        walletRepository.saveAll(List.of(sender, receiver));
    }

    
    public void updateBalance(Long walletId, BigDecimal newBalance) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with ID: " + walletId));

        wallet.setBalance(newBalance);
        walletRepository.save(wallet);
    }

    
    private WalletResponseDTO toResponseDTO(Wallet wallet) {
        return WalletResponseDTO.builder()
                .id(wallet.getId())
                .phoneNumber(wallet.getPhoneNumber())
                .email(wallet.getEmail())
                .code(wallet.getCode())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .isActive(wallet.getIsActive())
                .createdAt(wallet.getCreatedAt())
                .updatedAt(wallet.getUpdatedAt())
                .build();
    }
}
