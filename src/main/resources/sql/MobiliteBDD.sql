-- =====================================================
-- MobiliteBDD - script de création pour JavaDB (Apache Derby)
-- À exécuter sur la connexion jdbc:derby://localhost:1527/mobiliteBDD
-- Prix stockés en centimes (INT), durées en minutes (INT)
-- Valeurs énumérées en MAJUSCULES : elles correspondent aux noms des constantes
-- des enums Java (@Enumerated(EnumType.STRING)).
-- =====================================================

-- -----------------------------------------------------
-- Table arret
-- -----------------------------------------------------
CREATE TABLE arret (
  id       INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  nom      VARCHAR(100) NOT NULL,
  adresse  VARCHAR(255),
  CONSTRAINT pk_arret PRIMARY KEY (id),
  CONSTRAINT uq_arret_adresse UNIQUE (adresse)
);

-- -----------------------------------------------------
-- Table ligne
-- -----------------------------------------------------
CREATE TABLE ligne (
  id           INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  code         VARCHAR(10) NOT NULL,
  mode         VARCHAR(10) NOT NULL,
  etat_trafic  VARCHAR(10) DEFAULT 'NORMAL' NOT NULL,
  CONSTRAINT pk_ligne PRIMARY KEY (id),
  CONSTRAINT ck_ligne_mode CHECK (mode IN ('METRO', 'RER', 'TRANSILIEN', 'TRAM', 'BUS')),
  CONSTRAINT ck_ligne_etat CHECK (etat_trafic IN ('NORMAL', 'RALENTI', 'INTERROMPU'))
);

-- -----------------------------------------------------
-- Table utilisateur
-- -----------------------------------------------------
CREATE TABLE utilisateur (
  id                INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  email             VARCHAR(100) NOT NULL,
  mot_de_passe      VARCHAR(255) NOT NULL,
  nom               VARCHAR(45),
  prenom            VARCHAR(45),
  statut_tarifaire  VARCHAR(10) DEFAULT 'PLEIN' NOT NULL,
  CONSTRAINT pk_utilisateur PRIMARY KEY (id),
  CONSTRAINT uq_utilisateur_email UNIQUE (email),
  CONSTRAINT ck_utilisateur_statut CHECK (statut_tarifaire IN ('PLEIN', 'REDUIT'))
);

-- -----------------------------------------------------
-- Table type_titre
-- -----------------------------------------------------
CREATE TABLE type_titre (
  id           INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  libelle      VARCHAR(100) NOT NULL,
  categorie    VARCHAR(10) NOT NULL,
  prix_plein   INT NOT NULL,
  prix_reduit  INT NOT NULL,
  CONSTRAINT pk_type_titre PRIMARY KEY (id),
  CONSTRAINT ck_type_titre_categorie CHECK (categorie IN ('UNITAIRE', 'JOUR', 'SEMAINE', 'MOIS'))
);

-- -----------------------------------------------------
-- Table jour_ferie
-- -----------------------------------------------------
CREATE TABLE jour_ferie (
  id          INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  date_ferie  DATE NOT NULL,
  CONSTRAINT pk_jour_ferie PRIMARY KEY (id),
  CONSTRAINT uq_jour_ferie_date UNIQUE (date_ferie)
);

-- -----------------------------------------------------
-- Table titre (un achat = une ligne)
-- -----------------------------------------------------
CREATE TABLE titre (
  id                   INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  utilisateur_id       INT NOT NULL,
  type_titre_id        INT NOT NULL,
  date_achat           TIMESTAMP NOT NULL,
  prix_paye            INT NOT NULL,
  date_debut_validite  TIMESTAMP,
  date_fin_validite    TIMESTAMP,
  CONSTRAINT pk_titre PRIMARY KEY (id),
  CONSTRAINT fk_titre_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
  CONSTRAINT fk_titre_type_titre FOREIGN KEY (type_titre_id) REFERENCES type_titre (id)
);

-- -----------------------------------------------------
-- Table ligne_arret (desserte ordonnée par sens)
-- -----------------------------------------------------
CREATE TABLE ligne_arret (
  ligne_id              INT NOT NULL,
  arret_id              INT NOT NULL,
  sens                  SMALLINT NOT NULL,
  ordre                 INT NOT NULL,
  temps_depuis_origine  INT NOT NULL,
  CONSTRAINT pk_ligne_arret PRIMARY KEY (ligne_id, arret_id, sens),
  CONSTRAINT uq_ligne_arret_ordre UNIQUE (ligne_id, sens, ordre),
  CONSTRAINT ck_ligne_arret_sens CHECK (sens IN (0, 1)),
  CONSTRAINT fk_ligne_arret_ligne FOREIGN KEY (ligne_id) REFERENCES ligne (id),
  CONSTRAINT fk_ligne_arret_arret FOREIGN KEY (arret_id) REFERENCES arret (id)
);

-- -----------------------------------------------------
-- Table course (un départ depuis l'origine de la ligne)
-- -----------------------------------------------------
CREATE TABLE course (
  id            INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
  ligne_id      INT NOT NULL,
  sens          SMALLINT NOT NULL,
  type_jour     VARCHAR(10) NOT NULL,
  heure_depart  TIME NOT NULL,
  CONSTRAINT pk_course PRIMARY KEY (id),
  CONSTRAINT ck_course_sens CHECK (sens IN (0, 1)),
  CONSTRAINT ck_course_type_jour CHECK (type_jour IN ('SEMAINE', 'WEEKEND', 'FERIE')),
  CONSTRAINT fk_course_ligne FOREIGN KEY (ligne_id) REFERENCES ligne (id)
);
