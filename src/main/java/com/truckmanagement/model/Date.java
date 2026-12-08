package com.truckmanagement.model;

import com.truckmanagement.exception.DateInvalideException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;

/** Date du calendrier (jour, mois, année), toujours valide une fois construite. */
public class Date {

    private static final int ANNEE_MIN = 1;
    private static final int ANNEE_MAX = 9999;

    private final int jour;
    private final int mois;
    private final int annee;

    /** @throws DateInvalideException si l'un des trois champs est hors des bornes du calendrier */
    public Date(int jour, int mois, int annee) throws DateInvalideException {
        verifier(jour, mois, annee);
        this.jour = jour;
        this.mois = mois;
        this.annee = annee;
    }

    /**
     * Le mois et l'année sont contrôlés avant le jour : la longueur du mois
     * (28/29/30/31, années bissextiles incluses) n'a de sens que pour un mois valide.
     */
    private static void verifier(int jour, int mois, int annee) throws DateInvalideException {
        if (annee < ANNEE_MIN || annee > ANNEE_MAX) {
            throw new DateInvalideException("Année invalide : " + annee + " (attendu " + ANNEE_MIN + " à " + ANNEE_MAX + ").");
        }
        if (mois < 1 || mois > 12) {
            throw new DateInvalideException("Mois invalide : " + mois + " (attendu 1 à 12).");
        }
        int joursDuMois = YearMonth.of(annee, mois).lengthOfMonth();
        if (jour < 1 || jour > joursDuMois) {
            throw new DateInvalideException("Jour invalide : " + jour + " (le mois " + mois + "/" + annee + " a " + joursDuMois + " jours).");
        }
    }

    /** Convertit une date issue de la base ou de java.time, déjà valide par construction. */
    public static Date de(LocalDate d) {
        try {
            return new Date(d.getDayOfMonth(), d.getMonthValue(), d.getYear());
        } catch (DateInvalideException e) {
            throw new IllegalStateException("Un LocalDate ne peut pas être invalide", e);
        }
    }

    public LocalDate toLocalDate() {
        return LocalDate.of(annee, mois, jour);
    }

    public int getJour() { return jour; }
    public int getMois() { return mois; }
    public int getAnnee() { return annee; }

    public void affiche() {
        System.out.println(this);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Date d && jour == d.jour && mois == d.mois && annee == d.annee;
    }

    @Override
    public int hashCode() {
        return Objects.hash(jour, mois, annee);
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d", jour, mois, annee);
    }
}
