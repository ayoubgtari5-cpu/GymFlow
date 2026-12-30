package com.gymflow.performanceservice.exception;

/** 404 : la ressource demandee n'existe pas. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, String id) {
        super(resource + " with id " + id + " not found");
    }
}
