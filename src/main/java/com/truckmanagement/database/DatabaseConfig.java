package com.truckmanagement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Seul endroit où la base est choisie. Pour changer de SGBD : changer l'URL, l'utilisateur
 * et la dépendance Maven du pilote, rien d'autre.
 * <ul>
 *   <li>MySQL : {@code jdbc:mysql://localhost:3306/parc} + mysql-connector-j</li>
 *   <li>MS Access : {@code jdbc:ucanaccess://C:/chemin/parc.accdb} + UCanAccess</li>
 * </ul>
 */
public record DatabaseConfig(String url, String utilisateur, String motDePasse) {

    /** Base persistante dans ./data, créée au premier lancement. */
    public static DatabaseConfig fichierLocal() {
        return new DatabaseConfig("jdbc:h2:./data/parc_v2", "sa", "");
    }

    /** Base jetable pour le mode console : chaque exécution repart de zéro. */
    public static DatabaseConfig enMemoire() {
        return new DatabaseConfig("jdbc:h2:mem:parc;DB_CLOSE_DELAY=-1", "sa", "");
    }

    public Connection ouvrirConnexion() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}
