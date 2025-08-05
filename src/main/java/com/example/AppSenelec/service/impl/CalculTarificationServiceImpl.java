package com.example.AppSenelec.service.impl;

import com.example.AppSenelec.enums.TrancheElectricite;
import com.example.AppSenelec.service.interfaces.CalculTarificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class CalculTarificationServiceImpl implements CalculTarificationService {

    @Override
    public BigDecimal calculerKilowatt(BigDecimal montant) {
        log.debug("Calcul des kilowatts pour le montant: {}", montant);

        BigDecimal kilowattTotal = BigDecimal.ZERO;
        BigDecimal montantRestant = montant;

        // Calcul par tranche progressive
        for (TrancheElectricite tranche : TrancheElectricite.values()) {
            if (montantRestant.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal capaciteTrancheEnFcfa = tranche.getSeuilMax()
                    .subtract(tranche.getSeuilMin())
                    .multiply(tranche.getPrixUnitaire());

            BigDecimal montantPourCetteTranche = montantRestant.min(capaciteTrancheEnFcfa);
            BigDecimal kilowattPourCetteTranche = montantPourCetteTranche
                    .divide(tranche.getPrixUnitaire(), 2, RoundingMode.HALF_UP);

            kilowattTotal = kilowattTotal.add(kilowattPourCetteTranche);
            montantRestant = montantRestant.subtract(montantPourCetteTranche);

            log.debug("Tranche {}: {} kWh pour {} FCFA",
                    tranche, kilowattPourCetteTranche, montantPourCetteTranche);
        }

        log.debug("Total calculé: {} kWh pour {} FCFA", kilowattTotal, montant);
        return kilowattTotal;
    }

    @Override
    public TrancheElectricite determinerTrancheOptimale(BigDecimal montant) {
        // Détermine la tranche principale basée sur le montant
        BigDecimal kilowattEstime = calculerKilowatt(montant);
        return TrancheElectricite.determinerTranche(kilowattEstime);
    }

    @Override
    public BigDecimal calculerPrixUnitaire(TrancheElectricite tranche) {
        return tranche.getPrixUnitaire();
    }
}
