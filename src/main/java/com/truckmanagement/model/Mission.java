package com.truckmanagement.model;

import com.truckmanagement.exception.PermisInsuffisantException;

/** Affectation d'un chauffeur à un véhicule à un instant donné. */
public class Mission {

    private int id;
    private final Chauffeur chauffeur;
    private final Vehicule vehicule;
    private final DateTime dateTimeMission;

    /**
     * La vérification du permis est faite ici, dans le constructeur : si elle échoue,
     * l'exception interrompt la construction et aucune Mission invalide n'existe jamais.
     *
     * @throws PermisInsuffisantException si le chauffeur ne peut pas conduire ce véhicule
     */
    public Mission(Chauffeur chauffeur, Vehicule vehicule, DateTime dateTimeMission)
            throws PermisInsuffisantException {
        chauffeur.verif(vehicule);
        this.chauffeur = chauffeur;
        this.vehicule = vehicule;
        this.dateTimeMission = dateTimeMission;
    }

    /** Mission déjà enregistrée en base (identifiant connu). */
    public Mission(int id, Chauffeur chauffeur, Vehicule vehicule, DateTime dateTimeMission)
            throws PermisInsuffisantException {
        this(chauffeur, vehicule, dateTimeMission);
        this.id = id;
    }

    public int getId() { return id; }
    public Chauffeur getChauffeur() { return chauffeur; }
    public Vehicule getVehicule() { return vehicule; }
    public DateTime getDateTimeMission() { return dateTimeMission; }

    /** Renseigné par la couche DAO après l'insertion. */
    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return "Mission #" + id + " le " + dateTimeMission + " : "
                + chauffeur.getPrenom() + " " + chauffeur.getNom() + " conduit "
                + vehicule.getMarque() + " (" + vehicule.getMatricule() + ")";
    }
}
