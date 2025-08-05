package com.example.AppSenelec.entity;

import com.example.AppSenelec.enums.StatutDemande;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "journal_demandes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JournalDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_compteur")
    private String numeroCompteur;

    @Column(name = "operation", nullable = false)
    private String operation;

    @Column(name = "statut", nullable = false)
    @Enumerated(EnumType.STRING)
    private StatutDemande statut;

    @Column(name = "message_erreur")
    private String messageErreur;

    @Column(name = "donnees_entree", columnDefinition = "TEXT")
    private String donneesEntree;

    @Column(name = "donnees_sortie", columnDefinition = "TEXT")
    private String donneesSortie;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    @Column(name = "duree_traitement")
    private Long dureeTraitement; // en millisecondes

    @PrePersist
    protected void onCreate() {
        dateDemande = LocalDateTime.now();
    }
}
