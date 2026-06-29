package com.badwallet.wallet;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayFacturesRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+\\d{1,15}$", message = "Invalid phone number format")
    private String phoneNumber;

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotEmpty(message = "Facture references are required")
    private List<String> factureReferences;
}
