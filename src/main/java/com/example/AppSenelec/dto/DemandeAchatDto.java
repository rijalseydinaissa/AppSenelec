package com.example.AppSenelec.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandeAchatDto {

    @JsonProperty("numeroCompteur")
    @JsonAlias({"meterNumber"}) // Accepte aussi "meterNumber" venant de MaxitApplication
    @NotBlank(message = "Le numéro de compteur est obligatoire")
    private String numeroCompteur;

    @JsonProperty("montant")
    @JsonAlias({"amount"}) // Accepte aussi "amount" venant de MaxitApplication
    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être positif")
    private BigDecimal montant;
}
