
package com.example.AppSenelec.controller;

import com.example.AppSenelec.dto.AchatResponseDto;
import com.example.AppSenelec.dto.AppSenelecResponse;
import com.example.AppSenelec.dto.DemandeAchatDto;
import com.example.AppSenelec.dto.ErrorResponseDto;
import com.example.AppSenelec.entity.Achat;
import com.example.AppSenelec.entity.JournalDemande;
import com.example.AppSenelec.exception.CompteurException;
import com.example.AppSenelec.service.interfaces.AchatService;
import com.example.AppSenelec.service.interfaces.CompteurService;
import com.example.AppSenelec.service.interfaces.JournalisationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/senelec")
@RequiredArgsConstructor
@Slf4j
@Validated
public class SenelecController {

    private final AchatService achatService;
    private final CompteurService compteurService;
    private final JournalisationService journalisationService;

    @PostMapping("/purchase")
    public ResponseEntity<AppSenelecResponse> purchaseWoyofal(@RequestBody Map<String, Object> request) {
        try {
            // Extraire les données de la requête
            String meterNumber = (String) request.get("meterNumber");
            Object amountObj = request.get("amount");

            log.info("Demande d'achat Woyofal reçue - Compteur: {}, Montant: {}", meterNumber, amountObj);

            // Convertir le montant en BigDecimal
            BigDecimal amount;
            if (amountObj instanceof Double) {
                amount = BigDecimal.valueOf((Double) amountObj);
            } else if (amountObj instanceof Integer) {
                amount = BigDecimal.valueOf((Integer) amountObj);
            } else if (amountObj instanceof String) {
                amount = new BigDecimal((String) amountObj);
            } else {
                throw new IllegalArgumentException("Format de montant invalide");
            }

            // Créer la demande d'achat
            DemandeAchatDto demandeAchat = DemandeAchatDto.builder()
                    .numeroCompteur(meterNumber)
                    .montant(amount)
                    .build();

            // Appeler le service
            AchatResponseDto achatResponse = achatService.genererAchat(demandeAchat);

            // Convertir vers AppSenelecResponse
            AppSenelecResponse response = convertToAppSenelecResponse(achatResponse);

            log.info("Achat Woyofal traité - Success: {}, Référence: {}",
                    response.isSuccess(),
                    response.getPurchase() != null ? response.getPurchase().getReference() : "N/A");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur lors de l'achat Woyofal", e);

            AppSenelecResponse errorResponse = AppSenelecResponse.builder()
                    .success(false)
                    .message("Erreur lors du traitement de l'achat: " + e.getMessage())
                    .purchase(null)
                    .build();

            return ResponseEntity.ok(errorResponse);
        }
    }

