package com.truckmanagement.model;

import com.truckmanagement.exception.PermisInsuffisantException;

/** Véhicule du parc ; sa catégorie découle uniquement de son tonnage. */
public class Vehicule {

    /** À partir de ce tonnage (en tonnes), le véhicule est un poids lourd. */
    public static final double SEUIL_POIDS_LOURD = 3.5;

    private String matricule;
    private String marque;
    private int puissance;
    private String couleur;
    private double tonnage;

    public Vehicule() {
        this("", "", 0, "", 0);
    }

    public Vehicule(String matricule, String marque, int puissance, String couleur, double tonnage) {
        this.matricule = matricule;
        this.marque = marque;
        this.puissance = puissance;
        this.couleur = couleur;
        this.tonnage = tonnage;
    }

    public boolean isPoidsLourd() {
        return tonnage >= SEUIL_POIDS_LOURD;
    }

    /** « poids lourds » ou « tourisme », les deux libellés utilisés pour les permis. */
    public String getCategorie() {
        return isPoidsLourd() ? Chauffeur.POIDS_LOURDS : Chauffeur.TOURISME;
    }

    /** Même contrôle que {@link Chauffeur#verif(Vehicule)}, vu depuis le véhicule. */
    public void verif(Chauffeur c) throws PermisInsuffisantException {
        c.verif(this);
    }

    public void affiche() {
        System.out.println(this);
    }

    public String getMatricule() { return matricule; }
    public String getMarque() { return marque; }
    public int getPuissance() { return puissance; }
    public String getCouleur() { return couleur; }
    public double getTonnage() { return tonnage; }

    public void setMatricule(String matricule) { this.matricule = matricule; }
    public void setMarque(String marque) { this.marque = marque; }
    public void setPuissance(int puissance) { this.puissance = puissance; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public void setTonnage(double tonnage) { this.tonnage = tonnage; }

    @Override
    public String toString() {
        return String.format("Véhicule [%s] %s, %d CV, %s, %.1f t (%s)",
                matricule, marque, puissance, couleur, tonnage, getCategorie());
    }
}
