package com.truckmanagement.exception;

/** Levée quand jour, mois ou année ne forment pas une date réelle du calendrier. */
public class DateInvalideException extends Exception {

    public DateInvalideException(String message) {
        super(message);
    }

    public DateInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
