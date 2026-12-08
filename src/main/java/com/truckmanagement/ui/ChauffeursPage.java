package com.truckmanagement.ui;

import com.truckmanagement.exception.DateInvalideException;
import com.truckmanagement.exception.PersistenceException;
import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.Date;
import com.truckmanagement.service.FlotteService;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/**
 * Liste des chauffeurs. Un clic sur une ligne remplit le formulaire : « Modifier » enregistre
 * les changements (le CIN est la clé), « Ajouter » crée un nouveau chauffeur.
 */
public class ChauffeursPage extends Page {

    private final FlotteService service;
    private final TableView<Chauffeur> table = new TableView<>();
    private final TextField cin = new TextField();
    private final TextField nom = new TextField();
    private final TextField prenom = new TextField();
    private final DateFields naissance = new DateFields();
    private final ComboBox<String> permis = new ComboBox<>(FXCollections.observableArrayList("Tourisme", "Poids lourds"));
    private final Banner banner = new Banner();

    public ChauffeursPage(FlotteService service) {
        super("Chauffeurs");
        this.service = service;
        configurerTable();
        getChildren().addAll(banner, formulaire(), table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(service.listerChauffeurs()));
    }

    private void configurerTable() {
        table.getColumns().add(Colonnes.<Chauffeur>texte("CIN", Chauffeur::getCin));
        table.getColumns().add(Colonnes.<Chauffeur>texte("Nom", Chauffeur::getNom));
        table.getColumns().add(Colonnes.<Chauffeur>texte("Prénom", Chauffeur::getPrenom));
        table.getColumns().add(Colonnes.<Chauffeur>texte("Naissance", c -> c.getDateNaissance().toString()));
        table.getColumns().add(Colonnes.<Chauffeur>texte("Âge", c -> c.age() + " ans"));
        table.getColumns().add(Colonnes.<Chauffeur>texte("Permis", c -> Libelles.premiereMajuscule(c.getPermis())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, choisi) -> {
            if (choisi != null) {
                remplirFormulaire(choisi);
            }
        });
    }

    private HBox formulaire() {
        cin.setPromptText("CIN (8 caractères)");
        nom.setPromptText("Nom");
        prenom.setPromptText("Prénom");
        permis.setPromptText("Permis");
        HBox ligne = new HBox(8, cin, nom, prenom, naissance, permis,
                bouton("Ajouter", true, () -> service.ajouterChauffeur(texteCin(), texteNom(), textePrenom(), lireNaissance(), lirePermis()), "ajouté"),
                bouton("Modifier", false, () -> service.modifierChauffeur(texteCin(), texteNom(), textePrenom(), lireNaissance(), lirePermis()), "modifié"));
        ligne.getStyleClass().add("form-row");
        return ligne;
    }

    private Button bouton(String texte, boolean principal, Supplier<Chauffeur> action, String verbe) {
        Button bouton = new Button(texte);
        bouton.getStyleClass().add(principal ? "primary" : "secondary");
        bouton.setOnAction(e -> executer(action, verbe));
        return bouton;
    }

    /** Un seul bloc catch pour les deux actions : même validation, même affichage d'erreur. */
    private void executer(Supplier<Chauffeur> action, String verbe) {
        banner.clear();
        try {
            Chauffeur c = action.get();
            banner.success("Chauffeur " + verbe + " : " + c.getPrenom() + " " + c.getNom() + " (" + c.age() + " ans).");
            viderFormulaire();
            refresh();
        } catch (IllegalArgumentException | PersistenceException e) {
            banner.error(e.getMessage());
        }
    }

    private String texteCin() { return Saisie.texte(cin, "Le CIN"); }
    private String texteNom() { return Saisie.texte(nom, "Le nom"); }
    private String textePrenom() { return Saisie.texte(prenom, "Le prénom"); }

    /** DateInvalideException est contrôlée : on la convertit pour passer dans un Supplier. */
    private Date lireNaissance() {
        try {
            return naissance.lire();
        } catch (DateInvalideException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private String lirePermis() {
        if (permis.getValue() == null) {
            throw new IllegalArgumentException("Le permis est obligatoire.");
        }
        return permis.getValue();
    }

    private void remplirFormulaire(Chauffeur c) {
        cin.setText(c.getCin());
        nom.setText(c.getNom());
        prenom.setText(c.getPrenom());
        naissance.remplir(c.getDateNaissance());
        permis.setValue(Libelles.premiereMajuscule(c.getPermis()));
    }

    private void viderFormulaire() {
        cin.clear();
        nom.clear();
        prenom.clear();
        naissance.vider();
        permis.setValue(null);
    }
}
