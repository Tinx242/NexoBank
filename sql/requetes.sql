-- ============================================================================
-- Nexo Bank - Étape 5 : requêtes SQL d'entraînement
-- À exécuter dans phpMyAdmin APRÈS schema.sql et donnees_test.sql.
-- Astuce : exécutez les requêtes UNE PAR UNE (sélectionnez-la, puis "Exécuter").
-- Les résultats attendus sont indiqués en commentaire (avec les données de test).
-- ============================================================================
USE nexobank;

-- ----------------------------------------------------------------------------
-- PARTIE 1 : LIRE LES DONNÉES (SELECT, WHERE, ORDER BY)
-- ----------------------------------------------------------------------------

-- 1.1 Tout afficher d'une table
SELECT * FROM client;
-- Attendu : 3 lignes (Dupont, Martin, Bernard)

-- 1.2 Choisir ses colonnes et trier
SELECT nom_client, prenom_client, ville_client
FROM client
ORDER BY nom_client ASC;
-- Attendu : Bernard (Lyon), Dupont (Brétigny-sur-Orge), Martin (Paris)

-- 1.3 Filtrer avec WHERE
SELECT nom_client, prenom_client
FROM client
WHERE ville_client = 'Paris';
-- Attendu : Martin Paul

-- 1.4 Comptes en découvert (solde négatif)
SELECT numero_compte, type_compte, solde_compte, decouvert_autorise_compte
FROM compte
WHERE solde_compte < 0;
-- Attendu : 1 ligne, le compte ...788 (solde -50.00, découvert autorisé 150.00)

-- ----------------------------------------------------------------------------
-- PARTIE 2 : RELIER LES TABLES (JOIN)
-- ----------------------------------------------------------------------------

-- 2.1 Tous les comptes avec le nom de leur titulaire
SELECT c.nom_client, c.prenom_client, cp.numero_compte, cp.type_compte, cp.solde_compte
FROM client c
JOIN compte cp ON cp.id_client = c.id_client
ORDER BY c.nom_client, cp.type_compte;
-- Attendu : 4 lignes
--   Bernard Sofia  ...788  COURANT   -50.00
--   Dupont  Marie  ...189  COURANT   300.00
--   Dupont  Marie  ...257  EPARGNE  1020.00
--   Martin  Paul   ...123  COURANT   300.00

