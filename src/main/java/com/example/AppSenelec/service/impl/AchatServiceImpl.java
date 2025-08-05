package com.example.AppSenelec.service.impl;

import com.example.AppSenelec.dto.AchatResponseDto;
import com.example.AppSenelec.dto.DemandeAchatDto;
import com.example.AppSenelec.entity.Achat;
import com.example.AppSenelec.entity.Compteur;
import com.example.AppSenelec.enums.StatutDemande;
import com.example.AppSenelec.enums.TrancheElectricite;
import com.example.AppSenelec.repository.AchatRepository;
import com.example.AppSenelec.service.interfaces.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AchatServiceImpl implements AchatService {

    private final CompteurService compteurService;
    private final CalculTarificationService calculTarificationService;
    private final ReferenceGeneratorService referenceGeneratorService;
    private final JournalisationService journalisationService;
    private final AchatRepository achatRepository;
    private final ObjectMapper objectMapper;

    @Override
    public AchatResponseDto genererAchat(DemandeAchatDto demandeAchat)  {
        long startTime = System.currentTimeMillis();
        String donneesEntree = null;
        String donneesSortie = null;

        try {
            donneesEntree = objectMapper.writeValueAsString(demandeAchat);
            log.info("Génération d'achat pour compteur: {}, montant: {}",
                    demandeAchat.getNumeroCompteur(), demandeAchat.getMontant());

            // 1. Vérifier l'existence du compteur (Principe de Responsabilité Unique)
            Compteur compteur = compteurService.verifierExistenceCompteur(demandeAchat.getNumeroCompteur());

            // 2. Calculer les kilowatts (Principe Ouvert/Fermé)
            BigDecimal kilowatt = calculTarificationService.calculerKilowatt(demandeAchat.getMontant());
            TrancheElectricite tranche = calculTarificationService.determinerTrancheOptimale(demandeAchat.getMontant());

            // 3. Générer la référence unique
            String reference = referenceGeneratorService.genererReference();

            // 4. Créer et sauvegarder l'achat
            Achat achat = Achat.builder()
                    .reference(reference)
                    .numeroCompteur(demandeAchat.getNumeroCompteur())
                    .montant(demandeAchat.getMontant())
                    .kilowatt(kilowatt)
                    .prixUnitaire(calculTarificationService.calculerPrixUnitaire(tranche))
                    .tranche(tranche)

                    .build();

            achatRepository.save(achat);
            // 5. Créer la réponse
            AchatResponseDto response = AchatResponseDto.builder()
                    .reference(reference)
                    .kilowatt(kilowatt)
                    .numeroCompteur(demandeAchat.getNumeroCompteur())
                    .montant(demandeAchat.getMontant())
                    .message("Achat généré avec succès")
                    .success(true)
                    .build();

            donneesSortie = objectMapper.writeValueAsString(response);
            // 6. Journaliser le succès
            long dureeTraitement = System.currentTimeMillis() - startTime;
            journalisationService.journaliserDemande(
                    demandeAchat.getNumeroCompteur(),
                    "GENERER_ACHAT",
                    StatutDemande.SUCCESS,
                    donneesEntree,
                    donneesSortie,
                    null,
                    dureeTraitement
            );

            log.info("Achat généré avec succès - Référence: {}, kWh: {}", reference, kilowatt);
            return response;

        } catch (Exception e) {
            // Journaliser l'erreur
            long dureeTraitement = System.currentTimeMillis() - startTime;
            journalisationService.journaliserDemande(
                    demandeAchat.getNumeroCompteur(),
                    "GENERER_ACHAT",
                    StatutDemande.ERREUR,
                    donneesEntree,
                    donneesSortie,
                    e.getMessage(),
                    dureeTraitement
            );
            log.error("Erreur lors de la génération d'achat pour compteur: {}",
                    demandeAchat.getNumeroCompteur(), e);
            throw new RuntimeException("Erreur lors de la génération d'achat", e) ;
        }
    }

    @Override
    @Transactional
    public List<Achat> obtenirHistoriqueAchats(String numeroCompteur) {
        log.debug("Récupération de l'historique des achats pour le compteur: {}", numeroCompteur);
        try {
            // Vérifier que le compteur existe
            compteurService.verifierExistenceCompteur(numeroCompteur);
            List<Achat> achats = achatRepository.findByNumeroCompteurOrderByDateAchatDesc(numeroCompteur);
            // Journaliser la consultation
            journalisationService.journaliserDemande(
                    numeroCompteur,
                    "CONSULTER_HISTORIQUE",
                    StatutDemande.SUCCESS,
                    numeroCompteur,
                    "Nombre d'achats trouvés: " + achats.size(),
                    null,
                    null
            );
            return achats;

        } catch (Exception e) {
            // Journaliser l'erreur
            journalisationService.journaliserDemande(
                    numeroCompteur,
                    "CONSULTER_HISTORIQUE",
                    StatutDemande.ERREUR,
                    numeroCompteur,
                    null,
                    e.getMessage(),
                    null
            );
            throw e;
        }
    }
}
