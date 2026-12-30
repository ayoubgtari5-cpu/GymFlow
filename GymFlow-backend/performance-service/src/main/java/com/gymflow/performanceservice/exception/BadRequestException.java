package com.gymflow.performanceservice.exception;

/** 400 : donnee incoherente avec le programme. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
