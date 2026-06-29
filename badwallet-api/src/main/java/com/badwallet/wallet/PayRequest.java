package com.badwallet.wallet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+\\d{1,15}$", message = "Invalid phone number format")
    private String phoneNumber;

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;
}
