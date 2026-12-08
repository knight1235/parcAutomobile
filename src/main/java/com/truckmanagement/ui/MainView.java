package com.truckmanagement.ui;

import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.service.FlotteService;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;

import java.util.LinkedHashMap;
import java.util.Map;

/** Fenêtre principale : barre latérale à gauche, page courante à droite, ouverte sur le tableau de bord. */
public class MainView extends BorderPane {

    private static final String ACCUEIL = "Tableau de bord";

    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Sidebar sidebar;

    public MainView(FlotteService service) {
        pages.put(ACCUEIL, new DashboardPage(service, this::afficher));
        pages.put("Chauffeurs", new ChauffeursPage(service));
        pages.put("Véhicules", new VehiculesPage(service));
        pages.put("Missions", new MissionsPage(service));
        pages.put("Récapitulatif", new RecapPage(service));
        sidebar = new Sidebar(pages.keySet(), this::afficher);
        setLeft(sidebar);
        afficher(ACCUEIL);
    }

    /** Recharge la page à chaque affichage : l'écran reflète toujours la base. */
    private void afficher(String nom) {
        Page page = pages.get(nom);
        try {
            page.refresh();
        } catch (PersistenceException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
        sidebar.activer(nom);
        setCenter(defilable(page));
    }

    private static ScrollPane defilable(Page page) {
        ScrollPane defilement = new ScrollPane(page);
        defilement.setFitToWidth(true);
        defilement.setFitToHeight(true);
        defilement.getStyleClass().add("transparent-scroll");
        return defilement;
    }
}
