package com.example.AppSenelec.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum TrancheElectricite {
    TRANCHE_1(new BigDecimal("0"), new BigDecimal("150"), new BigDecimal("79.31")),
    TRANCHE_2(new BigDecimal("150"), new BigDecimal("300"), new BigDecimal("91.69")),
    TRANCHE_3(new BigDecimal("300"), new BigDecimal("1000"), new BigDecimal("99.18")),
    TRANCHE_4(new BigDecimal("1000"), new BigDecimal("99999"), new BigDecimal("113.71"));

    private final BigDecimal seuilMin;
    private final BigDecimal seuilMax;
    private final BigDecimal prixUnitaire; // Prix par kWh en FCFA

    public static TrancheElectricite determinerTranche(BigDecimal consommation) {
        for (TrancheElectricite tranche : values()) {
            if (consommation.compareTo(tranche.seuilMin) >= 0 &&
                    consommation.compareTo(tranche.seuilMax) < 0) {
                return tranche;
            }
        }
        return TRANCHE_4; // Par défaut la tranche la plus élevée
    }
}

