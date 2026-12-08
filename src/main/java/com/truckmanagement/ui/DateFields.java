package com.truckmanagement.ui;

import com.truckmanagement.exception.DateInvalideException;
import com.truckmanagement.model.Date;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

/**
 * Trois champs jj / mm / aaaa. On saisit les nombres bruts (et non un DatePicker) pour que
 * la validation reste celle de la classe Date et de DateInvalideException.
 */
public class DateFields extends HBox {

    private final TextField jour = champ("jj", 46);
    private final TextField mois = champ("mm", 46);
    private final TextField annee = champ("aaaa", 64);

    public DateFields() {
        super(6);
        getChildren().addAll(jour, mois, annee);
    }

    /** @throws DateInvalideException si un champ n'est pas un nombre ou si la date n'existe pas */
    public Date lire() throws DateInvalideException {
        try {
            return new Date(Saisie.entier(jour, "Le jour"), Saisie.entier(mois, "Le mois"), Saisie.entier(annee, "L'année"));
        } catch (IllegalArgumentException e) {
            throw new DateInvalideException(e.getMessage(), e);
        }
    }

    public void remplir(Date date) {
        jour.setText(String.valueOf(date.getJour()));
        mois.setText(String.valueOf(date.getMois()));
        annee.setText(String.valueOf(date.getAnnee()));
    }

    public void vider() {
        jour.clear();
        mois.clear();
        annee.clear();
    }

    private static TextField champ(String indication, double largeur) {
        TextField champ = new TextField();
        champ.setPromptText(indication);
        champ.setPrefWidth(largeur);
        return champ;
    }
}
