package com.truckmanagement.service;

import com.truckmanagement.dao.ChauffeurDao;
import com.truckmanagement.dao.MissionDao;
import com.truckmanagement.dao.VehiculeDao;
import com.truckmanagement.database.DatabaseConfig;
import com.truckmanagement.exception.PermisInsuffisantException;
import com.truckmanagement.exception.VehiculeIndisponibleException;
import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.Date;
import com.truckmanagement.model.DateTime;
import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Règles métier du parc : l'interface passe par ici, jamais directement par les DAO,
 * pour que chaque règle (permis, disponibilité, âge) soit appliquée au même endroit.
 */
public class FlotteService {

    private final ChauffeurDao chauffeurDao;
    private final VehiculeDao vehiculeDao;
    private final MissionDao missionDao;

    public FlotteService(DatabaseConfig config) {
        this.chauffeurDao = new ChauffeurDao(config);
        this.vehiculeDao = new VehiculeDao(config);
        this.missionDao = new MissionDao(config, chauffeurDao, vehiculeDao);
    }

    public List<Chauffeur> listerChauffeurs() {
        return chauffeurDao.findAll();
    }

    public List<Vehicule> listerVehicules() {
        return vehiculeDao.findAll();
    }

    public List<Mission> listerMissions() {
        return missionDao.findAll();
    }

    /** @throws IllegalArgumentException si une donnée est invalide (CIN ≠ 8 caractères, âge < 20, permis inconnu…) ou le CIN déjà pris */
    public Chauffeur ajouterChauffeur(String cin, String nom, String prenom, Date naissance, String permis) {
        Chauffeur chauffeur = construireChauffeurValide(cin, nom, prenom, naissance, permis);
        exiger(chauffeurDao.findByCin(chauffeur.getCin()).isEmpty(), "Un chauffeur avec le CIN " + chauffeur.getCin() + " existe déjà.");
        chauffeurDao.insert(chauffeur);
        return chauffeur;
    }

    /**
     * Modifie un chauffeur existant (le CIN, sa clé, ne change pas). Refusé si le nouveau permis
     * rendrait invalide une mission déjà enregistrée.
     */
    public Chauffeur modifierChauffeur(String cin, String nom, String prenom, Date naissance, String permis) {
        Chauffeur chauffeur = construireChauffeurValide(cin, nom, prenom, naissance, permis);
        exiger(chauffeurDao.findByCin(chauffeur.getCin()).isPresent(), "Aucun chauffeur avec le CIN " + chauffeur.getCin() + ".");
        verifierMissionsDuChauffeur(chauffeur);
        chauffeurDao.update(chauffeur);
        return chauffeur;
    }

    /** @throws IllegalArgumentException si une donnée est vide ou invalide, ou si le matricule existe déjà */
    public Vehicule ajouterVehicule(String matricule, String marque, int puissance, String couleur, double tonnage) {
        Vehicule vehicule = construireVehiculeValide(matricule, marque, puissance, couleur, tonnage);
        exiger(vehiculeDao.findByMatricule(vehicule.getMatricule()).isEmpty(), "Un véhicule avec le matricule " + vehicule.getMatricule() + " existe déjà.");
        vehiculeDao.insert(vehicule);
        return vehicule;
    }

    /** Modifie un véhicule existant ; refusé si son nouveau tonnage rendrait une mission invalide. */
    public Vehicule modifierVehicule(String matricule, String marque, int puissance, String couleur, double tonnage) {
        Vehicule vehicule = construireVehiculeValide(matricule, marque, puissance, couleur, tonnage);
        exiger(vehiculeDao.findByMatricule(vehicule.getMatricule()).isPresent(), "Aucun véhicule avec le matricule " + vehicule.getMatricule() + ".");
        verifierMissionsDuVehicule(vehicule);
        vehiculeDao.update(vehicule);
        return vehicule;
    }

