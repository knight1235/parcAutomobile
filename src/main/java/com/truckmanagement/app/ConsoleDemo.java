package com.truckmanagement.app;

import com.truckmanagement.database.DatabaseConfig;
import com.truckmanagement.database.SchemaInitializer;
import com.truckmanagement.exception.DateInvalideException;
import com.truckmanagement.exception.DateTimeInvalideException;
import com.truckmanagement.exception.PermisInsuffisantException;
import com.truckmanagement.exception.VehiculeIndisponibleException;
import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.Date;
import com.truckmanagement.model.DateTime;
import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;
import com.truckmanagement.service.FlotteService;

import java.time.LocalDate;

/**
 * Scénario du sujet en mode console, sur une base en mémoire : 4 chauffeurs, 5 véhicules
 * (plus les missions de départ), et un tableau TMission de 4 places qui ne reçoit que des missions validées.
 */
public class ConsoleDemo {

    private static final int CAPACITE_MISSIONS = 4;

    private final FlotteService service;
    private final Chauffeur[] lesChauffeurs;
    private final Vehicule[] lesVehicules;
    private final Mission[] TMission = new Mission[CAPACITE_MISSIONS];
    private int nbMissions;

    public ConsoleDemo() {
        DatabaseConfig config = DatabaseConfig.enMemoire();
        SchemaInitializer.initialiser(config);
        this.service = new FlotteService(config);
        this.lesChauffeurs = service.listerChauffeurs().toArray(new Chauffeur[0]);
        this.lesVehicules = service.listerVehicules().toArray(new Vehicule[0]);
    }

    public void run() {
        montrerDatesInvalides();
        montrerChauffeursInvalides();
        titre("Chauffeurs");
        for (Chauffeur c : lesChauffeurs) c.affiche();
        titre("Véhicules");
        for (Vehicule v : lesVehicules) v.affiche();
        titre("Affectation des missions");
        planifier();
        titre("Missions validées");
        for (int i = 0; i < nbMissions; i++) System.out.println(TMission[i]);
    }

    /** Montre que les dates invalides sont refusées dès la construction. */
    private void montrerDatesInvalides() {
        titre("Contrôle des dates");
        try {
            new Date(31, 2, 2027).affiche();
        } catch (DateInvalideException e) {
            System.out.println("✗ " + e.getMessage());
        }
        try {
            new DateTime(15, 3, 2027, 25, 0, 0).affiche();
        } catch (DateTimeInvalideException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    /** Montre les deux règles d'embauche : CIN de 8 caractères et 20 ans minimum. */
    private void montrerChauffeursInvalides() {
        titre("Contrôle des chauffeurs");
        try {
            service.ajouterChauffeur("123", "Test", "Court", Date.de(LocalDate.of(1990, 1, 1)), "tourisme");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
        try {
            service.ajouterChauffeur("55555555", "Test", "Jeune", Date.de(LocalDate.now().minusYears(19)), "tourisme");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    /** Chaque affectation est tentée à part : un échec déclenche une alternative valide. */
    private void planifier() {
        DateTime jour;
        try {
            jour = new DateTime(15, 3, 2027, 8, 0, 0);
        } catch (DateTimeInvalideException e) {
            System.out.println("✗ " + e.getMessage());
            return;
        }
        Chauffeur ahmed = chauffeur("11111111"), sami = chauffeur("22222222"), karim = chauffeur("33333333"), youssef = chauffeur("44444444");
        Vehicule peugeot = vehicule("123 TUN 4567"), renault = vehicule("234 TUN 5678");
        Vehicule actros = vehicule("345 TUN 6789"), isuzu = vehicule("456 TUN 7890");

        tenterAvecRepli(ahmed, peugeot, ahmed, peugeot, jour);
        tenterAvecRepli(karim, actros, karim, renault, jour);   // permis tourisme sur poids lourd
        tenterAvecRepli(sami, peugeot, sami, actros, jour);     // Peugeot déjà prise ce jour-là
        tenterAvecRepli(youssef, isuzu, youssef, isuzu, jour);
    }

    private void tenterAvecRepli(Chauffeur c, Vehicule v, Chauffeur cAlt, Vehicule vAlt, DateTime jour) {
        if (!tenter(c, v, jour)) {
            System.out.println("  → alternative : " + cAlt.getPrenom() + " avec " + vAlt.getMarque());
            tenter(cAlt, vAlt, jour);
        }
    }

    private boolean tenter(Chauffeur c, Vehicule v, DateTime jour) {
        try {
            Mission m = service.affecterMission(c.getCin(), v.getMatricule(), jour);
            TMission[nbMissions++] = m;
            System.out.println("✓ " + m);
            return true;
        } catch (PermisInsuffisantException e) {
            System.out.println("✗ " + e.getMessage());
        } catch (VehiculeIndisponibleException e) {
            System.out.println("✗ " + e.getMessage());
        }
        return false;
    }

    private Chauffeur chauffeur(String cin) {
        for (Chauffeur c : lesChauffeurs) {
            if (c.getCin().equals(cin)) return c;
        }
        throw new IllegalStateException("Chauffeur absent des données de départ : " + cin);
    }

    private Vehicule vehicule(String matricule) {
        for (Vehicule v : lesVehicules) {
            if (v.getMatricule().equals(matricule)) return v;
        }
        throw new IllegalStateException("Véhicule absent des données de départ : " + matricule);
    }

    private static void titre(String texte) {
        System.out.println("\n=== " + texte + " ===");
    }
}
