package com.truckmanagement.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Fabrique des cartes blanches du tableau de bord. */
final class Cartes {

    private Cartes() {
    }

    /** Carte avec un titre et un contenu qui prend toute la largeur disponible. */
    static VBox carte(String titre, Node contenu) {
        Label etiquette = new Label(titre);
        etiquette.getStyleClass().add("section-title");
        VBox carte = new VBox(10, etiquette, contenu);
        carte.getStyleClass().add("card");
        VBox.setVgrow(contenu, Priority.ALWAYS);
        return carte;
    }

    /** Indicateur : un grand chiffre, son libellé et une ligne de détail. */
    static VBox kpi(String valeur, String libelle, String detail) {
        Label chiffre = new Label(valeur);
        chiffre.getStyleClass().add("kpi-value");
        Label titre = new Label(libelle);
        titre.getStyleClass().add("kpi-label");
        Label sousTitre = new Label(detail);
        sousTitre.getStyleClass().add("kpi-detail");
        VBox carte = new VBox(2, titre, chiffre, sousTitre);
        carte.getStyleClass().addAll("card", "kpi");
        return carte;
    }
}
