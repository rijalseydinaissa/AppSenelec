package com.example.AppSenelec.entity;

import com.example.AppSenelec.enums.TrancheElectricite;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "achats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Achat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", unique = true, nullable = false)
    private String reference;

    @Column(name = "numero_compteur", nullable = false)
    private String numeroCompteur;

    @Column(name = "montant", nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(name = "kilowatt", nullable = false, precision = 8, scale = 2)
    private BigDecimal kilowatt;

    @Column(name = "prix_unitaire", nullable = false, precision = 6, scale = 2)
    private BigDecimal prixUnitaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "tranche", nullable = false)
    private TrancheElectricite tranche;

    @Column(name = "date_achat", nullable = false)
    private LocalDateTime dateAchat;

    @PrePersist
    protected void onCreate() {
        dateAchat = LocalDateTime.now();
    }
}

