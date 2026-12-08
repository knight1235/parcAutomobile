package com.truckmanagement.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

/** Calendrier d'un mois : les jours avec missions sont colorés, le jour courant est cerclé. */
public class CalendrierMois extends VBox {

    private static final String[] JOURS = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

    private final Label titreMois = new Label();
    private final GridPane grille = new GridPane();
    private YearMonth mois = YearMonth.now();
    private Map<LocalDate, Long> missionsParJour = Map.of();

    public CalendrierMois() {
        super(8);
        grille.setHgap(4);
        grille.setVgap(4);
        getChildren().addAll(entete(), grille);
        dessiner();
    }

    public void afficher(Map<LocalDate, Long> parJour) {
        this.missionsParJour = parJour;
        dessiner();
    }

    private HBox entete() {
        Button precedent = boutonMois("‹", -1);
        Button suivant = boutonMois("›", 1);
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        titreMois.getStyleClass().add("calendar-month");
        HBox entete = new HBox(8, precedent, titreMois, espace, suivant);
        entete.setAlignment(Pos.CENTER_LEFT);
        return entete;
    }

    private Button boutonMois(String symbole, int decalage) {
        Button bouton = new Button(symbole);
        bouton.getStyleClass().add("flat");
        bouton.setOnAction(e -> {
            mois = mois.plusMonths(decalage);
            dessiner();
        });
        return bouton;
    }

    private void dessiner() {
        titreMois.setText(Libelles.premiereMajuscule(mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH)) + " " + mois.getYear());
        grille.getChildren().clear();
        for (int i = 0; i < JOURS.length; i++) {
            grille.add(cellule(JOURS[i], "calendar-head"), i, 0);
        }
        int decalage = mois.atDay(1).getDayOfWeek().getValue() - 1; // lundi = colonne 0
        for (int jour = 1; jour <= mois.lengthOfMonth(); jour++) {
            int position = decalage + jour - 1;
            grille.add(celluleJour(mois.atDay(jour)), position % 7, 1 + position / 7);
        }
    }

    private Label celluleJour(LocalDate date) {
        Label cellule = cellule(String.valueOf(date.getDayOfMonth()), "calendar-day");
        long missions = missionsParJour.getOrDefault(date, 0L);
        if (missions > 0) {
            cellule.getStyleClass().add("calendar-busy");
            cellule.setTooltip(new Tooltip(missions + (missions > 1 ? " missions" : " mission")));
        }
        if (date.equals(LocalDate.now())) {
            cellule.getStyleClass().add("calendar-today");
        }
        return cellule;
    }

    private static Label cellule(String texte, String style) {
        Label cellule = new Label(texte);
        cellule.getStyleClass().add(style);
        cellule.setMinSize(36, 28);
        cellule.setAlignment(Pos.CENTER);
        return cellule;
    }
}
