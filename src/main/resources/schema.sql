-- Schéma relationnel : clés primaires, clés étrangères, unicité et contrôles de domaine.
CREATE TABLE IF NOT EXISTS chauffeur (
    cin            VARCHAR(8)   PRIMARY KEY CHECK (LENGTH(cin) = 8),
    nom            VARCHAR(50)  NOT NULL,
    prenom         VARCHAR(50)  NOT NULL,
    date_naissance DATE         NOT NULL,
    permis         VARCHAR(20)  NOT NULL CHECK (permis IN ('tourisme', 'poids lourds'))
);

CREATE TABLE IF NOT EXISTS vehicule (
    matricule VARCHAR(20)   PRIMARY KEY,
    marque    VARCHAR(50)   NOT NULL,
    puissance INT           NOT NULL CHECK (puissance > 0),
    couleur   VARCHAR(30)   NOT NULL,
    tonnage   DECIMAL(5, 2) NOT NULL CHECK (tonnage >= 0)
);

-- jour_mission duplique la date de date_time_mission : il permet à la base elle-même
-- de garantir « un véhicule au plus une fois par jour » via la contrainte UNIQUE.
CREATE TABLE IF NOT EXISTS mission (
    id_mission        INT       AUTO_INCREMENT PRIMARY KEY,
    cin               VARCHAR(8)  NOT NULL,
    matricule         VARCHAR(20) NOT NULL,
    date_time_mission TIMESTAMP   NOT NULL,
    jour_mission      DATE        NOT NULL,
    CONSTRAINT fk_mission_chauffeur FOREIGN KEY (cin)       REFERENCES chauffeur (cin),
    CONSTRAINT fk_mission_vehicule  FOREIGN KEY (matricule) REFERENCES vehicule (matricule),
    CONSTRAINT uq_vehicule_par_jour UNIQUE (matricule, jour_mission)
)
