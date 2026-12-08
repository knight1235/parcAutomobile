package com.truckmanagement.app;

import com.truckmanagement.database.DatabaseConfig;
import com.truckmanagement.database.SchemaInitializer;
import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.service.FlotteService;
import com.truckmanagement.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/** Application JavaFX : prépare la base, construit le service, affiche la fenêtre. */
public class FleetApp extends Application {

    @Override
    public void start(Stage stage) {
        DatabaseConfig config = DatabaseConfig.fichierLocal();
        try {
            SchemaInitializer.initialiser(config);
        } catch (PersistenceException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            return;
        }
        Scene scene = new Scene(new MainView(new FlotteService(config)), 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Gestion d'un Parc Automobile et des Missions");
        stage.setScene(scene);
        stage.show();
    }
}
