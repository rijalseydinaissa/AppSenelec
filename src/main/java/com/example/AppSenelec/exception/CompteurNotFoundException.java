package com.example.AppSenelec.exception;

public class CompteurNotFoundException extends CompteurException {
    public CompteurNotFoundException(String numeroCompteur) {
        super("Compteur non trouvé: " + numeroCompteur);
    }
}
