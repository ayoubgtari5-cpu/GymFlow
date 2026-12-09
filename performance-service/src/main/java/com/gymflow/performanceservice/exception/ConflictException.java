package com.gymflow.performanceservice.exception;

/** 409 : regle metier violee. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
