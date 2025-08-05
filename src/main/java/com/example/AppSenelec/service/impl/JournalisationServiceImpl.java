package com.example.AppSenelec.service.impl;

import com.example.AppSenelec.entity.JournalDemande;
import com.example.AppSenelec.enums.StatutDemande;
import com.example.AppSenelec.repository.JournalDemandeRepository;
import com.example.AppSenelec.service.interfaces.JournalisationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class JournalisationServiceImpl implements JournalisationService {

    private final JournalDemandeRepository journalRepository;

    @Override
    public void journaliserDemande(String numeroCompteur, String operation,
                                   StatutDemande statut, String donneesEntree,
                                   String donneesSortie, String messageErreur,
                                   Long dureeTraitement) {

        JournalDemande journal = JournalDemande.builder()
                .numeroCompteur(numeroCompteur)
                .operation(operation)
                .statut(statut)
                .donneesEntree(donneesEntree)
                .donneesSortie(donneesSortie)
                .messageErreur(messageErreur)
                .dureeTraitement(dureeTraitement)
                .build();

        journalRepository.save(journal);
        log.debug("Demande journalisée: {} - {} - {}", operation, numeroCompteur, statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalDemande> obtenirJournalParCompteur(String numeroCompteur) {
        return journalRepository.findByNumeroCompteurOrderByDateDemandeDesc(numeroCompteur);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalDemande> obtenirJournalParStatut(StatutDemande statut) {
        return journalRepository.findByStatutOrderByDateDemandeDesc(statut);
    }
}
