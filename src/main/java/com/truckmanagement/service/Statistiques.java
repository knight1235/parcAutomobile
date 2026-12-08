package com.truckmanagement.service;

import com.truckmanagement.model.Chauffeur;
import com.truckmanagement.model.Mission;
import com.truckmanagement.model.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Chiffres du tableau de bord, calculés à partir de listes déjà chargées (aucun accès base). */
public record Statistiques(int chauffeurs, int chauffeursTourisme, int chauffeursPoidsLourds,
                           int vehicules, int vehiculesTourisme, int vehiculesPoidsLourds,
                           int missions, int missionsAujourdhui, int vehiculesOccupes, int vehiculesLibres) {

    public static Statistiques calculer(List<Chauffeur> chauffeurs, List<Vehicule> vehicules,
                                        List<Mission> missions, LocalDate jour) {
        int lourdsChauffeurs = (int) chauffeurs.stream().filter(c -> Chauffeur.POIDS_LOURDS.equals(c.getPermis())).count();
        int lourdsVehicules = (int) vehicules.stream().filter(Vehicule::isPoidsLourd).count();
        Set<String> occupes = matriculesOccupes(missions, jour);
        int occupesDuParc = (int) vehicules.stream().filter(v -> occupes.contains(v.getMatricule())).count();
        return new Statistiques(
                chauffeurs.size(), chauffeurs.size() - lourdsChauffeurs, lourdsChauffeurs,
                vehicules.size(), vehicules.size() - lourdsVehicules, lourdsVehicules,
                missions.size(), (int) missions.stream().filter(m -> m.getDateTimeMission().toLocalDate().equals(jour)).count(),
                occupesDuParc, vehicules.size() - occupesDuParc);
    }

    public static Set<String> matriculesOccupes(List<Mission> missions, LocalDate jour) {
        return missions.stream()
                .filter(m -> m.getDateTimeMission().toLocalDate().equals(jour))
                .map(m -> m.getVehicule().getMatricule())
                .collect(Collectors.toSet());
    }

    public static Map<LocalDate, Long> missionsParJour(List<Mission> missions) {
        return missions.stream().collect(Collectors.groupingBy(m -> m.getDateTimeMission().toLocalDate(), Collectors.counting()));
    }
}
