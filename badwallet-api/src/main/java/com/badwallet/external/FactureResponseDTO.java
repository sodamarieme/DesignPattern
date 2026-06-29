package com.badwallet.external;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FactureResponseDTO {

    private String reference;
    private String walletId;
    private String serviceName;
    private String unite;
    private String dueDate;
    private String status;
    private Integer amount;
}
