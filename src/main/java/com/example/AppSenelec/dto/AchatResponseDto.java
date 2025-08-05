package com.example.AppSenelec.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AchatResponseDto {
    private String reference;
    private BigDecimal kilowatt;
    private String numeroCompteur;
    private BigDecimal montant;
    private String message;
    private Boolean success;
}
