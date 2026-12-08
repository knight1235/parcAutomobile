package com.truckmanagement.ui;

import com.truckmanagement.exception.DateTimeInvalideException;
import com.truckmanagement.exception.PermisInsuffisantException;
import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.exception.VehiculeIndisponibleException;
import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.DateTime;
import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;
import com.truckmanagement.service.FlotteService;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;

/**
 * Affectation d'une mission. Quand une règle métier refuse la demande, le message s'affiche
 * et les véhicules valides pour ce chauffeur ce jour-là sont proposés : un clic les affecte.
 */
public class MissionsPage extends Page {

    private record Demande(Chauffeur chauffeur, Vehicule vehicule, DateTime quand) {
    }

    private final FlotteService service;
    private final ComboBox<Chauffeur> chauffeurs = new ComboBox<>();
    private final ComboBox<Vehicule> vehicules = new ComboBox<>();
    private final DateTimeFields quand = new DateTimeFields();
    private final Banner banner = new Banner();
    private final ListView<Vehicule> alternatives = new ListView<>();
    private final VBox panneauAlternatives = new VBox(8);

    public MissionsPage(FlotteService service) {
        super("Nouvelle mission");
        this.service = service;
        chauffeurs.setConverter(Libelles.convertisseur(Libelles::chauffeur));
        vehicules.setConverter(Libelles.convertisseur(Libelles::vehicule));
        chauffeurs.setPrefWidth(340);
        vehicules.setPrefWidth(340);
        getChildren().addAll(banner, formulaire(), construirePanneauAlternatives());
        quand.remplir(LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0));
    }

    @Override
    public void refresh() {
        chauffeurs.setItems(FXCollections.observableArrayList(service.listerChauffeurs()));
        vehicules.setItems(FXCollections.observableArrayList(service.listerVehicules()));
        masquerAlternatives();
    }

    private VBox formulaire() {
        Button affecter = new Button("Affecter la mission");
        affecter.getStyleClass().add("primary");
        affecter.setOnAction(e -> affecter());
        chauffeurs.setPromptText("Chauffeur");
        vehicules.setPromptText("Véhicule");
        VBox formulaire = new VBox(8,
                new HBox(8, new Label("Chauffeur"), chauffeurs),
                new HBox(8, new Label("Véhicule"), vehicules),
                new HBox(8, new Label("Date et heure"), quand),
                affecter);
        formulaire.getStyleClass().add("form-card");
        return formulaire;
    }

    private VBox construirePanneauAlternatives() {
        alternatives.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(Vehicule v, boolean vide) {
                super.updateItem(v, vide);
                setText(vide || v == null ? null : Libelles.vehicule(v));
            }
        });
        alternatives.setPlaceholder(new Label("Aucun véhicule compatible et libre ce jour-là."));
        alternatives.setPrefHeight(150);
        Button utiliser = new Button("Affecter avec le véhicule choisi");
        utiliser.getStyleClass().add("primary");
        utiliser.setOnAction(e -> affecterAvecAlternative());
        Label consigne = new Label("Missions valides possibles avec ce chauffeur à cette date :");
        panneauAlternatives.getChildren().addAll(consigne, alternatives, utiliser);
        panneauAlternatives.getStyleClass().add("form-card");
        masquerAlternatives();
        return panneauAlternatives;
    }

    private void affecter() {
        banner.clear();
        masquerAlternatives();
        Demande demande;
        try {
            demande = lireDemande();
        } catch (DateTimeInvalideException | IllegalArgumentException e) {
            banner.error(e.getMessage());
            return;
        }
        enregistrer(demande);
    }

    /** Chaque règle refusée a son propre bloc catch : le message dit précisément pourquoi. */
    private void enregistrer(Demande d) {
        try {
            Mission m = service.affecterMission(d.chauffeur().getCin(), d.vehicule().getMatricule(), d.quand());
            banner.success("Mission #" + m.getId() + " enregistrée : " + d.chauffeur().getPrenom() + " conduit "
                    + d.vehicule().getMarque() + " le " + d.quand() + ".");
        } catch (PermisInsuffisantException e) {
            banner.error(e.getMessage());
            proposerAlternatives(d);
        } catch (VehiculeIndisponibleException e) {
            banner.error(e.getMessage());
            proposerAlternatives(d);
        } catch (PersistenceException e) {
            banner.error(e.getMessage());
        }
    }

    private void affecterAvecAlternative() {
        Vehicule choisi = alternatives.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            banner.error("Sélectionnez d'abord un véhicule dans la liste proposée.");
            return;
        }
        vehicules.setValue(choisi);
        affecter();
    }

    private Demande lireDemande() throws DateTimeInvalideException {
        if (chauffeurs.getValue() == null || vehicules.getValue() == null) {
            throw new IllegalArgumentException("Choisissez un chauffeur et un véhicule.");
        }
        return new Demande(chauffeurs.getValue(), vehicules.getValue(), quand.lire());
    }

    private void proposerAlternatives(Demande d) {
        alternatives.setItems(FXCollections.observableArrayList(service.vehiculesAlternatifs(d.chauffeur(), d.quand())));
        panneauAlternatives.setVisible(true);
        panneauAlternatives.setManaged(true);
    }

    private void masquerAlternatives() {
        alternatives.getItems().clear();
        panneauAlternatives.setVisible(false);
        panneauAlternatives.setManaged(false);
    }
}
