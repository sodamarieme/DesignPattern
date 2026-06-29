package com.badwallet.transaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseDTO {

    private Long id;
    private Long walletId;
    private String type;
    private BigDecimal amount;
    private String status;
    private String description;
    private String reference;
    private BigDecimal fee;
    private LocalDateTime createdAt;
}
