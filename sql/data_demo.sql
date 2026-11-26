-- Données de démonstration (à exécuter après schema.sql).
-- Mots de passe hachés en SHA-256 hexadécimal, même format que PasswordUtil.hasher().
-- Comptes : admin / admin123 (gestionnaire), yassine@mail.ma / adh123 (adhérent).
USE gym_db;

INSERT INTO adherent (nom, telephone, email) VALUES
 ('Yassine Alaoui', '0600000001', 'yassine@mail.ma'),
 ('Salma Bennani',  '0600000002', 'salma@mail.ma'),
 ('Karim Idrissi',  '0600000003', 'karim@mail.ma');

INSERT INTO utilisateur (login, password, role, adherent_id) VALUES
 ('admin',           SHA2('admin123', 256), 'GESTIONNAIRE', NULL),
 ('yassine@mail.ma', SHA2('adh123', 256),   'ADHERENT',     1);

-- Dates relatives à aujourd'hui : dateFin = dateDebut + durée (mois) - 1 jour (règle R2)
SET @d1 = CURDATE() - INTERVAL 10 DAY;   -- Yassine : mensuel actif
SET @d2 = CURDATE() - INTERVAL 5 MONTH;  -- Salma : trimestriel expiré
SET @d3 = CURDATE() - INTERVAL 2 MONTH;  -- Karim : annuel actif

INSERT INTO abonnement (date_debut, date_fin, adherent_id, formule_id) VALUES
 (@d1, @d1 + INTERVAL 1 MONTH - INTERVAL 1 DAY, 1, 1),
 (@d2, @d2 + INTERVAL 3 MONTH - INTERVAL 1 DAY, 2, 2),
 (@d3, @d3 + INTERVAL 12 MONTH - INTERVAL 1 DAY, 3, 3);

INSERT INTO paiement (date_paiement, montant, abonnement_id) VALUES
 (@d1, 150.00, 1),   -- paiement partiel : reste 150 DH
 (@d2, 800.00, 2),
 (@d3, 2800.00, 3);
