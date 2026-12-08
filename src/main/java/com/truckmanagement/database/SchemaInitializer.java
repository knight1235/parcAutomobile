package com.truckmanagement.database;

import com.truckmanagement.exception.PersistenceException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/** Crée les tables au besoin et charge les données de départ dans une base vide. */
public final class SchemaInitializer {

    private SchemaInitializer() {
    }

    public static void initialiser(DatabaseConfig config) {
        try (Connection cx = config.ouvrirConnexion(); Statement st = cx.createStatement()) {
            executerScript(st, "/schema.sql");
            if (tableChauffeurVide(st)) {
                executerScript(st, "/data.sql");
            }
        } catch (SQLException e) {
            throw new PersistenceException("Initialisation de la base impossible : " + e.getMessage(), e);
        }
    }

    private static boolean tableChauffeurVide(Statement st) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM chauffeur")) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    private static void executerScript(Statement st, String ressource) throws SQLException {
        for (String requete : decouper(lire(ressource))) {
            st.execute(requete);
        }
    }

    /** Les scripts ne contiennent pas de « ; » dans leurs textes : un découpage simple suffit. */
    private static String[] decouper(String script) {
        String sansCommentaires = Arrays.stream(script.split("\\R"))
                .filter(ligne -> !ligne.trim().startsWith("--"))
                .reduce("", (a, b) -> a + b + "\n");
        return Arrays.stream(sansCommentaires.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    private static String lire(String ressource) {
        try (InputStream in = SchemaInitializer.class.getResourceAsStream(ressource)) {
            if (in == null) {
                throw new PersistenceException("Script introuvable : " + ressource, null);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenceException("Lecture impossible : " + ressource, e);
        }
    }
}
