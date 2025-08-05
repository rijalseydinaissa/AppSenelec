package com.example.AppSenelec.service.impl;

import com.example.AppSenelec.entity.Compteur;
import com.example.AppSenelec.exception.CompteurInactifException;
import com.example.AppSenelec.exception.CompteurNotFoundException;
import com.example.AppSenelec.repository.CompteurRepository;
import com.example.AppSenelec.service.interfaces.CompteurService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CompteurServiceImpl implements CompteurService {

    private final CompteurRepository compteurRepository;

    @Override
    public Compteur verifierExistenceCompteur(String numeroCompteur) {
        log.debug("Vérification de l'existence du compteur: {}", numeroCompteur);

        Compteur compteur = compteurRepository.findByNumeroCompteur(numeroCompteur)
                .orElseThrow(() -> new CompteurNotFoundException(numeroCompteur));

        if (!compteur.getActif()) {
            throw new CompteurInactifException(numeroCompteur);
        }

        log.debug("Compteur {} vérifié avec succès", numeroCompteur);
        return compteur;
    }

    @Override
    public boolean compteurExiste(String numeroCompteur) {
        return compteurRepository.existsByNumeroCompteur(numeroCompteur);
    }

    @Override
    public boolean compteurEstActif(String numeroCompteur) {
        return compteurRepository.findActiveCompteurByNumero(numeroCompteur).isPresent();
    }
}
