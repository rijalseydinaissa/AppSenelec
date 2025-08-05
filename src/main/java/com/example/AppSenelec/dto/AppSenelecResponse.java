package com.example.AppSenelec.dto;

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
public class AppSenelecResponse {
    private boolean success;
    private String message;
    private PurchaseData purchase;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseData {
        private String reference;
        private String numeroCompteur;
        private BigDecimal montant;
        private BigDecimal kilowatt;
        private BigDecimal prixUnitaire;
        private String tranche;
        private LocalDateTime dateAchat;
        private String woyofalCode;
        private String meterNumber;
        private Double amount;
        private Integer kilowattHours;
    }
}
