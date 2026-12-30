package com.gymflow.abonnementservice.exception;

/** 400 : la demande est bien formee mais refusee par une regle metier. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
