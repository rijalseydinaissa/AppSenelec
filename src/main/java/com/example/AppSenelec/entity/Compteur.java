package com.example.AppSenelec.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "compteurs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Compteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_compteur", unique = true, nullable = false)
    private String numeroCompteur;

    @Column(name = "nom_proprietaire", nullable = false)
    private String nomProprietaire;

    @Column(name = "adresse")
    private String adresse;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Column(name = "solde_actuel", precision = 10, scale = 2)
    private BigDecimal soldeActuel = BigDecimal.ZERO;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateModification = LocalDateTime.now();
    }
}
