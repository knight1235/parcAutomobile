package com.truckmanagement.model;

import com.truckmanagement.exception.DateInvalideException;
import com.truckmanagement.exception.DateTimeInvalideException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/** Instant précis (date + heure), toujours valide une fois construit. */
public class DateTime {

    private final int jour;
    private final int mois;
    private final int annee;
    private final int heure;
    private final int minute;
    private final int seconde;

    /** @throws DateTimeInvalideException si la date ou l'heure est invalide */
    public DateTime(int jour, int mois, int annee, int heure, int minute, int seconde)
            throws DateTimeInvalideException {
        verifierDate(jour, mois, annee);
        verifierHeure(heure, minute, seconde);
        this.jour = jour;
        this.mois = mois;
        this.annee = annee;
        this.heure = heure;
        this.minute = minute;
        this.seconde = seconde;
    }

    /** La règle du calendrier reste dans Date : on la réutilise au lieu de la dupliquer. */
    private static void verifierDate(int jour, int mois, int annee) throws DateTimeInvalideException {
        try {
            new Date(jour, mois, annee);
        } catch (DateInvalideException e) {
            throw new DateTimeInvalideException("Date de mission invalide : " + e.getMessage(), e);
        }
    }

    private static void verifierHeure(int heure, int minute, int seconde) throws DateTimeInvalideException {
        if (heure < 0 || heure > 23) {
            throw new DateTimeInvalideException("Heure invalide : " + heure + " (attendu 0 à 23).");
        }
        if (minute < 0 || minute > 59) {
            throw new DateTimeInvalideException("Minute invalide : " + minute + " (attendu 0 à 59).");
        }
        if (seconde < 0 || seconde > 59) {
            throw new DateTimeInvalideException("Seconde invalide : " + seconde + " (attendu 0 à 59).");
        }
    }

    /** Convertit un TIMESTAMP lu en base, déjà valide par construction. */
    public static DateTime de(LocalDateTime t) {
        try {
            return new DateTime(t.getDayOfMonth(), t.getMonthValue(), t.getYear(),
                    t.getHour(), t.getMinute(), t.getSecond());
        } catch (DateTimeInvalideException e) {
            throw new IllegalStateException("Un LocalDateTime ne peut pas être invalide", e);
        }
    }

    public LocalDateTime toLocalDateTime() {
        return LocalDateTime.of(annee, mois, jour, heure, minute, seconde);
    }

    public LocalDate toLocalDate() {
        return LocalDate.of(annee, mois, jour);
    }

    public int getJour() { return jour; }
    public int getMois() { return mois; }
    public int getAnnee() { return annee; }
    public int getHeure() { return heure; }
    public int getMinute() { return minute; }
    public int getSeconde() { return seconde; }

    public void affiche() {
        System.out.println(this);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof DateTime d && toLocalDateTime().equals(d.toLocalDateTime());
    }

    @Override
    public int hashCode() {
        return Objects.hash(annee, mois, jour, heure, minute, seconde);
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d %02d:%02d:%02d", jour, mois, annee, heure, minute, seconde);
    }
}
