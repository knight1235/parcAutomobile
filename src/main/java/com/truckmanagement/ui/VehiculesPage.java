package com.truckmanagement.ui;

import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.model.Vehicule;
import com.truckmanagement.service.FlotteService;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/** Liste des véhicules avec badge de catégorie ; ajout, modification et classement en direct. */
public class VehiculesPage extends Page {

    private final FlotteService service;
    private final TableView<Vehicule> table = new TableView<>();
    private final TextField matricule = new TextField();
    private final TextField marque = new TextField();
    private final TextField puissance = new TextField();
    private final TextField couleur = new TextField();
    private final TextField tonnage = new TextField();
    private final Label apercu = new Label();
    private final Banner banner = new Banner();

    public VehiculesPage(FlotteService service) {
        super("Véhicules");
        this.service = service;
        configurerTable();
        suivreTonnage();
        getChildren().addAll(banner, formulaire(), table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(service.listerVehicules()));
    }

    private void configurerTable() {
        table.getColumns().add(Colonnes.<Vehicule>texte("Matricule", Vehicule::getMatricule));
        table.getColumns().add(Colonnes.<Vehicule>texte("Marque", Vehicule::getMarque));
        table.getColumns().add(Colonnes.<Vehicule>texte("Puissance", v -> v.getPuissance() + " CV"));
        table.getColumns().add(Colonnes.<Vehicule>texte("Couleur", Vehicule::getCouleur));
        table.getColumns().add(Colonnes.<Vehicule>texte("Tonnage", v -> String.format("%.1f t", v.getTonnage())));
        table.getColumns().add(colonneCategorie());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, choisi) -> {
            if (choisi != null) {
                remplirFormulaire(choisi);
            }
        });
    }

    /** Badge coloré : la catégorie se lit d'un coup d'œil, sans comparer les tonnages. */
    private TableColumn<Vehicule, String> colonneCategorie() {
        TableColumn<Vehicule, String> colonne = Colonnes.texte("Catégorie", v -> Libelles.premiereMajuscule(v.getCategorie()));
        colonne.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String texte, boolean vide) {
                super.updateItem(texte, vide);
                setGraphic(vide ? null : badge(texte));
            }
        });
        return colonne;
    }

    private static Label badge(String categorie) {
        Label badge = new Label(categorie);
        badge.getStyleClass().addAll("badge", categorie.equalsIgnoreCase("Poids lourds") ? "badge-lourd" : "badge-tourisme");
        return badge;
    }

    private HBox formulaire() {
        matricule.setPromptText("Matricule");
        marque.setPromptText("Marque");
        puissance.setPromptText("Puissance (CV)");
        couleur.setPromptText("Couleur");
        tonnage.setPromptText("Tonnage (t)");
        HBox ligne = new HBox(8, matricule, marque, puissance, couleur, tonnage, apercu,
                bouton("Ajouter", true, () -> service.ajouterVehicule(texteMatricule(), texteMarque(), lirePuissance(), texteCouleur(), lireTonnage()), "ajouté"),
                bouton("Modifier", false, () -> service.modifierVehicule(texteMatricule(), texteMarque(), lirePuissance(), texteCouleur(), lireTonnage()), "modifié"));
        ligne.getStyleClass().add("form-row");
        return ligne;
    }

    private Button bouton(String texte, boolean principal, Supplier<Vehicule> action, String verbe) {
        Button bouton = new Button(texte);
        bouton.getStyleClass().add(principal ? "primary" : "secondary");
        bouton.setOnAction(e -> executer(action, verbe));
        return bouton;
    }

    private void executer(Supplier<Vehicule> action, String verbe) {
        banner.clear();
        try {
            Vehicule v = action.get();
            banner.success("Véhicule " + verbe + " : " + v.getMarque() + " classé « " + v.getCategorie() + " ».");
            viderFormulaire();
            refresh();
        } catch (IllegalArgumentException | PersistenceException e) {
            banner.error(e.getMessage());
        }
    }

    private String texteMatricule() { return Saisie.texte(matricule, "Le matricule"); }
    private String texteMarque() { return Saisie.texte(marque, "La marque"); }
    private String texteCouleur() { return Saisie.texte(couleur, "La couleur"); }
    private int lirePuissance() { return Saisie.entier(puissance, "La puissance"); }
    private double lireTonnage() { return Saisie.reel(tonnage, "Le tonnage"); }

    /** Affiche la catégorie dès que le tonnage saisi est lisible. */
    private void suivreTonnage() {
        tonnage.textProperty().addListener((obs, ancien, nouveau) -> {
            apercu.getStyleClass().removeAll("badge", "badge-lourd", "badge-tourisme");
            try {
                Vehicule essai = new Vehicule("", "", 0, "", lireTonnage());
                apercu.setText(Libelles.premiereMajuscule(essai.getCategorie()));
                apercu.getStyleClass().addAll("badge", essai.isPoidsLourd() ? "badge-lourd" : "badge-tourisme");
            } catch (IllegalArgumentException e) {
                apercu.setText("");
            }
        });
    }

    private void remplirFormulaire(Vehicule v) {
        matricule.setText(v.getMatricule());
        marque.setText(v.getMarque());
        puissance.setText(String.valueOf(v.getPuissance()));
        couleur.setText(v.getCouleur());
        tonnage.setText(String.valueOf(v.getTonnage()));
    }

    private void viderFormulaire() {
        matricule.clear();
        marque.clear();
        puissance.clear();
        couleur.clear();
        tonnage.clear();
    }
}