    private Chauffeur construireChauffeurValide(String cin, String nom, String prenom, Date naissance, String permis) {
        exiger(!nom.isBlank() && !prenom.isBlank(), "Le nom et le prénom sont obligatoires.");
        Chauffeur chauffeur = new Chauffeur(cin.trim(), nom.trim(), prenom.trim(), naissance, permis);
        chauffeur.verifierConditions();
        return chauffeur;
    }

    private Vehicule construireVehiculeValide(String matricule, String marque, int puissance, String couleur, double tonnage) {
        exiger(!matricule.isBlank() && !marque.isBlank() && !couleur.isBlank(), "Matricule, marque et couleur sont obligatoires.");
        exiger(puissance > 0, "La puissance doit être strictement positive.");
        exiger(tonnage >= 0, "Le tonnage ne peut pas être négatif.");
        return new Vehicule(matricule.trim(), marque.trim(), puissance, couleur.trim(), tonnage);
    }

    /** Une modification ne doit jamais transformer une mission valide en mission interdite. */
    private void verifierMissionsDuChauffeur(Chauffeur modifie) {
        for (Mission m : missionDao.findAll()) {
            exiger(!m.getChauffeur().getCin().equals(modifie.getCin()) || modifie.peutConduire(m.getVehicule()),
                    "Modification refusée : la mission #" + m.getId() + " (" + m.getVehicule().getMarque() + ") deviendrait invalide avec ce permis.");
        }
    }

    private void verifierMissionsDuVehicule(Vehicule modifie) {
        for (Mission m : missionDao.findAll()) {
            exiger(!m.getVehicule().getMatricule().equals(modifie.getMatricule()) || m.getChauffeur().peutConduire(modifie),
                    "Modification refusée : la mission #" + m.getId() + " (" + m.getChauffeur().getPrenom() + ") deviendrait invalide avec ce tonnage.");
        }
    }

    /**
     * Crée et enregistre une mission. Le permis est contrôlé d'abord (par le constructeur de
     * Mission), la disponibilité ensuite : rien n'est écrit en base tant qu'une règle échoue.
     *
     * @throws PermisInsuffisantException    si le chauffeur ne peut pas conduire ce véhicule
     * @throws VehiculeIndisponibleException si le véhicule a déjà une mission ce jour-là
     * @throws IllegalArgumentException      si le chauffeur ou le véhicule n'existe pas
     */
    public Mission affecterMission(String cin, String matricule, DateTime quand)
            throws PermisInsuffisantException, VehiculeIndisponibleException {
        Chauffeur chauffeur = chauffeurDao.findByCin(cin)
                .orElseThrow(() -> new IllegalArgumentException("Chauffeur inconnu : " + cin));
        Vehicule vehicule = vehiculeDao.findByMatricule(matricule)
                .orElseThrow(() -> new IllegalArgumentException("Véhicule inconnu : " + matricule));
        Mission mission = new Mission(chauffeur, vehicule, quand);
        verifierDisponibilite(vehicule, quand);
        missionDao.insert(mission);
        return mission;
    }

    /** Véhicules que ce chauffeur a le droit de conduire et qui sont libres le jour demandé. */
    public List<Vehicule> vehiculesAlternatifs(Chauffeur chauffeur, DateTime quand) {
        Set<String> occupes = missionDao.matriculesOccupesLe(quand.toLocalDate());
        return vehiculeDao.findAll().stream()
                .filter(chauffeur::peutConduire)
                .filter(v -> !occupes.contains(v.getMatricule()))
                .toList();
    }

    public Set<String> matriculesOccupesLe(LocalDate jour) {
        return missionDao.matriculesOccupesLe(jour);
    }

    private void verifierDisponibilite(Vehicule vehicule, DateTime quand) throws VehiculeIndisponibleException {
        if (missionDao.existePourVehiculeLe(vehicule.getMatricule(), quand.toLocalDate())) {
            throw new VehiculeIndisponibleException(String.format(
                    "Véhicule indisponible : %s (%s) est déjà affecté à une mission le %s ; un véhicule ne peut servir qu'une fois par jour.",
                    vehicule.getMatricule(), vehicule.getMarque(), Date.de(quand.toLocalDate())));
        }
    }

    private static void exiger(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
