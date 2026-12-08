package com.truckmanagement.exception;

/** Levée quand un véhicule est déjà affecté à une autre mission le même jour. */
public class VehiculeIndisponibleException extends Exception {

    public VehiculeIndisponibleException(String message) {
        super(message);
    }

    public VehiculeIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
