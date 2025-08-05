package com.example.AppSenelec.service.interfaces;

import com.example.AppSenelec.entity.Compteur;

public interface CompteurService {
    Compteur verifierExistenceCompteur(String numeroCompteur);
    boolean compteurExiste(String numeroCompteur);
    boolean compteurEstActif(String numeroCompteur);
}