    @PostMapping("/generer-achat")
    public ResponseEntity<AchatResponseDto> genererAchat(@Valid @RequestBody DemandeAchatDto demandeAchat) {
        log.info("Demande d'achat reçue pour compteur: {}", demandeAchat.getNumeroCompteur());

        AchatResponseDto response = achatService.genererAchat(demandeAchat);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/compteurs/{numeroCompteur}/existence")
    public ResponseEntity<Boolean> verifierExistenceCompteur(@PathVariable String numeroCompteur) {
        log.info("Vérification d'existence du compteur: {}", numeroCompteur);

        boolean existe = compteurService.compteurExiste(numeroCompteur);
        return ResponseEntity.ok(existe);
    }

    @GetMapping("/compteurs/{numeroCompteur}/actif")
    public ResponseEntity<Boolean> verifierCompteurActif(@PathVariable String numeroCompteur) {
        log.info("Vérification du statut actif du compteur: {}", numeroCompteur);

        boolean actif = compteurService.compteurEstActif(numeroCompteur);
        return ResponseEntity.ok(actif);
    }

    @GetMapping("/compteurs/{numeroCompteur}/achats")
    public ResponseEntity<List<Achat>> obtenirHistoriqueAchats(@PathVariable String numeroCompteur) {
        log.info("Demande d'historique des achats pour compteur: {}", numeroCompteur);

        List<Achat> achats = achatService.obtenirHistoriqueAchats(numeroCompteur);
        return ResponseEntity.ok(achats);
    }

    @GetMapping("/compteurs/{numeroCompteur}/journal")
    public ResponseEntity<List<JournalDemande>> obtenirJournalCompteur(@PathVariable String numeroCompteur) {
        log.info("Demande du journal pour compteur: {}", numeroCompteur);

        List<JournalDemande> journal = journalisationService.obtenirJournalParCompteur(numeroCompteur);
        return ResponseEntity.ok(journal);
    }

    // Méthode utilitaire pour convertir AchatResponseDto vers AppSenelecResponse
    private AppSenelecResponse convertToAppSenelecResponse(AchatResponseDto achatResponse) {
        if (achatResponse == null) {
            return AppSenelecResponse.builder()
                    .success(false)
                    .message("Réponse d'achat vide")
                    .purchase(null)
                    .build();
        }

        // Vérifier le succès
        boolean success = achatResponse.getSuccess() != null && achatResponse.getSuccess();

        if (success && achatResponse.getReference() != null) {
            // Créer les données d'achat
            AppSenelecResponse.PurchaseData purchaseData = AppSenelecResponse.PurchaseData.builder()
                    .reference(achatResponse.getReference())
                    .numeroCompteur(achatResponse.getNumeroCompteur())
                    .meterNumber(achatResponse.getNumeroCompteur()) // Alias pour compatibilité
                    .montant(achatResponse.getMontant())
                    .amount(achatResponse.getMontant() != null ? achatResponse.getMontant().doubleValue() : null) // Alias
                    .kilowatt(achatResponse.getKilowatt())
                    .kilowattHours(achatResponse.getKilowatt() != null ? achatResponse.getKilowatt().intValue() : null) // Alias
                    .woyofalCode(generateWoyofalCode(achatResponse.getReference()))
                    .dateAchat(LocalDateTime.now())
                    .build();

            return AppSenelecResponse.builder()
                    .success(true)
                    .message(achatResponse.getMessage())
                    .purchase(purchaseData)
                    .build();
        } else {
            return AppSenelecResponse.builder()
                    .success(false)
                    .message(achatResponse.getMessage() != null ? achatResponse.getMessage() : "Échec de l'achat")
                    .purchase(null)
                    .build();
        }
    }

    // Méthode pour générer le code Woyofal
    private String generateWoyofalCode(String reference) {
        if (reference == null) return null;

        // Générer un code Woyofal de 16 chiffres basé sur la référence
        String timestamp = String.valueOf(System.currentTimeMillis());
        String refDigits = reference.replaceAll("[^0-9]", "");
        Random random = new Random();

        StringBuilder code = new StringBuilder();

        // Utiliser les chiffres de la référence (max 6)
        if (refDigits.length() > 0) {
            code.append(refDigits.substring(0, Math.min(6, refDigits.length())));
        }

        // Ajouter les 6 derniers chiffres du timestamp
        code.append(timestamp.substring(Math.max(0, timestamp.length() - 6)));

        // Ajouter des chiffres aléatoires pour compléter
        while (code.length() < 16) {
            code.append(random.nextInt(10));
        }

        return code.substring(0, 16);
    }

    @ExceptionHandler(CompteurException.class)
    public ResponseEntity<ErrorResponseDto> handleCompteurException(CompteurException ex) {
        log.error("Erreur compteur: {}", ex.getMessage());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .code("COMPTEUR_ERROR")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .details("Erreur liée au compteur électrique")
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneralException(Exception ex) {
        log.error("Erreur inattendue: {}", ex.getMessage(), ex);

        ErrorResponseDto error = ErrorResponseDto.builder()
                .code("INTERNAL_ERROR")
                .message("Une erreur inattendue s'est produite")
                .timestamp(LocalDateTime.now())
                .details(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}