-- 2.2 Les comptes d'un client précis (ici Marie Dupont, id_client = 1)
SELECT cp.numero_compte, cp.type_compte, cp.solde_compte
FROM compte cp
WHERE cp.id_client = 1;
-- Attendu : 2 lignes (le courant et l'épargne de Marie)

-- 2.3 L'historique d'un compte : les 10 dernières opérations, la plus récente en premier
SELECT o.date_operation, o.type_operation, o.montant_operation, o.libelle_operation
FROM operation o
WHERE o.numero_compte = 'FR7630001000011234567890189'
ORDER BY o.date_operation DESC
LIMIT 10;
-- Attendu : 3 lignes
--   2024-03-10 09:00  VIREMENT_SORTANT  120.00  Virement vers Paul
--   2024-02-03 18:12  RETRAIT            80.00  Retrait distributeur
--   2024-01-15 10:30  DEPOT             500.00  Dépôt initial

-- 2.4 Les opérations avec le nom du client (jointure sur 3 tables)
SELECT c.nom_client, cp.numero_compte, o.date_operation, o.type_operation, o.montant_operation
FROM operation o
JOIN compte cp ON cp.numero_compte = o.numero_compte
JOIN client c  ON c.id_client = cp.id_client
ORDER BY o.date_operation;
-- Attendu : 9 lignes, de la plus ancienne (2024-01-15) à la plus récente (2025-07-01)

-- ----------------------------------------------------------------------------
-- PARTIE 3 : CALCULER (COUNT, SUM, GROUP BY, HAVING)
-- ----------------------------------------------------------------------------

-- 3.1 Nombre de comptes par client
SELECT c.nom_client, c.prenom_client, COUNT(cp.numero_compte) AS nb_comptes
FROM client c
LEFT JOIN compte cp ON cp.id_client = c.id_client
GROUP BY c.id_client, c.nom_client, c.prenom_client;
-- Attendu : Dupont 2, Martin 1, Bernard 1
-- (LEFT JOIN : un client SANS compte apparaîtrait avec 0. Avec JOIN, il disparaîtrait.)

-- 3.2 Total des avoirs par client
SELECT c.nom_client, c.prenom_client, SUM(cp.solde_compte) AS total_avoirs
FROM client c
JOIN compte cp ON cp.id_client = c.id_client
GROUP BY c.id_client, c.nom_client, c.prenom_client
ORDER BY total_avoirs DESC;
-- Attendu : Dupont 1320.00, Martin 300.00, Bernard -50.00

-- 3.3 Seulement les clients dont le total dépasse 500 EUR (HAVING filtre APRÈS le calcul)
SELECT c.nom_client, SUM(cp.solde_compte) AS total_avoirs
FROM client c
JOIN compte cp ON cp.id_client = c.id_client
GROUP BY c.id_client, c.nom_client
HAVING SUM(cp.solde_compte) > 500;
-- Attendu : Dupont 1320.00

-- 3.4 Nombre d'opérations par type
SELECT type_operation, COUNT(*) AS nb, SUM(montant_operation) AS total
FROM operation
GROUP BY type_operation
ORDER BY nb DESC;
-- Attendu : DEPOT 4 (1780.00), RETRAIT 2 (230.00), puis VIREMENT_SORTANT, VIREMENT_ENTRANT
--           et INTERETS à 1 opération chacun

-- 3.5 Vérifier que chaque solde correspond à l'historique des opérations
SELECT cp.numero_compte,
       cp.solde_compte,
       SUM(CASE WHEN o.type_operation IN ('DEPOT','VIREMENT_ENTRANT','INTERETS')
                THEN o.montant_operation
                ELSE -o.montant_operation END) AS solde_recalcule
FROM compte cp
JOIN operation o ON o.numero_compte = cp.numero_compte
GROUP BY cp.numero_compte, cp.solde_compte;
-- Attendu : solde_compte = solde_recalcule sur les 4 lignes (300, 1020, 300, -50)

-- ----------------------------------------------------------------------------
-- PARTIE 4 : MODIFIER (INSERT, UPDATE) - toujours dans une TRANSACTION
-- ROLLBACK annule tout : vos données de test restent intactes.
-- Remplacez ROLLBACK par COMMIT pour valider définitivement.
-- ----------------------------------------------------------------------------

-- 4.1 Modifier une information
START TRANSACTION;
UPDATE client
SET telephone_client = '0700000000'
WHERE id_client = 2;                       -- SANS WHERE, TOUS les clients seraient modifiés !
SELECT id_client, nom_client, telephone_client FROM client WHERE id_client = 2;
ROLLBACK;
-- Attendu : Martin avec le téléphone 0700000000 (avant le ROLLBACK)

-- 4.2 Un virement complet : tout réussit ensemble, ou rien (règle de gestion n°8)
--     Virement de 50 EUR du compte de Marie (...189) vers celui de Paul (...123)
START TRANSACTION;
UPDATE compte SET solde_compte = solde_compte - 50 WHERE numero_compte = 'FR7630001000011234567890189';
UPDATE compte SET solde_compte = solde_compte + 50 WHERE numero_compte = 'FR7630001000019876543210123';
INSERT INTO operation (type_operation, montant_operation, libelle_operation, numero_compte)
VALUES ('VIREMENT_SORTANT', 50.00, 'Virement vers Paul',     'FR7630001000011234567890189'),
       ('VIREMENT_ENTRANT', 50.00, 'Virement reçu de Marie', 'FR7630001000019876543210123');
SELECT numero_compte, solde_compte FROM compte
WHERE numero_compte IN ('FR7630001000011234567890189', 'FR7630001000019876543210123');
ROLLBACK;
-- Attendu avant le ROLLBACK : ...189 passe à 250.00 et ...123 passe à 350.00
-- C'est exactement ce que fera votre code Java avec JDBC (commit / rollback).

-- ----------------------------------------------------------------------------
-- PARTIE 5 : LES SÉCURITÉS DE LA BASE (ces requêtes DOIVENT échouer)
-- Exécutez-les une par une et lisez le message d'erreur : c'est le but !
-- ----------------------------------------------------------------------------

-- 5.1 Montant négatif -> viole le CHECK ck_montant_positif
-- INSERT INTO operation (type_operation, montant_operation, numero_compte)
-- VALUES ('DEPOT', -10.00, 'FR7630001000011234567890189');

-- 5.2 Découvert dépassé -> viole le CHECK ck_solde_minimum
--     (le compte ...123 a un découvert autorisé de 100 EUR et 300 EUR de solde)
-- UPDATE compte SET solde_compte = -500 WHERE numero_compte = 'FR7630001000019876543210123';

-- 5.3 Découvert sur un compte épargne -> viole le CHECK ck_decouvert_courant
-- UPDATE compte SET decouvert_autorise_compte = 100 WHERE type_compte = 'EPARGNE';

-- 5.4 Deux clients avec la même pièce d'identité -> viole la contrainte UNIQUE
-- INSERT INTO client (nom_client, prenom_client, date_naissance_client, adresse_client,
--                     code_postal_client, ville_client, type_piece_client, numero_piece_client)
-- VALUES ('Test', 'Doublon', '1995-05-05', '1 rue du Test', '75001', 'Paris', 'CNI', '190491234567');

-- 5.5 Compte rattaché à un client qui n'existe pas -> viole la clé étrangère
-- INSERT INTO compte (numero_compte, type_compte, date_ouverture_compte, id_client)
-- VALUES ('FR0000000000000000000000000', 'COURANT', '2025-01-01', 999);

-- 5.6 Supprimer un client qui possède des comptes -> bloqué par ON DELETE RESTRICT
-- DELETE FROM client WHERE id_client = 1;
