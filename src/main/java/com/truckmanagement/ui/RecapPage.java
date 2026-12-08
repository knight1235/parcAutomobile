package com.truckmanagement.ui;

import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;
import com.truckmanagement.service.FlotteService;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Restitution : missions validées et état du parc aujourd'hui, relus depuis la base. */
public class RecapPage extends Page {

    private final FlotteService service;
    private final TableView<Mission> missions = new TableView<>();
    private final TableView<Vehicule> parc = new TableView<>();
    private final Label compteurs = new Label();
    private Set<String> occupesAujourdhui = Set.of();

    public RecapPage(FlotteService service) {
        super("Récapitulatif");
        this.service = service;
        configurerTables();
        Button recharger = new Button("Recharger depuis la base");
        recharger.getStyleClass().add("primary");
        recharger.setOnAction(e -> refresh());
        getChildren().addAll(recharger, compteurs,
                sousTitre("Missions validées"), missions, sousTitre("État du parc aujourd'hui"), parc);
        VBox.setVgrow(missions, Priority.ALWAYS);
        VBox.setVgrow(parc, Priority.ALWAYS);
    }

    @Override
    public void refresh() {
        List<Mission> lesMissions = service.listerMissions();
        List<Vehicule> lesVehicules = service.listerVehicules();
        occupesAujourdhui = service.matriculesOccupesLe(LocalDate.now());
        missions.setItems(FXCollections.observableArrayList(lesMissions));
        parc.setItems(FXCollections.observableArrayList(lesVehicules));
        compteurs.setText(String.format("%d chauffeurs · %d véhicules · %d missions · %d véhicule(s) occupé(s) aujourd'hui",
                service.listerChauffeurs().size(), lesVehicules.size(), lesMissions.size(), occupesAujourdhui.size()));
    }

    private void configurerTables() {
        missions.getColumns().add(Colonnes.<Mission>texte("N°", m -> String.valueOf(m.getId())));
        missions.getColumns().add(Colonnes.<Mission>texte("Date et heure", m -> m.getDateTimeMission().toString()));
        missions.getColumns().add(Colonnes.<Mission>texte("Chauffeur", m -> Libelles.chauffeur(m.getChauffeur())));
        missions.getColumns().add(Colonnes.<Mission>texte("Véhicule", m -> Libelles.vehicule(m.getVehicule())));
        missions.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        parc.getColumns().add(Colonnes.<Vehicule>texte("Matricule", Vehicule::getMatricule));
        parc.getColumns().add(Colonnes.<Vehicule>texte("Marque", Vehicule::getMarque));
        parc.getColumns().add(Colonnes.<Vehicule>texte("Catégorie", v -> Libelles.premiereMajuscule(v.getCategorie())));
        parc.getColumns().add(Colonnes.<Vehicule>texte("Statut",
                v -> occupesAujourdhui.contains(v.getMatricule()) ? "Occupé" : "Libre"));
        parc.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private Label sousTitre(String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("section-title");
        return label;
    }
}
