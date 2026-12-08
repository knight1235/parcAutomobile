package com.truckmanagement.dao;

import com.truckmanagement.database.DatabaseConfig;
import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.model.Vehicule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Accès SQL à la table vehicule. */
public class VehiculeDao {

    private final DatabaseConfig config;

    public VehiculeDao(DatabaseConfig config) {
        this.config = config;
    }

    public List<Vehicule> findAll() {
        String sql = "SELECT matricule, marque, puissance, couleur, tonnage FROM vehicule ORDER BY matricule";
        try (Connection cx = config.ouvrirConnexion();
             PreparedStatement ps = cx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Vehicule> vehicules = new ArrayList<>();
            while (rs.next()) {
                vehicules.add(mapper(rs));
            }
            return vehicules;
        } catch (SQLException e) {
            throw new PersistenceException("Lecture des véhicules impossible : " + e.getMessage(), e);
        }
    }

    public Optional<Vehicule> findByMatricule(String matricule) {
        String sql = "SELECT matricule, marque, puissance, couleur, tonnage FROM vehicule WHERE matricule = ?";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenceException("Lecture du véhicule " + matricule + " impossible : " + e.getMessage(), e);
        }
    }

    public void insert(Vehicule v) {
        String sql = "INSERT INTO vehicule (matricule, marque, puissance, couleur, tonnage) VALUES (?, ?, ?, ?, ?)";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, v.getMatricule());
            ps.setString(2, v.getMarque());
            ps.setInt(3, v.getPuissance());
            ps.setString(4, v.getCouleur());
            ps.setDouble(5, v.getTonnage());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Ajout du véhicule impossible : " + e.getMessage(), e);
        }
    }

    public void update(Vehicule v) {
        String sql = "UPDATE vehicule SET marque = ?, puissance = ?, couleur = ?, tonnage = ? WHERE matricule = ?";
        try (Connection cx = config.ouvrirConnexion(); PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, v.getMarque());
            ps.setInt(2, v.getPuissance());
            ps.setString(3, v.getCouleur());
            ps.setDouble(4, v.getTonnage());
            ps.setString(5, v.getMatricule());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Modification du véhicule impossible : " + e.getMessage(), e);
        }
    }

    private static Vehicule mapper(ResultSet rs) throws SQLException {
        return new Vehicule(
                rs.getString("matricule"),
                rs.getString("marque"),
                rs.getInt("puissance"),
                rs.getString("couleur"),
                rs.getBigDecimal("tonnage").doubleValue());
    }
}
