package com.truckmanagement.exception;

/** Levée quand la date ou l'heure (heure, minute, seconde) d'un DateTime est invalide. */
public class DateTimeInvalideException extends Exception {

    public DateTimeInvalideException(String message) {
        super(message);
    }

    public DateTimeInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
