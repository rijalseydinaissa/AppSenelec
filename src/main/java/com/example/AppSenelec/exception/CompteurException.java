package com.example.AppSenelec.exception;

public class CompteurException extends RuntimeException {
    public CompteurException(String message) {
        super(message);
    }

    public CompteurException(String message, Throwable cause) {
        super(message, cause);
    }
}
