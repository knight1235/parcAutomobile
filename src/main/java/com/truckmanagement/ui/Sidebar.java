package com.truckmanagement.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Barre de navigation sombre à gauche ; le bouton de la page affichée est mis en bleu. */
public class Sidebar extends VBox {

    private final Map<String, Button> boutons = new LinkedHashMap<>();

    public Sidebar(Collection<String> pages, Consumer<String> aller) {
        super(6);
        getStyleClass().add("sidebar");
        setPadding(new Insets(20, 12, 20, 12));
        setPrefWidth(220);
        Label marque = new Label("ParcAuto");
        marque.getStyleClass().add("brand");
        getChildren().add(marque);
        for (String page : pages) {
            Button bouton = new Button(page);
            bouton.getStyleClass().add("nav-button");
            bouton.setMaxWidth(Double.MAX_VALUE);
            bouton.setOnAction(e -> aller.accept(page));
            boutons.put(page, bouton);
            getChildren().add(bouton);
        }
    }

    public void activer(String page) {
        boutons.forEach((nom, bouton) -> {
            bouton.getStyleClass().remove("nav-active");
            if (nom.equals(page)) {
                bouton.getStyleClass().add("nav-active");
            }
        });
    }
}
