package com.truckmanagement.dao;

import com.truckmanagement.database.DatabaseConfig;
import com.truckmanagement.exception.PermisInsuffisantException;
import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.DateTime;
import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Accès SQL à la table mission ; reconstruit les missions à partir des deux autres DAO. */
public class MissionDao {

    private record Ligne(int id, String cin, String matricule, LocalDateTime quand) {
    }

    private final DatabaseConfig config;
    private final ChauffeurDao chauffeurDao;
    private final VehiculeDao vehiculeDao;

    public MissionDao(DatabaseConfig config, ChauffeurDao chauffeurDao, VehiculeDao vehiculeDao) {
        this.config = config;
        this.chauffeurDao = chauffeurDao;
        this.vehiculeDao = vehiculeDao;
    }

    public List<Mission> findAll() {
        List<Mission> missions = new ArrayList<>();
        for (Ligne ligne : lireLignes()) {
            missions.add(reconstruire(ligne));
        }
        return missions;
    }

    /** Écrit la mission et recopie l'identifiant généré par la base dans l'objet. */
    public void insert(Mission m) {
        String sql = "INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES (?, ?, ?, ?)";
        LocalDateTime quand = m.getDateTimeMission().toLocalDateTime();
        try (Connection cx = config.ouvrirConnexion();
             PreparedStatement ps = cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getChauffeur().getCin());
            ps.setString(2, m.getVehicule().getMatricule());
            ps.setTimestamp(3, Timestamp.valueOf(quand));
            ps.setObject(4, quand.toLocalDate());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                cles.next();
                m.setId(cles.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenceException("Enregistrement de la mission impossible : " + e.getMessage(), e);
        }
    }

    public boolean existePourVehiculeLe(String matricule, LocalDate jour) {
        String sql = "SELECT COUNT(*) FROM mission WHERE matricule = ? AND jour_mission = ?";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, matricule);
            ps.setObject(2, jour);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Vérification de disponibilité impossible : " + e.getMessage(), e);
        }
    }

    public Set<String> matriculesOccupesLe(LocalDate jour) {
        String sql = "SELECT matricule FROM mission WHERE jour_mission = ?";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setObject(1, jour);
            try (ResultSet rs = ps.executeQuery()) {
                Set<String> matricules = new HashSet<>();
                while (rs.next()) {
                    matricules.add(rs.getString("matricule"));
                }
                return matricules;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Lecture des véhicules occupés impossible : " + e.getMessage(), e);
        }
    }

    /** Le curseur est fermé avant de rappeler les autres DAO : une seule requête ouverte à la fois. */
    private List<Ligne> lireLignes() {
        String sql = "SELECT id_mission, cin, matricule, date_time_mission FROM mission ORDER BY date_time_mission, id_mission";
        try (Connection cx = config.ouvrirConnexion();
             PreparedStatement ps = cx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Ligne> lignes = new ArrayList<>();
            while (rs.next()) {
                lignes.add(new Ligne(rs.getInt("id_mission"), rs.getString("cin"), rs.getString("matricule"),
                        rs.getTimestamp("date_time_mission").toLocalDateTime()));
            }
            return lignes;
        } catch (SQLException e) {
            throw new PersistenceException("Lecture des missions impossible : " + e.getMessage(), e);
        }
    }

    private Mission reconstruire(Ligne ligne) {
        Chauffeur chauffeur = chauffeurDao.findByCin(ligne.cin())
                .orElseThrow(() -> new PersistenceException("Chauffeur " + ligne.cin() + " introuvable.", null));
        Vehicule vehicule = vehiculeDao.findByMatricule(ligne.matricule())
                .orElseThrow(() -> new PersistenceException("Véhicule " + ligne.matricule() + " introuvable.", null));
        try {
            return new Mission(ligne.id(), chauffeur, vehicule, DateTime.de(ligne.quand()));
        } catch (PermisInsuffisantException e) {
            throw new PersistenceException("Mission #" + ligne.id() + " incohérente en base : " + e.getMessage(), e);
        }
    }
}
