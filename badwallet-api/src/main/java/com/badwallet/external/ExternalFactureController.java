package com.badwallet.external;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/external/factures")
@RequiredArgsConstructor
@Validated
public class ExternalFactureController {

    @GetMapping("/{walletId}/current")
    public ResponseEntity<List<FactureResponseDTO>> getCurrentFactures(
            @PathVariable("walletId") String walletId,
            @RequestParam(name = "unite", required = false) String unite) {

        List<FactureResponseDTO> factures = List.of(
                new FactureResponseDTO("FAC-ISM-3-1", walletId, "ISM", "WOYAFAL", "2026-08-01", "UNPAID", 5000),
                new FactureResponseDTO("FAC-ISM-3-2", walletId, "ISM", "WOYAFAL", "2026-08-15", "UNPAID", 7500)
        );

        if (unite == null || unite.isBlank()) {
            return ResponseEntity.ok(factures);
        }

        return ResponseEntity.ok(
                factures.stream()
                        .filter(facture -> facture.getUnite().equalsIgnoreCase(unite))
                        .toList()
        );
    }

    @GetMapping("/{walletId}/periode")
    public ResponseEntity<List<FactureResponseDTO>> getFacturesByPeriode(
            @PathVariable("walletId") String walletId,
            @RequestParam("debut") String debut,
            @RequestParam("fin") String fin) {

        LocalDate startDate = LocalDate.parse(debut);
        LocalDate endDate = LocalDate.parse(fin);

        List<FactureResponseDTO> factures = List.of(
                new FactureResponseDTO("FAC-ISM-3-1", walletId, "ISM", "WOYAFAL", "2026-05-15", "UNPAID", 5000),
                new FactureResponseDTO("FAC-ISM-3-3", walletId, "ISM", "WOYAFAL", "2026-06-05", "UNPAID", 6500),
                new FactureResponseDTO("FAC-ISM-3-4", walletId, "ISM", "WOYAFAL", "2026-07-10", "UNPAID", 8200)
        );

        return ResponseEntity.ok(
                factures.stream()
                        .filter(facture -> {
                            LocalDate invoiceDate = LocalDate.parse(facture.getDueDate());
                            return !invoiceDate.isBefore(startDate) && !invoiceDate.isAfter(endDate);
                        })
                        .toList()
        );
    }
}
