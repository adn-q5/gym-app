-- Gestion de salle de sport : schéma MySQL 8 (InnoDB obligatoire pour les clés étrangères)
-- ATTENTION : supprime puis recrée la base gym_db.

DROP DATABASE IF EXISTS gym_db;
CREATE DATABASE gym_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_db;

CREATE TABLE adherent (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  telephone VARCHAR(20),
  email VARCHAR(100),
  CONSTRAINT uq_adherent_email UNIQUE (email)
) ENGINE=InnoDB;

-- ON DELETE CASCADE volontaire : supprimer un adhérent supprime son compte.
-- login fait 100 caractères car le login d'un adhérent est son e-mail.
CREATE TABLE utilisateur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  login VARCHAR(100) NOT NULL,
  password VARCHAR(255) NOT NULL,
  role ENUM('GESTIONNAIRE','ADHERENT') NOT NULL,
  adherent_id INT NULL,
  CONSTRAINT uq_user_login UNIQUE (login),
  CONSTRAINT uq_user_adherent UNIQUE (adherent_id),
  CONSTRAINT fk_user_adherent FOREIGN KEY (adherent_id)
    REFERENCES adherent(id) ON DELETE CASCADE,
  CONSTRAINT ck_user_role CHECK (
    (role = 'ADHERENT'     AND adherent_id IS NOT NULL) OR
    (role = 'GESTIONNAIRE' AND adherent_id IS NULL)
  )
) ENGINE=InnoDB;

CREATE TABLE formule (
  id INT AUTO_INCREMENT PRIMARY KEY,
  designation VARCHAR(50) NOT NULL,
  duree INT NOT NULL,
  tarif DECIMAL(10,2) NOT NULL,
  CONSTRAINT uq_formule_designation UNIQUE (designation),
  CONSTRAINT ck_formule_duree CHECK (duree > 0),
  CONSTRAINT ck_formule_tarif CHECK (tarif > 0)
) ENGINE=InnoDB;

CREATE TABLE abonnement (
  id INT AUTO_INCREMENT PRIMARY KEY,
  date_debut DATE NOT NULL,
  date_fin DATE NOT NULL,
  adherent_id INT NOT NULL,
  formule_id INT NOT NULL,
  CONSTRAINT fk_abo_adherent FOREIGN KEY (adherent_id)
    REFERENCES adherent(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_abo_formule FOREIGN KEY (formule_id)
    REFERENCES formule(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_abo_dates CHECK (date_fin >= date_debut),
  INDEX idx_abo_dates (date_debut, date_fin),
  INDEX idx_abo_adherent (adherent_id)
) ENGINE=InnoDB;

CREATE TABLE paiement (
  id INT AUTO_INCREMENT PRIMARY KEY,
  date_paiement DATE NOT NULL,
  montant DECIMAL(10,2) NOT NULL,
  abonnement_id INT NOT NULL,
  CONSTRAINT fk_paie_abo FOREIGN KEY (abonnement_id)
    REFERENCES abonnement(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_paie_montant CHECK (montant > 0),
  INDEX idx_paie_date (date_paiement)
) ENGINE=InnoDB;

INSERT INTO formule (designation, duree, tarif) VALUES
 ('Mensuel', 1, 300.00),
 ('Trimestriel', 3, 800.00),
 ('Annuel', 12, 2800.00);
