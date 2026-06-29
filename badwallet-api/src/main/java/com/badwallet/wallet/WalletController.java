package com.badwallet.wallet;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Validated
public class WalletController {

    private final WalletService walletService;

    
    @PostMapping
    public ResponseEntity<WalletResponseDTO> createWallet(@Valid @RequestBody WalletDTO walletDTO) {
        WalletResponseDTO wallet = walletService.createWallet(walletDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(wallet);
    }

    
    @GetMapping("/{phoneNumber}")
    public ResponseEntity<WalletResponseDTO> getWalletByPhoneNumber(@PathVariable("phoneNumber") String phoneNumber) {
        WalletResponseDTO wallet = walletService.getWalletByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(wallet);
    }

    
    @GetMapping("/{phoneNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable("phoneNumber") String phoneNumber) {
        BigDecimal balance = walletService.getBalance(phoneNumber);
        return ResponseEntity.ok(balance);
    }

    
    @GetMapping("/id/{id}")
    public ResponseEntity<WalletResponseDTO> getWalletById(@PathVariable("id") Long id) {
        WalletResponseDTO wallet = walletService.getWalletById(id);
        return ResponseEntity.ok(wallet);
    }

    
    @GetMapping
    public ResponseEntity<Page<WalletResponseDTO>> listWallets(Pageable pageable) {
        Page<WalletResponseDTO> wallets = walletService.listWallets(pageable);
        return ResponseEntity.ok(wallets);
    }

    
    @PostMapping("/{id}/deposit")
    public ResponseEntity<WalletResponseDTO> deposit(
            @PathVariable Long id,
            @RequestBody DepositRequest request) {
        WalletResponseDTO wallet = walletService.deposit(id, request.getAmount());
        return ResponseEntity.ok(wallet);
    }

    
    @PostMapping("/withdraw")
    public ResponseEntity<WalletResponseDTO> withdraw(@RequestBody WithdrawRequest request) {
        WalletResponseDTO wallet = walletService.withdraw(request.getPhoneNumber(), request.getAmount());
        return ResponseEntity.ok(wallet);
    }

    
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequestDto request) {
        walletService.transfer(request.getSenderPhone(), request.getReceiverPhone(), request.getAmount());
        return ResponseEntity.ok("Transfer successful");
    }
}
