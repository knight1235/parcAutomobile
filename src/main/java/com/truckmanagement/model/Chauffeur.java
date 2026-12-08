package com.truckmanagement.model;

import com.truckmanagement.exception.PermisInsuffisantException;

import java.time.LocalDate;

/** Personne titulaire d'un permis « tourisme » ou « poids lourds ». */
public class Chauffeur extends Personne {

    public static final String TOURISME = "tourisme";
    public static final String POIDS_LOURDS = "poids lourds";
    public static final int AGE_MINIMUM = 20;
    public static final int LONGUEUR_CIN = 8;

    private String cin;
    private String permis;

    public Chauffeur() {
        super();
        this.cin = "";
        this.permis = TOURISME;
    }

    /** @throws IllegalArgumentException si le permis n'est ni « tourisme » ni « poids lourds » */
    public Chauffeur(String cin, String nom, String prenom, Date dateNaissance, String permis) {
        super(nom, prenom, dateNaissance);
        this.cin = cin;
        this.permis = normaliser(permis);
    }

    /** Casse et espaces ignorés, pour accepter « Poids Lourds » venant de la saisie ou de la base. */
    private static String normaliser(String permis) {
        String valeur = permis == null ? "" : permis.trim().toLowerCase();
        if (!valeur.equals(TOURISME) && !valeur.equals(POIDS_LOURDS)) {
            throw new IllegalArgumentException("Permis inconnu : « " + permis + " » (attendu : tourisme ou poids lourds).");
        }
        return valeur;
    }

    /**
     * Conditions d'embauche : CIN de 8 caractères, naissance plausible, 20 ans minimum.
     * Contrôlées à la saisie (service) et non à la construction, pour pouvoir relire
     * sans erreur d'anciens enregistrements.
     *
     * @throws IllegalArgumentException avec un message prêt à afficher
     */
    public void verifierConditions() {
        int longueur = cin == null ? 0 : cin.trim().length();
        if (longueur != LONGUEUR_CIN) {
            throw new IllegalArgumentException("Le CIN doit contenir exactement " + LONGUEUR_CIN + " caractères (saisi : " + longueur + ").");
        }
        if (getDateNaissance() == null || getDateNaissance().toLocalDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance est absente ou située dans le futur.");
        }
        if (age() < AGE_MINIMUM) {
            throw new IllegalArgumentException("Le chauffeur doit avoir au moins " + AGE_MINIMUM + " ans (âge calculé : " + age() + ").");
        }
    }

    /** Un permis poids lourds couvre aussi les véhicules de tourisme. */
    public boolean peutConduire(Vehicule v) {
        return !v.isPoidsLourd() || POIDS_LOURDS.equals(permis);
    }

    /**
     * Vérifie que ce chauffeur a le droit de conduire {@code v}.
     *
     * @throws PermisInsuffisantException si le véhicule est un poids lourd et le permis seulement « tourisme »
     */
    public void verif(Vehicule v) throws PermisInsuffisantException {
        if (!peutConduire(v)) {
            throw new PermisInsuffisantException(String.format(
                    "Permis insuffisant : %s %s (CIN %s) n'a que le permis « %s » et ne peut pas conduire "
                            + "le véhicule %s (%s, %.1f t), classé « poids lourds » à partir de %.1f t.",
                    getPrenom(), getNom(), cin, permis,
                    v.getMatricule(), v.getMarque(), v.getTonnage(), Vehicule.SEUIL_POIDS_LOURD));
        }
    }

    public String getCin() { return cin; }
    public String getPermis() { return permis; }

    public void setCin(String cin) { this.cin = cin; }
    public void setPermis(String permis) { this.permis = normaliser(permis); }

    @Override
    public void affiche() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return "Chauffeur [CIN " + cin + "] " + super.toString() + " - permis " + permis;
    }
}
