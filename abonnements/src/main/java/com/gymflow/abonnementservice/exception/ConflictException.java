package com.gymflow.abonnementservice.exception;

/** 409 : l'operation est incompatible avec l'etat actuel des donnees. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
