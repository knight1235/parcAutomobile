package com.truckmanagement.model;

import java.time.LocalDate;
import java.time.Period;

/** Personne identifiée par son nom, son prénom et sa date de naissance. */
public class Personne {

    private String nom;
    private String prenom;
    private Date dateNaissance;

    public Personne() {
        this("", "", null);
    }

    public Personne(String nom, String prenom, Date dateNaissance) {
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
    }

    /** Âge en années révolues ; 0 si la date de naissance est inconnue. */
    public int age() {
        if (dateNaissance == null) {
            return 0;
        }
        return Period.between(dateNaissance.toLocalDate(), LocalDate.now()).getYears();
    }

    public void affiche() {
        System.out.println(this);
    }

    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public Date getDateNaissance() { return dateNaissance; }

    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setDateNaissance(Date dateNaissance) { this.dateNaissance = dateNaissance; }

    @Override
    public String toString() {
        String naissance = dateNaissance == null ? "date de naissance inconnue" : "né(e) le " + dateNaissance;
        return nom + " " + prenom + " (" + naissance + ", " + age() + " ans)";
    }
}
