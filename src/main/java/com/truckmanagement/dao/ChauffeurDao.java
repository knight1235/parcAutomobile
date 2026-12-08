package com.truckmanagement.dao;

import com.truckmanagement.database.DatabaseConfig;
import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.Date;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Accès SQL à la table chauffeur. */
public class ChauffeurDao {

    private final DatabaseConfig config;

    public ChauffeurDao(DatabaseConfig config) {
        this.config = config;
    }

    public List<Chauffeur> findAll() {
        String sql = "SELECT cin, nom, prenom, date_naissance, permis FROM chauffeur ORDER BY nom, prenom";
        try (Connection cx = config.ouvrirConnexion();
             PreparedStatement ps = cx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Chauffeur> chauffeurs = new ArrayList<>();
            while (rs.next()) {
                chauffeurs.add(mapper(rs));
            }
            return chauffeurs;
        } catch (SQLException e) {
            throw new PersistenceException("Lecture des chauffeurs impossible : " + e.getMessage(), e);
        }
    }

    public Optional<Chauffeur> findByCin(String cin) {
        String sql = "SELECT cin, nom, prenom, date_naissance, permis FROM chauffeur WHERE cin = ?";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, cin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenceException("Lecture du chauffeur " + cin + " impossible : " + e.getMessage(), e);
        }
    }

    public void insert(Chauffeur c) {
        String sql = "INSERT INTO chauffeur (cin, nom, prenom, date_naissance, permis) VALUES (?, ?, ?, ?, ?)";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, c.getCin());
            ps.setString(2, c.getNom());
            ps.setString(3, c.getPrenom());
            ps.setObject(4, c.getDateNaissance().toLocalDate());
            ps.setString(5, c.getPermis());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Ajout du chauffeur impossible : " + e.getMessage(), e);
        }
    }

    public void update(Chauffeur c) {
        String sql = "UPDATE chauffeur SET nom = ?, prenom = ?, date_naissance = ?, permis = ? WHERE cin = ?";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setObject(3, c.getDateNaissance().toLocalDate());
            ps.setString(4, c.getPermis());
            ps.setString(5, c.getCin());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Modification du chauffeur impossible : " + e.getMessage(), e);
        }
    }

    private static Chauffeur mapper(ResultSet rs) throws SQLException {
        return new Chauffeur(
                rs.getString("cin"),
                rs.getString("nom"),
                rs.getString("prenom"),
                Date.de(rs.getObject("date_naissance", LocalDate.class)),
                rs.getString("permis"));
    }
}
