package com.example.AppSenelec.service.interfaces;

import com.example.AppSenelec.entity.JournalDemande;
import com.example.AppSenelec.enums.StatutDemande;

import java.util.List;

public interface JournalisationService {
    void journaliserDemande(String numeroCompteur, String operation,
                            StatutDemande statut, String donneesEntree,
                            String donneesSortie, String messageErreur,
                            Long dureeTraitement);

    List<JournalDemande> obtenirJournalParCompteur(String numeroCompteur);
    List<JournalDemande> obtenirJournalParStatut(StatutDemande statut);
}
