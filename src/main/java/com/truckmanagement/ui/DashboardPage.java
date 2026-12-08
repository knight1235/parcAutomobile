package com.truckmanagement.ui;

import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;
import com.truckmanagement.service.FlotteService;
import com.truckmanagement.service.Statistiques;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Page d'accueil : indicateurs, graphiques, calendrier et état du parc, tous relus depuis la base. */
public class DashboardPage extends Page {

    private static final int JOURS_AUTOUR = 3;

    private final FlotteService service;
    private final HBox kpis = new HBox(14);
    private final XYChart.Series<String, Number> serieMissions = new XYChart.Series<>();
    private final NumberAxis axeMissions = new NumberAxis();
    private final PieChart donut = new PieChart();
    private final Label totalDonut = new Label();
    private final HBox legendeDonut = new HBox(14);
    private final CalendrierMois calendrier = new CalendrierMois();
    private final VBox statutParc = new VBox(6);

    public DashboardPage(FlotteService service, Consumer<String> aller) {
        super("Tableau de bord");
        this.service = service;
        getChildren().addAll(navigationRapide(aller), kpis,
                ligne(carteMissions(), carteDonut()), ligne(Cartes.carte("Calendrier", calendrier), carteParc()));
    }

    @Override
    public void refresh() {
        LocalDate aujourdhui = LocalDate.now();
        List<Mission> missions = service.listerMissions();
        List<Vehicule> vehicules = service.listerVehicules();
        Statistiques stats = Statistiques.calculer(service.listerChauffeurs(), vehicules, missions, aujourdhui);
        afficherKpis(stats);
        afficherMissions(Statistiques.missionsParJour(missions), aujourdhui);
        afficherDonut(stats);
        calendrier.afficher(Statistiques.missionsParJour(missions));
        afficherParc(vehicules, Statistiques.matriculesOccupes(missions, aujourdhui));
    }

    private HBox navigationRapide(Consumer<String> aller) {
        HBox barre = new HBox(8, lien("+ Nouvelle mission", "Missions", aller, true),
                lien("Chauffeurs", "Chauffeurs", aller, false),
                lien("Véhicules", "Véhicules", aller, false),
                lien("Récapitulatif", "Récapitulatif", aller, false));
        barre.setAlignment(Pos.CENTER_LEFT);
        return barre;
    }

    private static Button lien(String texte, String page, Consumer<String> aller, boolean principal) {
        Button bouton = new Button(texte);
        bouton.getStyleClass().add(principal ? "primary" : "secondary");
        bouton.setOnAction(e -> aller.accept(page));
        return bouton;
    }

    private void afficherKpis(Statistiques s) {
        kpis.getChildren().setAll(
                Cartes.kpi(String.valueOf(s.chauffeurs()), "Chauffeurs", s.chauffeursTourisme() + " tourisme · " + s.chauffeursPoidsLourds() + " poids lourds"),
                Cartes.kpi(String.valueOf(s.vehicules()), "Véhicules", s.vehiculesTourisme() + " tourisme · " + s.vehiculesPoidsLourds() + " poids lourds"),
                Cartes.kpi(String.valueOf(s.missions()), "Missions", s.missionsAujourdhui() + " aujourd'hui"),
                Cartes.kpi(s.vehiculesLibres() + " / " + s.vehicules(), "Véhicules libres", s.vehiculesOccupes() + " occupé(s) aujourd'hui"));
        kpis.getChildren().forEach(k -> HBox.setHgrow(k, Priority.ALWAYS));
    }

    private VBox carteMissions() {
        BarChart<String, Number> barres = new BarChart<>(new CategoryAxis(), axeMissions);
        axeMissions.setAutoRanging(false);
        axeMissions.setTickUnit(1);
        axeMissions.setMinorTickVisible(false);
        barres.setLegendVisible(false);
        barres.setAnimated(false);
        barres.setPrefHeight(240);
        barres.getData().add(serieMissions);
        return Cartes.carte("Missions autour d'aujourd'hui (±" + JOURS_AUTOUR + " jours)", barres);
    }

    private void afficherMissions(Map<LocalDate, Long> parJour, LocalDate aujourdhui) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM");
        serieMissions.getData().clear();
        long maximum = 1;
        for (int i = -JOURS_AUTOUR; i <= JOURS_AUTOUR; i++) {
            LocalDate jour = aujourdhui.plusDays(i);
            long nombre = parJour.getOrDefault(jour, 0L);
            maximum = Math.max(maximum, nombre);
            serieMissions.getData().add(new XYChart.Data<>(jour.format(format), nombre));
        }
        axeMissions.setUpperBound(maximum + 1); // axe en entiers : on ne compte pas des demi-missions
    }

    /** Donut : un camembert dont un disque blanc au centre cache le milieu et porte le total. */
    private VBox carteDonut() {
        donut.setLegendVisible(false);
        donut.setLabelsVisible(false);
        donut.setAnimated(false);
        donut.setPrefSize(220, 220);
        Circle trou = new Circle(52);
        trou.getStyleClass().add("donut-hole");
        totalDonut.getStyleClass().add("kpi-value");
        legendeDonut.setAlignment(Pos.CENTER);
        VBox contenu = new VBox(8, new StackPane(donut, trou, totalDonut), legendeDonut);
        contenu.setAlignment(Pos.CENTER);
        return Cartes.carte("Parc : tourisme / poids lourds", contenu);
    }

    private void afficherDonut(Statistiques s) {
        donut.setData(FXCollections.observableArrayList(
                new PieChart.Data("Tourisme", s.vehiculesTourisme()),
                new PieChart.Data("Poids lourds", s.vehiculesPoidsLourds())));
        totalDonut.setText(String.valueOf(s.vehicules()));
        legendeDonut.getChildren().setAll(
                badge("Tourisme " + s.vehiculesTourisme(), "badge-tourisme"),
                badge("Poids lourds " + s.vehiculesPoidsLourds(), "badge-lourd"));
    }

    private VBox carteParc() {
        ScrollPane defilement = new ScrollPane(statutParc);
        defilement.setFitToWidth(true);
        defilement.setPrefHeight(240);
        defilement.getStyleClass().add("transparent-scroll");
        VBox carte = Cartes.carte("État du parc aujourd'hui", defilement);
        carte.setMinWidth(420); // assez large pour « marque · matricule » et le badge sans troncature
        return carte;
    }

    private void afficherParc(List<Vehicule> vehicules, Set<String> occupes) {
        statutParc.getChildren().setAll(vehicules.stream().map(v -> ligneParc(v, occupes.contains(v.getMatricule()))).toList());
    }

    private HBox ligneParc(Vehicule v, boolean occupe) {
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        Label statut = badge(occupe ? "Occupé" : "Libre", occupe ? "badge-occupe" : "badge-libre");
        statut.setMinWidth(Region.USE_PREF_SIZE);
        HBox ligne = new HBox(8, new Label(v.getMarque() + " · " + v.getMatricule()), espace, statut);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("fleet-row");
        return ligne;
    }

    private static Label badge(String texte, String style) {
        Label badge = new Label(texte);
        badge.getStyleClass().addAll("badge", style);
        return badge;
    }

    private static HBox ligne(VBox gauche, VBox droite) {
        HBox ligne = new HBox(14, gauche, droite);
        HBox.setHgrow(gauche, Priority.ALWAYS);
        HBox.setHgrow(droite, Priority.ALWAYS);
        gauche.setPrefWidth(10);
        droite.setPrefWidth(10);
        return ligne;
    }
}
