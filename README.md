# Gestion d'un Parc Automobile et des Missions

Application Java 21 + JavaFX 21 (chauffeurs, véhicules, missions) avec base H2 embarquée.

## Lancer

Prérequis : JDK 21 et Maven (ou ouvrir le dossier dans IntelliJ IDEA, « Open as Maven project »).

```bash
mvn javafx:run                         # scénario console, puis interface graphique
mvn javafx:run -Djavafx.args="--cli"   # scénario console seul (base en mémoire)
```

Dans IntelliJ : ouvrir le dossier (contenant `pom.xml`) comme projet Maven, puis lancer `Main`
(ajouter `--cli` dans « Program arguments » pour la console seule).

La base persistante est créée dans `./data/parc_v2.mv.db` au premier lancement, avec 4 chauffeurs,
5 véhicules et 10 missions de départ (`src/main/resources/data.sql`, dates relatives à aujourd'hui).
Supprimer le dossier `data/` pour repartir de zéro.

## Architecture

```
UI JavaFX (ui)  →  FlotteService (service)  →  DAO (dao)  →  JDBC / H2 (database)
                         ↑                         ↑
                 règles métier              model + exception
```

| Paquet | Rôle |
|---|---|
| `model` | Date, DateTime, Personne, Chauffeur, Vehicule, Mission : règles du sujet |
| `exception` | DateInvalide, DateTimeInvalide, PermisInsuffisant, VehiculeIndisponible (contrôlées), PersistenceException (technique) |
| `database` | `DatabaseConfig` (seul endroit où l'on choisit la base), `SchemaInitializer` (schema.sql + data.sql) |
| `dao` | Un DAO par table, `try-with-resources` partout |
| `service` | `FlotteService` : permis, disponibilité, unicité, modifications ; `Statistiques` : chiffres du tableau de bord |
| `ui` | Barre latérale + pages Tableau de bord, Chauffeurs, Véhicules, Missions, Récapitulatif |
| `app` / `Main` | `FleetApp` (JavaFX), `ConsoleDemo` (scénario console) ; `Main --cli` ou GUI |

## Mise à niveau de la base

Access → H2 (SQL standard) : clés primaires et **étrangères** (`mission → chauffeur`, `mission → vehicule`),
`CHECK` sur le permis (`tourisme` / `poids lourds`), la puissance et le tonnage, vrais types
`DATE` et `TIMESTAMP`, `DECIMAL(5,2)` pour le tonnage, et `UNIQUE (matricule, jour_mission)`
qui fait garantir par la base « un véhicule au plus une fois par jour ».
(`jour_mission` recopie la date de `date_time_mission` pour permettre cette contrainte.)

**Changer de SGBD** : modifier `DatabaseConfig` (URL, utilisateur, mot de passe) et la dépendance du pilote dans `pom.xml`.
MySQL : `jdbc:mysql://localhost:3306/parc` + `mysql-connector-j` (remplacer `AUTO_INCREMENT`/`TIMESTAMP` si besoin).
Access : `jdbc:ucanaccess://C:/chemin/parc.accdb` + UCanAccess.

## Règles métier

- Chauffeur : CIN de **exactement 8 caractères** et **20 ans minimum** (`Chauffeur.verifierConditions()`, appelée par le service ; aussi `CHECK` SQL sur le CIN).
- Véhicule `tonnage >= 3,5` → « poids lourds », sinon « tourisme » (`Vehicule.isPoidsLourd()`).
- Un chauffeur « tourisme » ne conduit pas un poids lourd : `PermisInsuffisantException`, levée dans le constructeur de `Mission` (aucune mission invalide n'existe).
- Un véhicule ne sert qu'une fois par jour : `VehiculeIndisponibleException`.
- En cas d'échec dans la page Missions, le message s'affiche et la liste des véhicules valides pour ce chauffeur ce jour-là est proposée ; un clic affecte la mission.

- Modifier un chauffeur ou un véhicule (clic sur une ligne, puis « Modifier ») est refusé si cela rendrait une mission existante invalide.

## Données de départ

Les noms des 4 chauffeurs viennent du sujet ; leurs CIN (1111…) sont complétés à 8 caractères (11111111…).
Naissances, véhicules et missions sont fictifs : remplacer ceux de `data.sql` par les enregistrements du fichier Access.
