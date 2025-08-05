package com.example.AppSenelec.service.interfaces;

import com.example.AppSenelec.enums.TrancheElectricite;

import java.math.BigDecimal;

public interface CalculTarificationService {
    BigDecimal calculerKilowatt(BigDecimal montant);
    TrancheElectricite determinerTrancheOptimale(BigDecimal montant);
    BigDecimal calculerPrixUnitaire(TrancheElectricite tranche);
}

