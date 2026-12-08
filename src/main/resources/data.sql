-- Données de départ (chargées uniquement si la table chauffeur est vide).
-- Les 4 chauffeurs viennent du sujet (CIN complétés à 8 caractères) ; naissances, véhicules
-- et missions sont fictifs. Les dates des missions sont relatives à aujourd'hui pour que
-- le tableau de bord ait toujours des données récentes.
INSERT INTO chauffeur (cin, nom, prenom, date_naissance, permis) VALUES
    ('11111111', 'Ali',     'Ahmed',   DATE '1990-05-12', 'tourisme');
INSERT INTO chauffeur (cin, nom, prenom, date_naissance, permis) VALUES
    ('22222222', 'Mohamed', 'Sami',    DATE '1985-11-03', 'poids lourds');
INSERT INTO chauffeur (cin, nom, prenom, date_naissance, permis) VALUES
    ('33333333', 'Walid',   'Karim',   DATE '1995-02-27', 'tourisme');
INSERT INTO chauffeur (cin, nom, prenom, date_naissance, permis) VALUES
    ('44444444', 'Amine',   'Youssef', DATE '1988-09-18', 'poids lourds');

INSERT INTO vehicule (matricule, marque, puissance, couleur, tonnage) VALUES
    ('123 TUN 4567', 'Peugeot',         6,  'Blanc', 1.20);
INSERT INTO vehicule (matricule, marque, puissance, couleur, tonnage) VALUES
    ('234 TUN 5678', 'Renault',         7,  'Gris',  1.50);
INSERT INTO vehicule (matricule, marque, puissance, couleur, tonnage) VALUES
    ('345 TUN 6789', 'Mercedes Actros', 40, 'Rouge', 18.00);
INSERT INTO vehicule (matricule, marque, puissance, couleur, tonnage) VALUES
    ('456 TUN 7890', 'Isuzu NPR',       12, 'Bleu',  3.50);
INSERT INTO vehicule (matricule, marque, puissance, couleur, tonnage) VALUES
    ('567 TUN 8901', 'Volkswagen',      8,  'Noir',  1.40);

INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('11111111', '123 TUN 4567', DATEADD('HOUR', 8,  CAST(DATEADD('DAY', -5, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', -5, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('22222222', '345 TUN 6789', DATEADD('HOUR', 9,  CAST(DATEADD('DAY', -4, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', -4, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('33333333', '234 TUN 5678', DATEADD('HOUR', 8,  CAST(DATEADD('DAY', -3, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', -3, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('44444444', '456 TUN 7890', DATEADD('HOUR', 14, CAST(DATEADD('DAY', -3, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', -3, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('11111111', '567 TUN 8901', DATEADD('HOUR', 10, CAST(DATEADD('DAY', -2, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', -2, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('22222222', '456 TUN 7890', DATEADD('HOUR', 7,  CAST(DATEADD('DAY', -1, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', -1, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('44444444', '345 TUN 6789', DATEADD('HOUR', 8,  CAST(CURRENT_DATE AS TIMESTAMP)), CURRENT_DATE);
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('33333333', '123 TUN 4567', DATEADD('HOUR', 13, CAST(CURRENT_DATE AS TIMESTAMP)), CURRENT_DATE);
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('11111111', '234 TUN 5678', DATEADD('HOUR', 9,  CAST(DATEADD('DAY', 1, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', 1, CURRENT_DATE));
INSERT INTO mission (cin, matricule, date_time_mission, jour_mission) VALUES
    ('22222222', '345 TUN 6789', DATEADD('HOUR', 8,  CAST(DATEADD('DAY', 2, CURRENT_DATE) AS TIMESTAMP)), DATEADD('DAY', 2, CURRENT_DATE))
