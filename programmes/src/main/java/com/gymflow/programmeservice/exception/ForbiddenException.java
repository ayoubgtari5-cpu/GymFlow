package com.gymflow.programmeservice.exception;

/** 403 : action reservee au coach auteur du programme. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
