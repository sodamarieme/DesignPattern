package com.badwallet.wallet;

import com.badwallet.exception.WalletNotFoundException;
import com.badwallet.transaction.TransactionDTO;
import com.badwallet.transaction.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionService transactionService;

    
    public List<WalletResponseDTO> seedWallets(int numWallets, int eventsPerWallet) {
        List<WalletResponseDTO> wallets = new ArrayList<>();

        IntStream.rangeClosed(1, numWallets).forEach(i -> {
            String phoneNumber = String.format("+221770000%03d", i);
            String code = String.format("WLT-%06d", i);

            if (walletRepository.existsByPhoneNumber(phoneNumber)) {
                return;
            }

            WalletDTO walletDTO = WalletDTO.builder()
                    .phoneNumber(phoneNumber)
                    .email("wallet" + i + "@badwallet.com")
                    .code(code)
                    .initialBalance(BigDecimal.valueOf(10000 + i * 1000))
                    .currency("XOF")
                    .build();

            wallets.add(createWallet(walletDTO));
        });

        return wallets;
    }

    
    public WalletResponseDTO processPayment(String phoneNumber, BigDecimal amount, String serviceName) {
        WalletResponseDTO wallet = withdraw(phoneNumber, amount);
        Wallet updatedWallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with phone number: " + phoneNumber));

        TransactionDTO transactionDTO = TransactionDTO.builder()
                .walletId(updatedWallet.getId())
                .amount(amount)
                .type("PAYMENT")
                .phoneNumber(phoneNumber)
                .description("Payment to service: " + serviceName)
                .build();

        transactionService.createTransaction(transactionDTO);
        return wallet;
    }

    
    public WalletResponseDTO payFactures(String phoneNumber, List<String> factureReferences) {
        BigDecimal amount = BigDecimal.valueOf(0);
        if (factureReferences == null || factureReferences.isEmpty()) {
            throw new IllegalArgumentException("At least one facture reference is required");
        }

        for (String factureReference : factureReferences) {
            if (factureReference == null || factureReference.isBlank()) {
                throw new IllegalArgumentException("Facture reference cannot be empty");
            }
        }

        BigDecimal billAmount = BigDecimal.valueOf(5000).multiply(BigDecimal.valueOf(factureReferences.size()));
        WalletResponseDTO wallet = withdraw(phoneNumber, billAmount);
        Wallet updatedWallet = walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found with phone number: " + phoneNumber));

        TransactionDTO transactionDTO = TransactionDTO.builder()
                .walletId(updatedWallet.getId())
                .amount(billAmount)
                .type("PAYMENT")
                .phoneNumber(phoneNumber)
                .description("Factures: " + String.join(", ", factureReferences))
                .build();

        transactionService.createTransaction(transactionDTO);
        return wallet;
    }

    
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
