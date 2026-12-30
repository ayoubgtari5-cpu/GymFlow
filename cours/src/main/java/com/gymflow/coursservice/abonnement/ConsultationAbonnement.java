package com.gymflow.coursservice.abonnement;

import feign.FeignException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Communication synchrone Cours -> Abonnements (OpenFeign) :
 * renvoie l'abonnement actif d'un membre, lu dans abonnement-service.
 */
@Service
public class ConsultationAbonnement {

    private final ObjectProvider<AbonnementsClient> client;

    public ConsultationAbonnement(ObjectProvider<AbonnementsClient> client) {
        this.client = client;
    }

    public AbonnementDto abonnementActif(String membreId) {
        AbonnementsClient abonnements = client.getIfAvailable();
        if (abonnements == null) {   // profil "demo" : pas de client Feign
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Client Abonnements desactive (profil demo)");
        }
        try {
            return abonnements.abonnementActif(membreId);
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun abonnement actif pour le membre " + membreId);
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "abonnement-service est indisponible");
        }
    }
}
