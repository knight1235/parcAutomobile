package com.truckmanagement.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Écran affiché à droite de la barre latérale ; se recharge depuis la base à chaque affichage. */
public abstract class Page extends VBox {

    protected Page(String titre) {
        super(14);
        setPadding(new Insets(24));
        getStyleClass().add("page");
        Label etiquette = new Label(titre);
        etiquette.getStyleClass().add("page-title");
        getChildren().add(etiquette);
    }

    public abstract void refresh();
}
