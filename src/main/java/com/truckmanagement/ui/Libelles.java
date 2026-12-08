package com.truckmanagement.ui;

import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.Vehicule;
import javafx.util.StringConverter;

import java.util.function.Function;

/** Textes affichés à l'écran pour les objets du domaine. */
final class Libelles {

    private Libelles() {
    }

    static String premiereMajuscule(String texte) {
        return texte.isEmpty() ? texte : Character.toUpperCase(texte.charAt(0)) + texte.substring(1);
    }

    static String chauffeur(Chauffeur c) {
        return c.getPrenom() + " " + c.getNom() + " — CIN " + c.getCin() + " (" + premiereMajuscule(c.getPermis()) + ")";
    }

    static String vehicule(Vehicule v) {
        return v.getMarque() + " " + v.getMatricule() + " — " + String.format("%.1f t", v.getTonnage())
                + " (" + premiereMajuscule(v.getCategorie()) + ")";
    }

    /** Permet d'utiliser un objet du domaine dans une ComboBox sans changer son toString(). */
    static <T> StringConverter<T> convertisseur(Function<T, String> libelle) {
        return new StringConverter<>() {
            @Override
            public String toString(T objet) {
                return objet == null ? "" : libelle.apply(objet);
            }

            @Override
            public T fromString(String texte) {
                return null;
            }
        };
    }
}
