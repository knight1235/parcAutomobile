package com.truckmanagement.ui;

import com.truckmanagement.exception.DateTimeInvalideException;
import com.truckmanagement.model.DateTime;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.time.LocalDateTime;

/** Six champs jj / mm / aaaa  hh : mm : ss, validés par DateTime. */
public class DateTimeFields extends HBox {

    private final TextField jour = champ("jj", 46);
    private final TextField mois = champ("mm", 46);
    private final TextField annee = champ("aaaa", 64);
    private final TextField heure = champ("hh", 46);
    private final TextField minute = champ("mm", 46);
    private final TextField seconde = champ("ss", 46);

    public DateTimeFields() {
        super(6);
        getChildren().addAll(jour, mois, annee, new Label("à"), heure, new Label(":"), minute, new Label(":"), seconde);
    }

    /** @throws DateTimeInvalideException si un champ n'est pas un nombre ou si la date/heure est invalide */
    public DateTime lire() throws DateTimeInvalideException {
        try {
            return new DateTime(
                    Saisie.entier(jour, "Le jour"), Saisie.entier(mois, "Le mois"), Saisie.entier(annee, "L'année"),
                    Saisie.entier(heure, "L'heure"), Saisie.entier(minute, "Les minutes"), Saisie.entier(seconde, "Les secondes"));
        } catch (IllegalArgumentException e) {
            throw new DateTimeInvalideException(e.getMessage(), e);
        }
    }

    public void remplir(LocalDateTime t) {
        jour.setText(String.valueOf(t.getDayOfMonth()));
        mois.setText(String.valueOf(t.getMonthValue()));
        annee.setText(String.valueOf(t.getYear()));
        heure.setText(String.valueOf(t.getHour()));
        minute.setText(String.valueOf(t.getMinute()));
        seconde.setText(String.valueOf(t.getSecond()));
    }

    private static TextField champ(String indication, double largeur) {
        TextField champ = new TextField();
        champ.setPromptText(indication);
        champ.setPrefWidth(largeur);
        return champ;
    }
}
