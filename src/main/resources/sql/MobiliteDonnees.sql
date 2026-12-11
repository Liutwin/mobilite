-- =====================================================
-- MobiliteBDD - jeu de données (JavaDB / Apache Derby)
-- Vide toutes les tables, remet les compteurs d'identité à 1, puis insère les données.
-- Les id ne sont pas fournis (GENERATED ALWAYS) : l'ordre d'insertion donne 1, 2, 3...
-- Prix en centimes, durées en minutes.
-- Valeurs énumérées en MAJUSCULES (noms des constantes des enums Java).
-- Mot de passe de tous les utilisateurs : Test1234! (stocké en SHA-256 hexadécimal)
-- =====================================================

-- -----------------------------------------------------
-- 1. Vidage (enfants d'abord, à cause des clés étrangères)
-- -----------------------------------------------------
DELETE FROM course;
DELETE FROM ligne_arret;
DELETE FROM titre;
DELETE FROM jour_ferie;
DELETE FROM type_titre;
DELETE FROM utilisateur;
DELETE FROM ligne;
DELETE FROM arret;

ALTER TABLE arret       ALTER COLUMN id RESTART WITH 1;
ALTER TABLE ligne       ALTER COLUMN id RESTART WITH 1;
ALTER TABLE utilisateur ALTER COLUMN id RESTART WITH 1;
ALTER TABLE type_titre  ALTER COLUMN id RESTART WITH 1;
ALTER TABLE jour_ferie  ALTER COLUMN id RESTART WITH 1;
ALTER TABLE titre       ALTER COLUMN id RESTART WITH 1;
ALTER TABLE course      ALTER COLUMN id RESTART WITH 1;

-- -----------------------------------------------------
-- 2. Arrêts
-- -----------------------------------------------------
INSERT INTO arret (nom, adresse) VALUES
  ('La Défense', 'Parvis de la Défense, 92800 Puteaux'),
  ('Charles de Gaulle - Étoile', 'Place Charles de Gaulle, 75008 Paris'),
  ('Auber', 'Rue Auber, 75009 Paris'),
  ('Châtelet - Les Halles', 'Place Marguerite de Navarre, 75001 Paris'),
  ('Gare de Lyon', 'Place Louis-Armand, 75012 Paris'),
  ('Nation', 'Place de la Nation, 75012 Paris'),
  ('Vincennes', 'Avenue de Paris, 94300 Vincennes'),
  ('Concorde', 'Place de la Concorde, 75008 Paris'),
  ('Bastille', 'Place de la Bastille, 75011 Paris'),
  ('Gare du Nord', 'Rue de Dunkerque, 75010 Paris'),
  ('Gare de l''Est', 'Place du 11 Novembre 1918, 75010 Paris'),
  ('Saint-Michel', 'Place Saint-Michel, 75006 Paris'),
  ('Montparnasse - Bienvenüe', 'Place du 18 Juin 1940, 75015 Paris'),
  ('Mairie de Montrouge', 'Avenue de la République, 92120 Montrouge'),
  ('Puteaux', 'Quai de Dion-Bouton, 92800 Puteaux'),
  ('Issy - Val de Seine', 'Rue Camille Desmoulins, 92130 Issy-les-Moulineaux'),
  ('Porte de Versailles', 'Boulevard Victor, 75015 Paris');
-- id : 1=La Défense, 2=Charles de Gaulle - Étoile, 3=Auber, 4=Châtelet - Les Halles, 5=Gare de Lyon, 6=Nation, 7=Vincennes, 8=Concorde, 9=Bastille, 10=Gare du Nord, 11=Gare de l'Est, 12=Saint-Michel, 13=Montparnasse - Bienvenüe, 14=Mairie de Montrouge, 15=Puteaux, 16=Issy - Val de Seine, 17=Porte de Versailles

-- -----------------------------------------------------
-- 3. Lignes (id : 1=RER A, 2=Métro 1, 3=Métro 4, 4=Tram T2)
-- -----------------------------------------------------
INSERT INTO ligne (code, mode, etat_trafic) VALUES
  ('A', 'RER', 'RALENTI'),
  ('1', 'METRO', 'NORMAL'),
  ('4', 'METRO', 'NORMAL'),
  ('T2', 'TRAM', 'INTERROMPU');

-- -----------------------------------------------------
-- 4. Desserte (sens 0 = aller, sens 1 = retour ; temps en minutes depuis le terminus de départ)
-- -----------------------------------------------------
-- RER A : La Défense <-> Vincennes
INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES
  (1, 1, 0, 1, 0),
  (1, 2, 0, 2, 3),
  (1, 3, 0, 3, 5),
  (1, 4, 0, 4, 7),
  (1, 5, 0, 5, 9),
  (1, 6, 0, 6, 12),
  (1, 7, 0, 7, 16),
  (1, 7, 1, 1, 0),
  (1, 6, 1, 2, 4),
  (1, 5, 1, 3, 7),
  (1, 4, 1, 4, 9),
  (1, 3, 1, 5, 11),
  (1, 2, 1, 6, 13),
  (1, 1, 1, 7, 16);
-- Métro 1 : La Défense <-> Nation
INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES
  (2, 1, 0, 1, 0),
  (2, 2, 0, 2, 9),
  (2, 8, 0, 3, 14),
  (2, 4, 0, 4, 19),
  (2, 9, 0, 5, 24),
  (2, 5, 0, 6, 26),
  (2, 6, 0, 7, 31),
  (2, 6, 1, 1, 0),
  (2, 5, 1, 2, 5),
  (2, 9, 1, 3, 7),
  (2, 4, 1, 4, 12),
  (2, 8, 1, 5, 17),
  (2, 2, 1, 6, 22),
  (2, 1, 1, 7, 31);
-- Métro 4 : Gare du Nord <-> Mairie de Montrouge
INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES
  (3, 10, 0, 1, 0),
  (3, 11, 0, 2, 2),
  (3, 4, 0, 3, 8),
  (3, 12, 0, 4, 10),
  (3, 13, 0, 5, 17),
  (3, 14, 0, 6, 25),
  (3, 14, 1, 1, 0),
  (3, 13, 1, 2, 8),
  (3, 12, 1, 3, 15),
  (3, 4, 1, 4, 17),
  (3, 11, 1, 5, 23),
  (3, 10, 1, 6, 25);
-- Tram T2 : La Défense <-> Porte de Versailles
INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES
  (4, 1, 0, 1, 0),
  (4, 15, 0, 2, 3),
  (4, 16, 0, 3, 20),
  (4, 17, 0, 4, 30),
  (4, 17, 1, 1, 0),
  (4, 16, 1, 2, 10),
  (4, 15, 1, 3, 27),
  (4, 1, 1, 4, 30);

-- -----------------------------------------------------
-- 5. Courses (heure de départ du terminus ; premier et dernier départ par type de jour)
-- -----------------------------------------------------
-- RER A : La Défense <-> Vincennes
INSERT INTO course (ligne_id, sens, type_jour, heure_depart) VALUES
  (1, 0, 'SEMAINE', '05:30:00'),
  (1, 0, 'SEMAINE', '07:00:00'),
  (1, 0, 'SEMAINE', '07:15:00'),
  (1, 0, 'SEMAINE', '07:30:00'),
  (1, 0, 'SEMAINE', '07:45:00'),
  (1, 0, 'SEMAINE', '08:00:00'),
  (1, 0, 'SEMAINE', '08:15:00'),
  (1, 0, 'SEMAINE', '08:30:00'),
  (1, 0, 'SEMAINE', '12:00:00'),
  (1, 0, 'SEMAINE', '17:30:00'),
  (1, 0, 'SEMAINE', '17:45:00'),
  (1, 0, 'SEMAINE', '18:00:00'),
  (1, 0, 'SEMAINE', '18:15:00'),
  (1, 0, 'SEMAINE', '18:30:00'),
  (1, 0, 'SEMAINE', '21:00:00'),
  (1, 0, 'SEMAINE', '23:30:00'),
  (1, 0, 'WEEKEND', '06:00:00'),
  (1, 0, 'WEEKEND', '08:00:00'),
  (1, 0, 'WEEKEND', '10:00:00'),
  (1, 0, 'WEEKEND', '12:00:00'),
  (1, 0, 'WEEKEND', '14:00:00'),
  (1, 0, 'WEEKEND', '16:00:00'),
  (1, 0, 'WEEKEND', '18:00:00'),
  (1, 0, 'WEEKEND', '20:00:00'),
  (1, 0, 'WEEKEND', '22:00:00'),
  (1, 0, 'WEEKEND', '23:45:00'),
  (1, 0, 'FERIE', '06:30:00'),
  (1, 0, 'FERIE', '09:00:00'),
  (1, 0, 'FERIE', '12:00:00'),
  (1, 0, 'FERIE', '15:00:00'),
  (1, 0, 'FERIE', '18:00:00'),
  (1, 0, 'FERIE', '21:00:00'),
  (1, 0, 'FERIE', '23:00:00'),
  (1, 1, 'SEMAINE', '05:33:00'),
  (1, 1, 'SEMAINE', '07:03:00'),
  (1, 1, 'SEMAINE', '07:18:00'),
  (1, 1, 'SEMAINE', '07:33:00'),
  (1, 1, 'SEMAINE', '07:48:00'),
  (1, 1, 'SEMAINE', '08:03:00'),
  (1, 1, 'SEMAINE', '08:18:00'),
  (1, 1, 'SEMAINE', '08:33:00'),
  (1, 1, 'SEMAINE', '12:03:00'),
  (1, 1, 'SEMAINE', '17:33:00'),
  (1, 1, 'SEMAINE', '17:48:00'),
  (1, 1, 'SEMAINE', '18:03:00'),
  (1, 1, 'SEMAINE', '18:18:00'),
  (1, 1, 'SEMAINE', '18:33:00'),
  (1, 1, 'SEMAINE', '21:03:00'),
  (1, 1, 'SEMAINE', '23:33:00'),
  (1, 1, 'WEEKEND', '06:03:00'),
  (1, 1, 'WEEKEND', '08:03:00'),
  (1, 1, 'WEEKEND', '10:03:00'),
  (1, 1, 'WEEKEND', '12:03:00'),
  (1, 1, 'WEEKEND', '14:03:00'),
  (1, 1, 'WEEKEND', '16:03:00'),
  (1, 1, 'WEEKEND', '18:03:00'),
  (1, 1, 'WEEKEND', '20:03:00'),
  (1, 1, 'WEEKEND', '22:03:00'),
  (1, 1, 'WEEKEND', '23:48:00'),
  (1, 1, 'FERIE', '06:33:00'),
  (1, 1, 'FERIE', '09:03:00'),
  (1, 1, 'FERIE', '12:03:00'),
  (1, 1, 'FERIE', '15:03:00'),
  (1, 1, 'FERIE', '18:03:00'),
  (1, 1, 'FERIE', '21:03:00'),
  (1, 1, 'FERIE', '23:03:00');
-- Métro 1 : La Défense <-> Nation
INSERT INTO course (ligne_id, sens, type_jour, heure_depart) VALUES
  (2, 0, 'SEMAINE', '05:32:00'),
  (2, 0, 'SEMAINE', '07:02:00'),
  (2, 0, 'SEMAINE', '07:17:00'),
  (2, 0, 'SEMAINE', '07:32:00'),
  (2, 0, 'SEMAINE', '07:47:00'),
  (2, 0, 'SEMAINE', '08:02:00'),
  (2, 0, 'SEMAINE', '08:17:00'),
  (2, 0, 'SEMAINE', '08:32:00'),
  (2, 0, 'SEMAINE', '12:02:00'),
  (2, 0, 'SEMAINE', '17:32:00'),
  (2, 0, 'SEMAINE', '17:47:00'),
  (2, 0, 'SEMAINE', '18:02:00'),
  (2, 0, 'SEMAINE', '18:17:00'),
  (2, 0, 'SEMAINE', '18:32:00'),
  (2, 0, 'SEMAINE', '21:02:00'),
  (2, 0, 'SEMAINE', '23:32:00'),
  (2, 0, 'WEEKEND', '06:02:00'),
  (2, 0, 'WEEKEND', '08:02:00'),
  (2, 0, 'WEEKEND', '10:02:00'),
  (2, 0, 'WEEKEND', '12:02:00'),
  (2, 0, 'WEEKEND', '14:02:00'),
  (2, 0, 'WEEKEND', '16:02:00'),
  (2, 0, 'WEEKEND', '18:02:00'),
  (2, 0, 'WEEKEND', '20:02:00'),
  (2, 0, 'WEEKEND', '22:02:00'),
  (2, 0, 'WEEKEND', '23:47:00'),
  (2, 0, 'FERIE', '06:32:00'),
  (2, 0, 'FERIE', '09:02:00'),
  (2, 0, 'FERIE', '12:02:00'),
  (2, 0, 'FERIE', '15:02:00'),
  (2, 0, 'FERIE', '18:02:00'),
  (2, 0, 'FERIE', '21:02:00'),
  (2, 0, 'FERIE', '23:02:00'),
  (2, 1, 'SEMAINE', '05:35:00'),
  (2, 1, 'SEMAINE', '07:05:00'),
  (2, 1, 'SEMAINE', '07:20:00'),
  (2, 1, 'SEMAINE', '07:35:00'),
  (2, 1, 'SEMAINE', '07:50:00'),
  (2, 1, 'SEMAINE', '08:05:00'),
  (2, 1, 'SEMAINE', '08:20:00'),
  (2, 1, 'SEMAINE', '08:35:00'),
  (2, 1, 'SEMAINE', '12:05:00'),
  (2, 1, 'SEMAINE', '17:35:00'),
  (2, 1, 'SEMAINE', '17:50:00'),
  (2, 1, 'SEMAINE', '18:05:00'),
  (2, 1, 'SEMAINE', '18:20:00'),
  (2, 1, 'SEMAINE', '18:35:00'),
  (2, 1, 'SEMAINE', '21:05:00'),
  (2, 1, 'SEMAINE', '23:35:00'),
  (2, 1, 'WEEKEND', '06:05:00'),
  (2, 1, 'WEEKEND', '08:05:00'),
  (2, 1, 'WEEKEND', '10:05:00'),
  (2, 1, 'WEEKEND', '12:05:00'),
  (2, 1, 'WEEKEND', '14:05:00'),
  (2, 1, 'WEEKEND', '16:05:00'),
  (2, 1, 'WEEKEND', '18:05:00'),
  (2, 1, 'WEEKEND', '20:05:00'),
  (2, 1, 'WEEKEND', '22:05:00'),
  (2, 1, 'WEEKEND', '23:50:00'),
  (2, 1, 'FERIE', '06:35:00'),
  (2, 1, 'FERIE', '09:05:00'),
  (2, 1, 'FERIE', '12:05:00'),
  (2, 1, 'FERIE', '15:05:00'),
  (2, 1, 'FERIE', '18:05:00'),
  (2, 1, 'FERIE', '21:05:00'),
  (2, 1, 'FERIE', '23:05:00');
-- Métro 4 : Gare du Nord <-> Mairie de Montrouge
INSERT INTO course (ligne_id, sens, type_jour, heure_depart) VALUES
  (3, 0, 'SEMAINE', '05:34:00'),
  (3, 0, 'SEMAINE', '07:04:00'),
  (3, 0, 'SEMAINE', '07:19:00'),
  (3, 0, 'SEMAINE', '07:34:00'),
  (3, 0, 'SEMAINE', '07:49:00'),
  (3, 0, 'SEMAINE', '08:04:00'),
  (3, 0, 'SEMAINE', '08:19:00'),
  (3, 0, 'SEMAINE', '08:34:00'),
  (3, 0, 'SEMAINE', '12:04:00'),
  (3, 0, 'SEMAINE', '17:34:00'),
  (3, 0, 'SEMAINE', '17:49:00'),
  (3, 0, 'SEMAINE', '18:04:00'),
  (3, 0, 'SEMAINE', '18:19:00'),
  (3, 0, 'SEMAINE', '18:34:00'),
  (3, 0, 'SEMAINE', '21:04:00'),
  (3, 0, 'SEMAINE', '23:34:00'),
  (3, 0, 'WEEKEND', '06:04:00'),
  (3, 0, 'WEEKEND', '08:04:00'),
  (3, 0, 'WEEKEND', '10:04:00'),
  (3, 0, 'WEEKEND', '12:04:00'),
  (3, 0, 'WEEKEND', '14:04:00'),
  (3, 0, 'WEEKEND', '16:04:00'),
  (3, 0, 'WEEKEND', '18:04:00'),
  (3, 0, 'WEEKEND', '20:04:00'),
  (3, 0, 'WEEKEND', '22:04:00'),
  (3, 0, 'WEEKEND', '23:49:00'),
  (3, 0, 'FERIE', '06:34:00'),
  (3, 0, 'FERIE', '09:04:00'),
  (3, 0, 'FERIE', '12:04:00'),
  (3, 0, 'FERIE', '15:04:00'),
  (3, 0, 'FERIE', '18:04:00'),
  (3, 0, 'FERIE', '21:04:00'),
  (3, 0, 'FERIE', '23:04:00'),
  (3, 1, 'SEMAINE', '05:37:00'),
  (3, 1, 'SEMAINE', '07:07:00'),
  (3, 1, 'SEMAINE', '07:22:00'),
  (3, 1, 'SEMAINE', '07:37:00'),
  (3, 1, 'SEMAINE', '07:52:00'),
  (3, 1, 'SEMAINE', '08:07:00'),
  (3, 1, 'SEMAINE', '08:22:00'),
  (3, 1, 'SEMAINE', '08:37:00'),
  (3, 1, 'SEMAINE', '12:07:00'),
  (3, 1, 'SEMAINE', '17:37:00'),
  (3, 1, 'SEMAINE', '17:52:00'),
  (3, 1, 'SEMAINE', '18:07:00'),
  (3, 1, 'SEMAINE', '18:22:00'),
  (3, 1, 'SEMAINE', '18:37:00'),
  (3, 1, 'SEMAINE', '21:07:00'),
  (3, 1, 'SEMAINE', '23:37:00'),
  (3, 1, 'WEEKEND', '06:07:00'),
  (3, 1, 'WEEKEND', '08:07:00'),
  (3, 1, 'WEEKEND', '10:07:00'),
  (3, 1, 'WEEKEND', '12:07:00'),
  (3, 1, 'WEEKEND', '14:07:00'),
  (3, 1, 'WEEKEND', '16:07:00'),
  (3, 1, 'WEEKEND', '18:07:00'),
  (3, 1, 'WEEKEND', '20:07:00'),
  (3, 1, 'WEEKEND', '22:07:00'),
  (3, 1, 'WEEKEND', '23:52:00'),
  (3, 1, 'FERIE', '06:37:00'),
  (3, 1, 'FERIE', '09:07:00'),
  (3, 1, 'FERIE', '12:07:00'),
  (3, 1, 'FERIE', '15:07:00'),
  (3, 1, 'FERIE', '18:07:00'),
  (3, 1, 'FERIE', '21:07:00'),
  (3, 1, 'FERIE', '23:07:00');
-- Tram T2 : La Défense <-> Porte de Versailles
INSERT INTO course (ligne_id, sens, type_jour, heure_depart) VALUES
  (4, 0, 'SEMAINE', '05:36:00'),
  (4, 0, 'SEMAINE', '07:06:00'),
  (4, 0, 'SEMAINE', '07:21:00'),
  (4, 0, 'SEMAINE', '07:36:00'),
  (4, 0, 'SEMAINE', '07:51:00'),
  (4, 0, 'SEMAINE', '08:06:00'),
  (4, 0, 'SEMAINE', '08:21:00'),
  (4, 0, 'SEMAINE', '08:36:00'),
  (4, 0, 'SEMAINE', '12:06:00'),
  (4, 0, 'SEMAINE', '17:36:00'),
  (4, 0, 'SEMAINE', '17:51:00'),
  (4, 0, 'SEMAINE', '18:06:00'),
  (4, 0, 'SEMAINE', '18:21:00'),
  (4, 0, 'SEMAINE', '18:36:00'),
  (4, 0, 'SEMAINE', '21:06:00'),
  (4, 0, 'SEMAINE', '23:36:00'),
  (4, 0, 'WEEKEND', '06:06:00'),
  (4, 0, 'WEEKEND', '08:06:00'),
  (4, 0, 'WEEKEND', '10:06:00'),
  (4, 0, 'WEEKEND', '12:06:00'),
  (4, 0, 'WEEKEND', '14:06:00'),
  (4, 0, 'WEEKEND', '16:06:00'),
  (4, 0, 'WEEKEND', '18:06:00'),
  (4, 0, 'WEEKEND', '20:06:00'),
  (4, 0, 'WEEKEND', '22:06:00'),
  (4, 0, 'WEEKEND', '23:51:00'),
  (4, 0, 'FERIE', '06:36:00'),
  (4, 0, 'FERIE', '09:06:00'),
  (4, 0, 'FERIE', '12:06:00'),
  (4, 0, 'FERIE', '15:06:00'),
  (4, 0, 'FERIE', '18:06:00'),
  (4, 0, 'FERIE', '21:06:00'),
  (4, 0, 'FERIE', '23:06:00'),
  (4, 1, 'SEMAINE', '05:39:00'),
  (4, 1, 'SEMAINE', '07:09:00'),
  (4, 1, 'SEMAINE', '07:24:00'),
  (4, 1, 'SEMAINE', '07:39:00'),
  (4, 1, 'SEMAINE', '07:54:00'),
  (4, 1, 'SEMAINE', '08:09:00'),
  (4, 1, 'SEMAINE', '08:24:00'),
  (4, 1, 'SEMAINE', '08:39:00'),
  (4, 1, 'SEMAINE', '12:09:00'),
  (4, 1, 'SEMAINE', '17:39:00'),
  (4, 1, 'SEMAINE', '17:54:00'),
  (4, 1, 'SEMAINE', '18:09:00'),
  (4, 1, 'SEMAINE', '18:24:00'),
  (4, 1, 'SEMAINE', '18:39:00'),
  (4, 1, 'SEMAINE', '21:09:00'),
  (4, 1, 'SEMAINE', '23:39:00'),
  (4, 1, 'WEEKEND', '06:09:00'),
  (4, 1, 'WEEKEND', '08:09:00'),
  (4, 1, 'WEEKEND', '10:09:00'),
  (4, 1, 'WEEKEND', '12:09:00'),
  (4, 1, 'WEEKEND', '14:09:00'),
  (4, 1, 'WEEKEND', '16:09:00'),
  (4, 1, 'WEEKEND', '18:09:00'),
  (4, 1, 'WEEKEND', '20:09:00'),
  (4, 1, 'WEEKEND', '22:09:00'),
  (4, 1, 'WEEKEND', '23:54:00'),
  (4, 1, 'FERIE', '06:39:00'),
  (4, 1, 'FERIE', '09:09:00'),
  (4, 1, 'FERIE', '12:09:00'),
  (4, 1, 'FERIE', '15:09:00'),
  (4, 1, 'FERIE', '18:09:00'),
  (4, 1, 'FERIE', '21:09:00'),
  (4, 1, 'FERIE', '23:09:00');

-- -----------------------------------------------------
-- 6. Jours fériés (calendrier 2026-2027 ; Pâques 2027 = 28 mars)
-- -----------------------------------------------------
INSERT INTO jour_ferie (date_ferie) VALUES
  ('2026-12-25'), ('2027-01-01'), ('2027-03-29'), ('2027-05-01'),
  ('2027-05-06'), ('2027-05-08'), ('2027-05-17'), ('2027-07-14'),
  ('2027-08-15'), ('2027-11-01'), ('2027-11-11'), ('2027-12-25');

-- -----------------------------------------------------
-- 7. Catalogue des titres (prix en centimes, ordre de grandeur IDFM)
-- id : 1=Métro-Train-RER, 2=Bus-Tram, 3=Aéroport, 4=Navigo Jour, 5=Navigo Semaine, 6=Navigo Mois
-- -----------------------------------------------------
INSERT INTO type_titre (libelle, categorie, prix_plein, prix_reduit) VALUES
  ('Ticket Métro-Train-RER', 'UNITAIRE', 250, 125),
  ('Ticket Bus-Tram', 'UNITAIRE', 200, 100),
  ('Billet Aéroport de Paris', 'UNITAIRE', 1300, 650),
  ('Forfait Navigo Jour', 'JOUR', 1200, 600),
  ('Forfait Navigo Semaine', 'SEMAINE', 3200, 1600),
  ('Forfait Navigo Mois', 'MOIS', 9000, 4500);

-- -----------------------------------------------------
-- 8. Utilisateurs (id : 1=Alice, 2=Karim, 3=Sophie sans achat)
-- -----------------------------------------------------
INSERT INTO utilisateur (email, mot_de_passe, nom, prenom, statut_tarifaire) VALUES
  ('alice.martin@example.com', '0fadf52a4580cfebb99e61162139af3d3a6403c1d36b83e4962b721d1c8cbd0b', 'Martin', 'Alice', 'PLEIN'),
  ('karim.benali@example.com', '0fadf52a4580cfebb99e61162139af3d3a6403c1d36b83e4962b721d1c8cbd0b', 'Benali', 'Karim', 'REDUIT'),
  ('sophie.legall@example.com', '0fadf52a4580cfebb99e61162139af3d3a6403c1d36b83e4962b721d1c8cbd0b', 'Le Gall', 'Sophie', 'PLEIN');

-- -----------------------------------------------------
-- 9. Titres achetés (un valide, un non validé, des expirés)
-- -----------------------------------------------------
INSERT INTO titre (utilisateur_id, type_titre_id, date_achat, prix_paye, date_debut_validite, date_fin_validite) VALUES
  (1, 6, '2026-11-28 18:42:00', 9000, '2026-12-01 00:00:00', '2026-12-31 23:59:59'),
  (1, 1, '2026-12-05 10:12:00', 250, NULL, NULL),
  (2, 5, '2026-11-22 09:05:00', 1600, '2026-11-23 00:00:00', '2026-11-29 23:59:59'),
  (2, 3, '2026-12-06 14:15:00', 650, '2026-12-06 14:20:00', '2026-12-06 15:50:00'),
  (2, 4, '2026-12-07 07:50:00', 600, '2026-12-07 00:00:00', '2026-12-07 23:59:59');
