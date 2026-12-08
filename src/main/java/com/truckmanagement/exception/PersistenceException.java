package com.truckmanagement.exception;

/**
 * Erreur technique d'accès à la base. Non contrôlée volontairement : l'interface
 * ne peut rien corriger au cas par cas, elle affiche simplement le message.
 */
public class PersistenceException extends RuntimeException {

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
