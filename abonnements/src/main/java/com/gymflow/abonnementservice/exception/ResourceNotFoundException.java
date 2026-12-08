package com.gymflow.abonnementservice.exception;

/** 404 : la ressource demandee n'existe pas. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Long id) {
        this(resource + " " + id + " introuvable");
    }
}
