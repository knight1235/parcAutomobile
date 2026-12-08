package com.truckmanagement.exception;

/** Levée quand le permis d'un chauffeur ne l'autorise pas à conduire le véhicule demandé. */
public class PermisInsuffisantException extends Exception {

    public PermisInsuffisantException(String message) {
        super(message);
    }

    public PermisInsuffisantException(String message, Throwable cause) {
        super(message, cause);
    }
}
