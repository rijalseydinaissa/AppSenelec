package com.example.AppSenelec.exception;

public class CompteurInactifException extends CompteurException {
    public CompteurInactifException(String numeroCompteur) {
        super("Le compteur " + numeroCompteur + " est inactif");
    }
}
