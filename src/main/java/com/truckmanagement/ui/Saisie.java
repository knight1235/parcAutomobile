package com.truckmanagement.ui;

import javafx.scene.control.TextField;

/** Lecture des champs de saisie avec des messages d'erreur adaptés à l'utilisateur. */
final class Saisie {

    private Saisie() {
    }

    static String texte(TextField champ, String libelle) {
        String valeur = champ.getText().trim();
        if (valeur.isEmpty()) {
            throw new IllegalArgumentException(libelle + " est obligatoire.");
        }
        return valeur;
    }

    static int entier(TextField champ, String libelle) {
        try {
            return Integer.parseInt(champ.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(libelle + " doit être un nombre entier.");
        }
    }

    /** Accepte la virgule décimale, habituelle en français. */
    static double reel(TextField champ, String libelle) {
        try {
            return Double.parseDouble(champ.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(libelle + " doit être un nombre (ex. 3,5).");
        }
    }
}
