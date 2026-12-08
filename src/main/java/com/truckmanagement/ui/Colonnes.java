package com.truckmanagement.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;

import java.util.function.Function;

/** Fabrique de colonnes de tableau à partir d'une simple fonction objet → texte. */
final class Colonnes {

    private Colonnes() {
    }

    static <T> TableColumn<T, String> texte(String titre, Function<T, String> extracteur) {
        TableColumn<T, String> colonne = new TableColumn<>(titre);
        colonne.setCellValueFactory(cellule -> new SimpleStringProperty(extracteur.apply(cellule.getValue())));
        return colonne;
    }
}
