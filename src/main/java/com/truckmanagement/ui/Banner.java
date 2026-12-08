package com.truckmanagement.ui;

import javafx.scene.control.Label;

/** Bandeau de message : rouge pour une erreur, vert pour un succès, caché quand il n'y a rien à dire. */
public class Banner extends Label {

    public Banner() {
        setWrapText(true);
        setMaxWidth(Double.MAX_VALUE);
        clear();
    }

    public void error(String message) {
        afficher(message, "banner-error");
    }

    public void success(String message) {
        afficher(message, "banner-success");
    }

    public void clear() {
        setText("");
        setVisible(false);
        setManaged(false);
    }

    private void afficher(String message, String styleClass) {
        getStyleClass().removeAll("banner-error", "banner-success");
        getStyleClass().add(styleClass);
        setText(message);
        setVisible(true);
        setManaged(true);
    }
}
