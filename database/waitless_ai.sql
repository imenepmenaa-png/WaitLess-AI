-- =====================================================================
-- WaitLess AI : base de démonstration (MariaDB 10.4)
-- Organisation, personnes, adresses et numéros sont FICTIFS.
--
-- ATTENTION : ce fichier SUPPRIME puis recrée les tables de la base
-- waitless_ai. Les données existantes sont perdues.
--
-- Import : phpMyAdmin > onglet « Importer » > choisir ce fichier (utf-8).
-- Importez-le le jour de la démonstration : les tickets « du jour » sont
-- datés par rapport à l'heure de l'import (de préférence en journée).
--
-- COMPTES DE DÉMONSTRATION (jamais en production)
--
--   ADMIN (web)     mot de passe : Admin@Mines2026
--     hichem.trabelsi@mines-tunis.example  (Hichem Trabelsi)
--
--   AGENTS (web)    mot de passe : Agent@Mines2026
--     sonia.benamor@mines-tunis.example          (guichet 1)
--     walid.gharbi@mines-tunis.example           (guichet 2)
--     nadia.jlassi@mines-tunis.example           (guichet 3)
--     mehdi.chaabane@mines-tunis.example         (guichet 4)
--     rim.mansouri@mines-tunis.example           (guichet 5)
--
--   CLIENTS (mobile) mot de passe : Client@Mines2026
--     yasmine.bensalah@courriel.example
--     ahmed.khelifi@courriel.example
--     mariem.bouazizi@courriel.example
--     sami.dridi@courriel.example
--     ines.hamdi@courriel.example
--     oussama.mejri@courriel.example
--     salma.ayari@courriel.example
--     fares.zouari@courriel.example
--     amira.sassi@courriel.example
--     khalil.ferchichi@courriel.example
--
-- Seuls les hachages BCrypt sont enregistrés dans la base.
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS waitless_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE waitless_ai;

-- =====================================================================
-- TABLES (structure générée par Hibernate à partir des entités)
-- =====================================================================
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `documents_requis`;
CREATE TABLE `documents_requis` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `cachet_requis` bit(1) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `nom` varchar(150) NOT NULL,
  `obligatoire` bit(1) NOT NULL,
  `signature_requise` bit(1) NOT NULL,
  `procedure_id` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKb8oib4qadiqpqo271ga7v7hqk` (`procedure_id`),
  CONSTRAINT `FKb8oib4qadiqpqo271ga7v7hqk` FOREIGN KEY (`procedure_id`) REFERENCES `procedures` (`id_procedure`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `etapes_parcours`;
CREATE TABLE `etapes_parcours` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `heure_appel` datetime(6) DEFAULT NULL,
  `heure_debut` datetime(6) DEFAULT NULL,
  `heure_entree` datetime(6) NOT NULL,
  `heure_fin` datetime(6) DEFAULT NULL,
  `ordre` int(11) NOT NULL,
  `prioritaire` bit(1) NOT NULL,
  `statut` varchar(30) NOT NULL,
  `agent_id` bigint(20) DEFAULT NULL,
  `etape_procedure_id` int(11) DEFAULT NULL,
  `guichet_id` int(11) DEFAULT NULL,
  `ticket_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_etape_ordre` (`ticket_id`,`ordre`),
  KEY `idx_etape_file` (`guichet_id`,`statut`,`prioritaire`,`heure_entree`),
  KEY `FKslc4q7w04klowkj2nyvdtvu0x` (`agent_id`),
  KEY `FKsnw9wad9240lrp13e5del9an3` (`etape_procedure_id`),
  CONSTRAINT `FK2gpmdtoc1sxqp4tdv8wa9x6tq` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`),
  CONSTRAINT `FKrg85bxdcs759tw4soth1et8p6` FOREIGN KEY (`guichet_id`) REFERENCES `guichets` (`id_guichet`),
  CONSTRAINT `FKslc4q7w04klowkj2nyvdtvu0x` FOREIGN KEY (`agent_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `FKsnw9wad9240lrp13e5del9an3` FOREIGN KEY (`etape_procedure_id`) REFERENCES `etapes_procedure` (`id_etape`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `etapes_procedure`;
CREATE TABLE `etapes_procedure` (
  `id_etape` int(11) NOT NULL AUTO_INCREMENT,
  `duree_estimee` int(11) DEFAULT NULL,
  `libelle` varchar(255) DEFAULT NULL,
  `ordre` int(11) DEFAULT NULL,
  `guichet_id` int(11) DEFAULT NULL,
  `procedure_id` int(11) NOT NULL,
  PRIMARY KEY (`id_etape`),
  KEY `FKm9rgfg6xug9p4ejuqngulvthw` (`guichet_id`),
  KEY `FK56074jpqp0yixmhasomc2rk2v` (`procedure_id`),
  CONSTRAINT `FK56074jpqp0yixmhasomc2rk2v` FOREIGN KEY (`procedure_id`) REFERENCES `procedures` (`id_procedure`),
  CONSTRAINT `FKm9rgfg6xug9p4ejuqngulvthw` FOREIGN KEY (`guichet_id`) REFERENCES `guichets` (`id_guichet`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `guichet_services`;
CREATE TABLE `guichet_services` (
  `guichet_id` int(11) NOT NULL,
  `service_id` varchar(255) NOT NULL,
  PRIMARY KEY (`guichet_id`,`service_id`),
  KEY `FK2sopehm7jr9c7bnhx1wuisgv8` (`service_id`),
  CONSTRAINT `FK2sopehm7jr9c7bnhx1wuisgv8` FOREIGN KEY (`service_id`) REFERENCES `services` (`id_service`),
  CONSTRAINT `FKrrct1m92so6lci1o8n1qc1f1r` FOREIGN KEY (`guichet_id`) REFERENCES `guichets` (`id_guichet`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `guichets`;
CREATE TABLE `guichets` (
  `id_guichet` int(11) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `numero` varchar(255) DEFAULT NULL,
  `statut` varchar(30) DEFAULT NULL,
  `agent_id` bigint(20) DEFAULT NULL,
  `organisation_id` int(11) NOT NULL,
  PRIMARY KEY (`id_guichet`),
  UNIQUE KEY `UKgnxtmibas2wvn0d3ulf2bq6eo` (`agent_id`),
  KEY `FKidrqxdo79yi7jx1h2hyfl5d5r` (`organisation_id`),
  CONSTRAINT `FKidrqxdo79yi7jx1h2hyfl5d5r` FOREIGN KEY (`organisation_id`) REFERENCES `organisations` (`id_organisation`),
  CONSTRAINT `FKnvew3cigacsjj3g0ayhf17nre` FOREIGN KEY (`agent_id`) REFERENCES `utilisateurs` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `horaires_travail`;
CREATE TABLE `horaires_travail` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `heure_debut` time DEFAULT NULL,
  `heure_fin` time DEFAULT NULL,
  `jour` varchar(255) DEFAULT NULL,
  `service_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKe255pe63ixcdlqtxwapstqnp3` (`service_id`),
  CONSTRAINT `FKe255pe63ixcdlqtxwapstqnp3` FOREIGN KEY (`service_id`) REFERENCES `services` (`id_service`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `notifications`;
CREATE TABLE `notifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_creation` datetime(6) NOT NULL,
  `lue` bit(1) NOT NULL,
  `message` varchar(1000) NOT NULL,
  `titre` varchar(150) NOT NULL,
  `type` varchar(40) NOT NULL,
  `destinataire_id` bigint(20) NOT NULL,
  `ticket_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_notification_destinataire` (`destinataire_id`,`lue`,`date_creation`),
  KEY `FKj3w62kxgc4ictrm6jxaroc28u` (`ticket_id`),
  CONSTRAINT `FKcb698onmh4p6jeh7eplp9vv02` FOREIGN KEY (`destinataire_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `FKj3w62kxgc4ictrm6jxaroc28u` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `organisations`;
CREATE TABLE `organisations` (
  `id_organisation` int(11) NOT NULL AUTO_INCREMENT,
  `adresse` varchar(255) DEFAULT NULL,
  `nom` varchar(255) NOT NULL,
  `telephone` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_organisation`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `procedures`;
CREATE TABLE `procedures` (
  `id_procedure` int(11) NOT NULL AUTO_INCREMENT,
  `actif` tinyint(1) NOT NULL DEFAULT 1,
  `description` varchar(255) DEFAULT NULL,
  `duree_estimee` int(11) DEFAULT NULL,
  `mots_cles` varchar(500) DEFAULT NULL,
  `nom` varchar(255) NOT NULL,
  `service_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_procedure`),
  KEY `FK4cd03rjt9eig1b5wvtogdiegb` (`service_id`),
  CONSTRAINT `FK4cd03rjt9eig1b5wvtogdiegb` FOREIGN KEY (`service_id`) REFERENCES `services` (`id_service`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `rendez_vous`;
CREATE TABLE `rendez_vous` (
  `id_rdv` int(11) NOT NULL AUTO_INCREMENT,
  `date_rendez_vous` date DEFAULT NULL,
  `heure_debut` time DEFAULT NULL,
  `heure_fin` time DEFAULT NULL,
  `statut` varchar(30) DEFAULT NULL,
  `procedure_id` int(11) DEFAULT NULL,
  `service_id` varchar(255) DEFAULT NULL,
  `utilisateur_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id_rdv`),
  KEY `FK2y36ub22l6u9yosu9q96oplll` (`procedure_id`),
  KEY `FKk5ha7ussqtqfnyouapj6d497g` (`service_id`),
  KEY `FK6idqi7rutlkpampmn8cbkgi1a` (`utilisateur_id`),
  CONSTRAINT `FK2y36ub22l6u9yosu9q96oplll` FOREIGN KEY (`procedure_id`) REFERENCES `procedures` (`id_procedure`),
  CONSTRAINT `FK6idqi7rutlkpampmn8cbkgi1a` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `FKk5ha7ussqtqfnyouapj6d497g` FOREIGN KEY (`service_id`) REFERENCES `services` (`id_service`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `services`;
CREATE TABLE `services` (
  `id_service` varchar(255) NOT NULL,
  `actif` bit(1) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `duree_moyenne_minutes` int(11) DEFAULT NULL,
  `nom_service` varchar(255) NOT NULL,
  `priorite` int(11) DEFAULT NULL,
  `organisation_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id_service`),
  KEY `FK7gcgelai1h1l121sgm7ts027d` (`organisation_id`),
  CONSTRAINT `FK7gcgelai1h1l121sgm7ts027d` FOREIGN KEY (`organisation_id`) REFERENCES `organisations` (`id_organisation`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `tickets`;
CREATE TABLE `tickets` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `heure_appel` datetime(6) DEFAULT NULL,
  `heure_creation` datetime(6) DEFAULT NULL,
  `heure_fin` datetime(6) DEFAULT NULL,
  `numero` varchar(20) NOT NULL,
  `statut` varchar(30) NOT NULL,
  `temps_attente_estimee` int(11) DEFAULT NULL,
  `version` bigint(20) NOT NULL,
  `etape_courante_id` bigint(20) DEFAULT NULL,
  `guichet_id` int(11) DEFAULT NULL,
  `procedure_id` int(11) DEFAULT NULL,
  `service_id` varchar(255) NOT NULL,
  `utilisateur_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ticket_numero` (`numero`),
  KEY `idx_ticket_file` (`service_id`,`statut`,`heure_creation`),
  KEY `idx_ticket_guichet` (`guichet_id`,`statut`),
  KEY `FKew4ky29tfplp8rt0psukrkn2x` (`etape_courante_id`),
  KEY `FKdapy25966of7hq1ymyyh9ha14` (`procedure_id`),
  KEY `FKgcgbgas33f4982fdor7adv6k0` (`utilisateur_id`),
  CONSTRAINT `FK91k7ekjbcyie6wh4cgo6wtdfn` FOREIGN KEY (`service_id`) REFERENCES `services` (`id_service`),
  CONSTRAINT `FKdapy25966of7hq1ymyyh9ha14` FOREIGN KEY (`procedure_id`) REFERENCES `procedures` (`id_procedure`),
  CONSTRAINT `FKew4ky29tfplp8rt0psukrkn2x` FOREIGN KEY (`etape_courante_id`) REFERENCES `etapes_parcours` (`id`),
  CONSTRAINT `FKgcgbgas33f4982fdor7adv6k0` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `FKvu4a747c3mj4jhjlox0uaa35` FOREIGN KEY (`guichet_id`) REFERENCES `guichets` (`id_guichet`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `transferts_guichet`;
CREATE TABLE `transferts_guichet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_transfert` datetime(6) NOT NULL,
  `motif` varchar(500) DEFAULT NULL,
  `obligatoire` bit(1) NOT NULL,
  `agent_id` bigint(20) NOT NULL,
  `guichet_destination_id` int(11) NOT NULL,
  `guichet_origine_id` int(11) NOT NULL,
  `ticket_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_transfert_origine` (`guichet_origine_id`,`date_transfert`),
  KEY `idx_transfert_destination` (`guichet_destination_id`,`date_transfert`),
  KEY `FKc6m8uo6omk9ddw2hbiedr7wdy` (`agent_id`),
  KEY `FKfd3gm2ell6fhhkgy0c6oeo95u` (`ticket_id`),
  CONSTRAINT `FKc6m8uo6omk9ddw2hbiedr7wdy` FOREIGN KEY (`agent_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `FKfd3gm2ell6fhhkgy0c6oeo95u` FOREIGN KEY (`ticket_id`) REFERENCES `tickets` (`id`),
  CONSTRAINT `FKh87p1ctm0gjauh0uw592pqr83` FOREIGN KEY (`guichet_destination_id`) REFERENCES `guichets` (`id_guichet`),
  CONSTRAINT `FKiv51a2pjd8kb2vnvw664aywx6` FOREIGN KEY (`guichet_origine_id`) REFERENCES `guichets` (`id_guichet`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DROP TABLE IF EXISTS `utilisateurs`;
CREATE TABLE `utilisateurs` (
  `type_utilisateur` varchar(31) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` tinyint(1) NOT NULL DEFAULT 1,
  `email` varchar(255) NOT NULL,
  `mot_de_passe` varchar(255) NOT NULL,
  `nom_complet` varchar(255) NOT NULL,
  `matricule` varchar(255) DEFAULT NULL,
  `telephone` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6ldvumu3hqvnmmxy1b6lsxwqy` (`email`),
  CONSTRAINT `CONSTRAINT_1` CHECK (`type_utilisateur` in ('ADMIN','AGENT','CITOYEN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
-- DONNÉES
-- =====================================================================
-- Le backend enregistre les dates-heures en UTC (serverTimezone=UTC dans l'URL JDBC)
SET @maintenant = UTC_TIMESTAMP(6);
SET @decalage = TIMESTAMPDIFF(MINUTE, UTC_TIMESTAMP(), NOW());

-- 5 jours ouvrés précédents (p1 = le plus récent) et 5 suivants (f1 = le prochain)
SET @p1 = CURDATE() - INTERVAL (CASE WEEKDAY(CURDATE()) WHEN 0 THEN 3 WHEN 6 THEN 2 ELSE 1 END) DAY;
SET @f1 = CURDATE() + INTERVAL (CASE WEEKDAY(CURDATE()) WHEN 4 THEN 3 WHEN 5 THEN 2 ELSE 1 END) DAY;
SET @p2 = @p1 - INTERVAL (CASE WEEKDAY(@p1) WHEN 0 THEN 3 ELSE 1 END) DAY;
SET @p3 = @p2 - INTERVAL (CASE WEEKDAY(@p2) WHEN 0 THEN 3 ELSE 1 END) DAY;
SET @p4 = @p3 - INTERVAL (CASE WEEKDAY(@p3) WHEN 0 THEN 3 ELSE 1 END) DAY;
SET @p5 = @p4 - INTERVAL (CASE WEEKDAY(@p4) WHEN 0 THEN 3 ELSE 1 END) DAY;
SET @f2 = @f1 + INTERVAL (CASE WEEKDAY(@f1) WHEN 4 THEN 3 ELSE 1 END) DAY;
SET @f3 = @f2 + INTERVAL (CASE WEEKDAY(@f2) WHEN 4 THEN 3 ELSE 1 END) DAY;
SET @f4 = @f3 + INTERVAL (CASE WEEKDAY(@f3) WHEN 4 THEN 3 ELSE 1 END) DAY;
SET @f5 = @f4 + INTERVAL (CASE WEEKDAY(@f4) WHEN 4 THEN 3 ELSE 1 END) DAY;
-- Minuit (heure de Tunis) de chaque jour passé, exprimé en UTC
SET @j1 = CAST(@p1 AS DATETIME) - INTERVAL @decalage MINUTE;
SET @j2 = CAST(@p2 AS DATETIME) - INTERVAL @decalage MINUTE;
SET @j3 = CAST(@p3 AS DATETIME) - INTERVAL @decalage MINUTE;
SET @j4 = CAST(@p4 AS DATETIME) - INTERVAL @decalage MINUTE;
SET @j5 = CAST(@p5 AS DATETIME) - INTERVAL @decalage MINUTE;

-- ---------- Organisation ----------
INSERT INTO organisations (id_organisation, nom, adresse, telephone) VALUES
(1, 'Service des Mines – Tunis', 'Rue 8601, Zone industrielle La Charguia I, 2035 Tunis-Carthage', '+216 71 000 400');

-- ---------- Services ----------
INSERT INTO services (id_service, nom_service, description, duree_moyenne_minutes, priorite, actif, organisation_id) VALUES
('SRV-IMMAT', 'Immatriculation (carte grise)', 'Première immatriculation d’un véhicule neuf ou importé', 15, 1, 1, 1),
('SRV-MUTATION', 'Mutation de propriété', 'Changement de propriétaire après vente, don ou héritage', 12, 2, 1, 1),
('SRV-DUPLICATA', 'Duplicata de carte grise', 'Carte grise perdue, volée ou détériorée', 8, 3, 1, 1),
('SRV-PERMIS', 'Permis de conduire', 'Renouvellement et duplicata du permis de conduire', 10, 4, 1, 1),
('SRV-VISITE', 'Visite technique', 'Contrôle technique périodique des véhicules', 25, 5, 1, 1);

-- ---------- Comptes : une seule table pour les trois rôles (héritage SINGLE_TABLE) ----------
INSERT INTO utilisateurs (type_utilisateur, id, nom_complet, email, mot_de_passe, actif, matricule, telephone) VALUES
('ADMIN', 1, 'Hichem Trabelsi', 'hichem.trabelsi@mines-tunis.example', '$2a$10$BK0Kv.zw1iPrBKsXIwRBIeapCM21hrB9R0DrZ6UT/9cKtklzr0Nci', 1, NULL, NULL),
('AGENT', 2, 'Sonia Ben Amor', 'sonia.benamor@mines-tunis.example', '$2a$10$2lMmOGEguHr/sAtuXKPqdOEfjyGEXlHKBf/CADqRtutJkBw03kfvW', 1, 'MT-0142', NULL),
('AGENT', 3, 'Walid Gharbi', 'walid.gharbi@mines-tunis.example', '$2a$10$p7MAlnr70Glz1F0eR5lBveWdXUWOVf6IWbXJZfjCw1VDwwbmx9SIW', 1, 'MT-0187', NULL),
('AGENT', 4, 'Nadia Jlassi', 'nadia.jlassi@mines-tunis.example', '$2a$10$MM/tOQjdQOh5OJ5MhrJlt.SrdBYfmifXMY7USxHNlS0i2xxrygBFO', 1, 'MT-0203', NULL),
('AGENT', 5, 'Mehdi Chaabane', 'mehdi.chaabane@mines-tunis.example', '$2a$10$iGMIgOiAM6v1.6461I3MneDk7P/H0wq.cyx/czOqmyng2Q8Hp1kzy', 1, 'MT-0219', NULL),
('AGENT', 6, 'Rim Mansouri', 'rim.mansouri@mines-tunis.example', '$2a$10$UfYluJlRjt7iPrbI9q3nzuQuj8OGT95/t2oRSZfHounzNUcWMHSPq', 1, 'MT-0256', NULL),
('CITOYEN', 7, 'Yasmine Ben Salah', 'yasmine.bensalah@courriel.example', '$2a$10$UPnabZrgT6dzIllnezcvau8EnbAaufZTy4ofcjEy31nlkhccvW0C6', 1, NULL, '+216 22 415 308'),
('CITOYEN', 8, 'Ahmed Khelifi', 'ahmed.khelifi@courriel.example', '$2a$10$ye9yBNYGneGcsYcTVQytZuBQNcKfLfRM9m2DW.Z.cgexdxrCBbMBq', 1, NULL, '+216 98 204 517'),
('CITOYEN', 9, 'Mariem Bouazizi', 'mariem.bouazizi@courriel.example', '$2a$10$dDkLioMlHiFRnuja.8Y/jugJifKbc3ql2wH7xcFV.khLKF9hMRk/S', 1, NULL, '+216 55 731 946'),
('CITOYEN', 10, 'Sami Dridi', 'sami.dridi@courriel.example', '$2a$10$Tbcb0qUmexFp10tUjbF8fOrvGgQWIOY0IayQZtv50U3ppTBWLFII6', 1, NULL, '+216 29 648 153'),
('CITOYEN', 11, 'Ines Hamdi', 'ines.hamdi@courriel.example', '$2a$10$DrZkpAzTAZil/.w.dg/yYeYmvjvGMUgxthMPfZTQSgw7rrPYDtZGa', 1, NULL, '+216 50 387 624'),
('CITOYEN', 12, 'Oussama Mejri', 'oussama.mejri@courriel.example', '$2a$10$MXfmmsA/hIqpB8nFUKssq.27Lcgi/XlPvL350PDhIpbgpW9I0A.2y', 1, NULL, '+216 93 852 071'),
('CITOYEN', 13, 'Salma Ayari', 'salma.ayari@courriel.example', '$2a$10$VGkQSa7QFMir3KxlRL0WOOLhGhwsdR2ept1InshyT.my91bAxIQ.6', 1, NULL, '+216 24 560 839'),
('CITOYEN', 14, 'Fares Zouari', 'fares.zouari@courriel.example', '$2a$10$gd67t3yToie4tKTHo89UNON1.giXzfBRYXKrf.roudWtP.bEfw2Oy', 1, NULL, '+216 97 126 485'),
('CITOYEN', 15, 'Amira Sassi', 'amira.sassi@courriel.example', '$2a$10$J49vF6z/paR3dUGjKlXOKeyw.PVPyo0OheoeKUfaIKLPI0EHUnRXG', 1, NULL, '+216 52 903 217'),
('CITOYEN', 16, 'Khalil Ferchichi', 'khalil.ferchichi@courriel.example', '$2a$10$G3.MwA2VVxJPRtEk8OZ2U.upw7MO3vqAaJ/.tHESfowXSy/AMRfdq', 1, NULL, '+216 26 074 592');

-- ---------- Guichets : le guichet n est tenu par l’agent d’identifiant n + 1 ----------
INSERT INTO guichets (id_guichet, numero, statut, actif, agent_id, organisation_id) VALUES
(1, '1', 'OPEN', 1, 2, 1),
(2, '2', 'OPEN', 1, 3, 1),
(3, '3', 'OPEN', 1, 4, 1),
(4, '4', 'OPEN', 1, 5, 1),
(5, '5', 'OPEN', 1, 6, 1);

-- ---------- Services traités par chaque guichet ----------
INSERT INTO guichet_services (guichet_id, service_id) VALUES
(1, 'SRV-IMMAT'),
(1, 'SRV-MUTATION'),
(2, 'SRV-MUTATION'),
(2, 'SRV-DUPLICATA'),
(3, 'SRV-PERMIS'),
(4, 'SRV-VISITE'),
(5, 'SRV-IMMAT'),
(5, 'SRV-DUPLICATA');

-- ---------- Démarches ----------
INSERT INTO procedures (id_procedure, nom, description, duree_estimee, actif, service_id, mots_cles) VALUES
(1, 'Immatriculation d’un véhicule neuf', 'Obtenir la carte grise d’un véhicule neuf ou importé.', 30, 1, 'SRV-IMMAT', 'immatriculer immatriculation voiture neuve achat concessionnaire importation plaque'),
(2, 'Mutation de propriété', 'Mettre la carte grise au nom du nouveau propriétaire.', 25, 1, 'SRV-MUTATION', 'mutation vente vendre vendu achat acheté voiture occasion'),
(3, 'Duplicata de carte grise', 'Remplacer une carte grise perdue, volée ou détériorée.', 15, 1, 'SRV-DUPLICATA', 'renouveler renouvellement refaire carte grise perdu perte vol abîmée déchirée duplicata'),
(4, 'Renouvellement du permis de conduire', 'Renouveler un permis arrivé à expiration.', 15, 1, 'SRV-PERMIS', 'renouveler permis expiré périmé fin validité prolonger'),
(5, 'Duplicata du permis de conduire', 'Remplacer un permis perdu ou volé.', 12, 1, 'SRV-PERMIS', 'refaire permis perdu perte vol volé duplicata'),
(6, 'Visite technique périodique', 'Contrôle obligatoire du véhicule.', 30, 1, 'SRV-VISITE', 'visite technique contrôle voiture vignette vérification freins');

-- ---------- Étapes de chaque démarche, avec le guichet concerné ----------
INSERT INTO etapes_procedure (id_etape, procedure_id, ordre, libelle, duree_estimee, guichet_id) VALUES
(1, 1, 1, 'Dépôt et vérification du dossier', 10, 1),
(2, 1, 2, 'Paiement et validation', 10, 5),
(3, 1, 3, 'Remise de la carte grise', 10, 1),
(4, 2, 1, 'Vérification du contrat de vente', 12, 1),
(5, 2, 2, 'Contrôle du dossier et validation', 13, 2),
(6, 3, 1, 'Enregistrement de la déclaration', 8, 2),
(7, 3, 2, 'Paiement et édition du duplicata', 7, 5),
(8, 4, 1, 'Dépôt du dossier et contrôle', 10, 3),
(9, 4, 2, 'Remise du récépissé', 5, 3),
(10, 5, 1, 'Dépôt de la demande', 12, 3),
(11, 6, 1, 'Enregistrement et paiement', 5, 4),
(12, 6, 2, 'Contrôle du véhicule et certificat', 25, 4);

-- ---------- Documents requis ----------
INSERT INTO documents_requis (id, procedure_id, nom, description, obligatoire, signature_requise, cachet_requis) VALUES
(1, 1, 'Carte d’identité nationale (CIN)', 'Original et copie', 1, 0, 0),
(2, 1, 'Facture d’achat', 'Facture du concessionnaire ou déclaration en douane', 1, 0, 1),
(3, 1, 'Certificat de conformité', 'Délivré par le concessionnaire agréé', 1, 0, 1),
(4, 1, 'Demande d’immatriculation', 'Imprimé rempli et signé', 1, 1, 0),
(5, 1, 'Quittance de paiement', 'Droits d’immatriculation, payés à la recette des finances', 1, 0, 1),
(6, 1, 'Attestation d’assurance', 'En cours de validité', 1, 0, 1),
(7, 2, 'CIN du vendeur et de l’acheteur', 'Copies', 1, 0, 0),
(8, 2, 'Contrat de vente légalisé', 'Signatures légalisées à la municipalité', 1, 1, 1),
(9, 2, 'Carte grise d’origine', 'Barrée et signée par le vendeur', 1, 1, 0),
(10, 2, 'Certificat de visite technique', 'En cours de validité', 1, 0, 1),
(11, 2, 'Demande de mutation', 'Imprimé rempli et signé', 1, 1, 0),
(12, 2, 'Quittance de paiement', 'Droits de mutation, payés à la recette des finances', 1, 0, 1),
(13, 3, 'Carte d’identité nationale (CIN)', 'Original et copie', 1, 0, 0),
(14, 3, 'Déclaration de perte ou de vol', 'Délivrée par le poste de police ou la garde nationale', 1, 0, 1),
(15, 3, 'Demande de duplicata', 'Imprimé rempli et signé', 1, 1, 0),
(16, 3, 'Quittance de paiement', 'Droits de duplicata, payés à la recette des finances', 1, 0, 1),
(17, 3, 'Attestation d’assurance', 'En cours de validité', 1, 0, 1),
(18, 4, 'Carte d’identité nationale (CIN)', 'Original et copie', 1, 0, 0),
(19, 4, 'Ancien permis de conduire', 'Original', 1, 0, 0),
(20, 4, 'Certificat médical', 'Établi depuis moins de 3 mois', 1, 1, 1),
(21, 4, 'Deux photos d’identité', 'Récentes, sur fond blanc', 1, 0, 0),
(22, 4, 'Quittance de paiement', 'Droits de renouvellement, payés à la recette des finances', 1, 0, 1),
(23, 5, 'Carte d’identité nationale (CIN)', 'Original et copie', 1, 0, 0),
(24, 5, 'Déclaration de perte ou de vol', 'Délivrée par le poste de police ou la garde nationale', 1, 0, 1),
(25, 5, 'Deux photos d’identité', 'Récentes, sur fond blanc', 1, 0, 0),
(26, 5, 'Quittance de paiement', 'Droits de duplicata, payés à la recette des finances', 1, 0, 1),
(27, 6, 'Carte d’identité nationale (CIN)', 'Original et copie', 1, 0, 0),
(28, 6, 'Carte grise', 'Original', 1, 0, 0),
(29, 6, 'Attestation d’assurance', 'En cours de validité', 1, 0, 1),
(30, 6, 'Quittance de paiement', 'Droits de visite, payés à la recette des finances', 1, 0, 1),
(31, 6, 'Certificat de la visite précédente', 'S’il existe', 0, 0, 0);

-- ---------- Horaires : lundi à vendredi, avec la pause de midi ----------
INSERT INTO horaires_travail (service_id, jour, heure_debut, heure_fin) VALUES
('SRV-IMMAT', 'MONDAY', '08:00:00', '12:30:00'),
('SRV-IMMAT', 'MONDAY', '13:30:00', '17:00:00'),
('SRV-IMMAT', 'TUESDAY', '08:00:00', '12:30:00'),
('SRV-IMMAT', 'TUESDAY', '13:30:00', '17:00:00'),
('SRV-IMMAT', 'WEDNESDAY', '08:00:00', '12:30:00'),
('SRV-IMMAT', 'WEDNESDAY', '13:30:00', '17:00:00'),
('SRV-IMMAT', 'THURSDAY', '08:00:00', '12:30:00'),
('SRV-IMMAT', 'THURSDAY', '13:30:00', '17:00:00'),
('SRV-IMMAT', 'FRIDAY', '08:00:00', '12:00:00'),
('SRV-IMMAT', 'FRIDAY', '14:00:00', '16:30:00'),
('SRV-MUTATION', 'MONDAY', '08:00:00', '12:30:00'),
('SRV-MUTATION', 'MONDAY', '13:30:00', '17:00:00'),
('SRV-MUTATION', 'TUESDAY', '08:00:00', '12:30:00'),
('SRV-MUTATION', 'TUESDAY', '13:30:00', '17:00:00'),
('SRV-MUTATION', 'WEDNESDAY', '08:00:00', '12:30:00'),
('SRV-MUTATION', 'WEDNESDAY', '13:30:00', '17:00:00'),
('SRV-MUTATION', 'THURSDAY', '08:00:00', '12:30:00'),
('SRV-MUTATION', 'THURSDAY', '13:30:00', '17:00:00'),
('SRV-MUTATION', 'FRIDAY', '08:00:00', '12:00:00'),
('SRV-MUTATION', 'FRIDAY', '14:00:00', '16:30:00'),
('SRV-DUPLICATA', 'MONDAY', '08:00:00', '12:30:00'),
('SRV-DUPLICATA', 'MONDAY', '13:30:00', '17:00:00'),
('SRV-DUPLICATA', 'TUESDAY', '08:00:00', '12:30:00'),
('SRV-DUPLICATA', 'TUESDAY', '13:30:00', '17:00:00'),
('SRV-DUPLICATA', 'WEDNESDAY', '08:00:00', '12:30:00'),
('SRV-DUPLICATA', 'WEDNESDAY', '13:30:00', '17:00:00'),
('SRV-DUPLICATA', 'THURSDAY', '08:00:00', '12:30:00'),
('SRV-DUPLICATA', 'THURSDAY', '13:30:00', '17:00:00'),
('SRV-DUPLICATA', 'FRIDAY', '08:00:00', '12:00:00'),
('SRV-DUPLICATA', 'FRIDAY', '14:00:00', '16:30:00'),
('SRV-PERMIS', 'MONDAY', '08:00:00', '12:30:00'),
('SRV-PERMIS', 'MONDAY', '13:30:00', '17:00:00'),
('SRV-PERMIS', 'TUESDAY', '08:00:00', '12:30:00'),
('SRV-PERMIS', 'TUESDAY', '13:30:00', '17:00:00'),
('SRV-PERMIS', 'WEDNESDAY', '08:00:00', '12:30:00'),
('SRV-PERMIS', 'WEDNESDAY', '13:30:00', '17:00:00'),
('SRV-PERMIS', 'THURSDAY', '08:00:00', '12:30:00'),
('SRV-PERMIS', 'THURSDAY', '13:30:00', '17:00:00'),
('SRV-PERMIS', 'FRIDAY', '08:00:00', '12:00:00'),
('SRV-PERMIS', 'FRIDAY', '14:00:00', '16:30:00'),
('SRV-VISITE', 'MONDAY', '08:00:00', '12:30:00'),
('SRV-VISITE', 'MONDAY', '13:30:00', '17:00:00'),
('SRV-VISITE', 'TUESDAY', '08:00:00', '12:30:00'),
('SRV-VISITE', 'TUESDAY', '13:30:00', '17:00:00'),
('SRV-VISITE', 'WEDNESDAY', '08:00:00', '12:30:00'),
('SRV-VISITE', 'WEDNESDAY', '13:30:00', '17:00:00'),
('SRV-VISITE', 'THURSDAY', '08:00:00', '12:30:00'),
('SRV-VISITE', 'THURSDAY', '13:30:00', '17:00:00'),
('SRV-VISITE', 'FRIDAY', '08:00:00', '12:00:00'),
('SRV-VISITE', 'FRIDAY', '14:00:00', '16:30:00');

-- ---------- Tickets : 5 jours d’historique puis la journée en cours ----------
INSERT INTO tickets (id, numero, statut, version, utilisateur_id, service_id, guichet_id, heure_creation, heure_appel, heure_fin, temps_attente_estimee) VALUES
(1, 'TCK-D7A7A3CC', 'COMPLETED', 0, 12, 'SRV-DUPLICATA', 5, @j5 + INTERVAL 492 MINUTE, @j5 + INTERVAL 530 MINUTE, @j5 + INTERVAL 540 MINUTE, 8),
(2, 'TCK-49889310', 'COMPLETED', 0, 13, 'SRV-PERMIS', 3, @j5 + INTERVAL 532 MINUTE, @j5 + INTERVAL 536 MINUTE, @j5 + INTERVAL 545 MINUTE, 10),
(3, 'TCK-35D14880', 'COMPLETED', 0, 14, 'SRV-IMMAT', 1, @j5 + INTERVAL 565 MINUTE, @j5 + INTERVAL 582 MINUTE, @j5 + INTERVAL 602 MINUTE, 15),
(4, 'TCK-FFE976AB', 'COMPLETED', 0, 15, 'SRV-PERMIS', 3, @j5 + INTERVAL 616 MINUTE, @j5 + INTERVAL 634 MINUTE, @j5 + INTERVAL 648 MINUTE, 10),
(5, 'TCK-49A047DC', 'COMPLETED', 0, 16, 'SRV-VISITE', 4, @j5 + INTERVAL 655 MINUTE, @j5 + INTERVAL 660 MINUTE, @j5 + INTERVAL 687 MINUTE, 25),
(6, 'TCK-5D111A9D', 'COMPLETED', 0, 7, 'SRV-PERMIS', 3, @j5 + INTERVAL 694 MINUTE, @j5 + INTERVAL 698 MINUTE, @j5 + INTERVAL 711 MINUTE, 10),
(7, 'TCK-7F9AC098', 'COMPLETED', 0, 8, 'SRV-PERMIS', 3, @j5 + INTERVAL 727 MINUTE, @j5 + INTERVAL 737 MINUTE, @j5 + INTERVAL 753 MINUTE, 10),
(8, 'TCK-90624FE3', 'COMPLETED', 0, 9, 'SRV-IMMAT', 1, @j5 + INTERVAL 780 MINUTE, @j5 + INTERVAL 790 MINUTE, @j5 + INTERVAL 807 MINUTE, 15),
(9, 'TCK-0C83E786', 'MISSED', 0, 9, 'SRV-VISITE', 4, @j4 + INTERVAL 492 MINUTE, @j4 + INTERVAL 508 MINUTE, @j4 + INTERVAL 513 MINUTE, 25),
(10, 'TCK-E261E34A', 'MISSED', 0, 10, 'SRV-VISITE', 4, @j4 + INTERVAL 538 MINUTE, @j4 + INTERVAL 549 MINUTE, @j4 + INTERVAL 554 MINUTE, 25),
(11, 'TCK-FF8B2A6A', 'COMPLETED', 0, 11, 'SRV-MUTATION', 2, @j4 + INTERVAL 579 MINUTE, @j4 + INTERVAL 616 MINUTE, @j4 + INTERVAL 627 MINUTE, 12),
(12, 'TCK-E1CD7BE8', 'COMPLETED', 0, 12, 'SRV-DUPLICATA', 5, @j4 + INTERVAL 617 MINUTE, @j4 + INTERVAL 642 MINUTE, @j4 + INTERVAL 653 MINUTE, 8),
(13, 'TCK-B1515FFF', 'COMPLETED', 0, 13, 'SRV-VISITE', 4, @j4 + INTERVAL 660 MINUTE, @j4 + INTERVAL 669 MINUTE, @j4 + INTERVAL 696 MINUTE, 25),
(14, 'TCK-D4D6D278', 'COMPLETED', 0, 14, 'SRV-PERMIS', 3, @j4 + INTERVAL 700 MINUTE, @j4 + INTERVAL 716 MINUTE, @j4 + INTERVAL 724 MINUTE, 10),
(15, 'TCK-C8FB4456', 'COMPLETED', 0, 15, 'SRV-DUPLICATA', 2, @j4 + INTERVAL 739 MINUTE, @j4 + INTERVAL 757 MINUTE, @j4 + INTERVAL 770 MINUTE, 8),
(16, 'TCK-D7AA2208', 'COMPLETED', 0, 16, 'SRV-VISITE', 4, @j4 + INTERVAL 779 MINUTE, @j4 + INTERVAL 797 MINUTE, @j4 + INTERVAL 826 MINUTE, 25),
(17, 'TCK-31D06D9C', 'COMPLETED', 0, 7, 'SRV-PERMIS', 3, @j4 + INTERVAL 813 MINUTE, @j4 + INTERVAL 831 MINUTE, @j4 + INTERVAL 840 MINUTE, 10),
(18, 'TCK-000E05D0', 'CANCELLED', 0, 16, 'SRV-PERMIS', NULL, @j3 + INTERVAL 499 MINUTE, NULL, NULL, 10),
(19, 'TCK-0B6EC6F3', 'MISSED', 0, 7, 'SRV-PERMIS', 3, @j3 + INTERVAL 531 MINUTE, @j3 + INTERVAL 538 MINUTE, @j3 + INTERVAL 543 MINUTE, 10),
(20, 'TCK-AA220078', 'CANCELLED', 0, 8, 'SRV-VISITE', NULL, @j3 + INTERVAL 576 MINUTE, NULL, NULL, 25),
(21, 'TCK-F551ABFD', 'COMPLETED', 0, 9, 'SRV-VISITE', 4, @j3 + INTERVAL 609 MINUTE, @j3 + INTERVAL 621 MINUTE, @j3 + INTERVAL 646 MINUTE, 25),
(22, 'TCK-C88F63D6', 'COMPLETED', 0, 10, 'SRV-VISITE', 4, @j3 + INTERVAL 647 MINUTE, @j3 + INTERVAL 657 MINUTE, @j3 + INTERVAL 682 MINUTE, 25),
(23, 'TCK-CE918208', 'COMPLETED', 0, 11, 'SRV-VISITE', 4, @j3 + INTERVAL 698 MINUTE, @j3 + INTERVAL 708 MINUTE, @j3 + INTERVAL 739 MINUTE, 25),
(24, 'TCK-0D26EFA0', 'COMPLETED', 0, 12, 'SRV-MUTATION', 2, @j3 + INTERVAL 725 MINUTE, @j3 + INTERVAL 730 MINUTE, @j3 + INTERVAL 741 MINUTE, 12),
(25, 'TCK-733C6676', 'COMPLETED', 0, 13, 'SRV-DUPLICATA', 2, @j3 + INTERVAL 765 MINUTE, @j3 + INTERVAL 769 MINUTE, @j3 + INTERVAL 780 MINUTE, 8),
(26, 'TCK-6F00E7C4', 'COMPLETED', 0, 14, 'SRV-DUPLICATA', 5, @j3 + INTERVAL 820 MINUTE, @j3 + INTERVAL 845 MINUTE, @j3 + INTERVAL 852 MINUTE, 8),
(27, 'TCK-8C1F6387', 'COMPLETED', 0, 15, 'SRV-VISITE', 4, @j3 + INTERVAL 859 MINUTE, @j3 + INTERVAL 872 MINUTE, @j3 + INTERVAL 896 MINUTE, 25),
(28, 'TCK-7BDCFD55', 'COMPLETED', 0, 13, 'SRV-IMMAT', 5, @j2 + INTERVAL 490 MINUTE, @j2 + INTERVAL 514 MINUTE, @j2 + INTERVAL 521 MINUTE, 15),
(29, 'TCK-45D6AC42', 'COMPLETED', 0, 14, 'SRV-IMMAT', 5, @j2 + INTERVAL 531 MINUTE, @j2 + INTERVAL 565 MINUTE, @j2 + INTERVAL 574 MINUTE, 15),
(30, 'TCK-2CB8CEFC', 'COMPLETED', 0, 15, 'SRV-PERMIS', 3, @j2 + INTERVAL 567 MINUTE, @j2 + INTERVAL 577 MINUTE, @j2 + INTERVAL 590 MINUTE, 10),
(31, 'TCK-7B67CFA6', 'COMPLETED', 0, 16, 'SRV-DUPLICATA', 5, @j2 + INTERVAL 620 MINUTE, @j2 + INTERVAL 650 MINUTE, @j2 + INTERVAL 660 MINUTE, 8),
(32, 'TCK-36DE6548', 'MISSED', 0, 7, 'SRV-PERMIS', 3, @j2 + INTERVAL 653 MINUTE, @j2 + INTERVAL 670 MINUTE, @j2 + INTERVAL 675 MINUTE, 10),
(33, 'TCK-F6111CF2', 'COMPLETED', 0, 8, 'SRV-MUTATION', 2, @j2 + INTERVAL 687 MINUTE, @j2 + INTERVAL 727 MINUTE, @j2 + INTERVAL 734 MINUTE, 12),
(34, 'TCK-47CD07F7', 'COMPLETED', 0, 9, 'SRV-IMMAT', 5, @j2 + INTERVAL 730 MINUTE, @j2 + INTERVAL 766 MINUTE, @j2 + INTERVAL 777 MINUTE, 15),
(35, 'TCK-21F34390', 'COMPLETED', 0, 10, 'SRV-VISITE', 4, @j2 + INTERVAL 774 MINUTE, @j2 + INTERVAL 787 MINUTE, @j2 + INTERVAL 818 MINUTE, 25),
(36, 'TCK-B8EC796E', 'COMPLETED', 0, 11, 'SRV-IMMAT', 1, @j2 + INTERVAL 808 MINUTE, @j2 + INTERVAL 818 MINUTE, @j2 + INTERVAL 831 MINUTE, 15),
(37, 'TCK-2950E9AE', 'COMPLETED', 0, 10, 'SRV-IMMAT', 1, @j1 + INTERVAL 493 MINUTE, @j1 + INTERVAL 506 MINUTE, @j1 + INTERVAL 523 MINUTE, 15),
(38, 'TCK-18B0F10E', 'COMPLETED', 0, 11, 'SRV-DUPLICATA', 5, @j1 + INTERVAL 527 MINUTE, @j1 + INTERVAL 543 MINUTE, @j1 + INTERVAL 549 MINUTE, 8),
(39, 'TCK-8FA960D1', 'MISSED', 0, 12, 'SRV-MUTATION', 1, @j1 + INTERVAL 574 MINUTE, @j1 + INTERVAL 579 MINUTE, @j1 + INTERVAL 584 MINUTE, 12),
(40, 'TCK-ECBC0534', 'COMPLETED', 0, 13, 'SRV-VISITE', 4, @j1 + INTERVAL 615 MINUTE, @j1 + INTERVAL 631 MINUTE, @j1 + INTERVAL 654 MINUTE, 25),
(41, 'TCK-AFBC11C4', 'COMPLETED', 0, 14, 'SRV-PERMIS', 3, @j1 + INTERVAL 651 MINUTE, @j1 + INTERVAL 664 MINUTE, @j1 + INTERVAL 673 MINUTE, 10),
(42, 'TCK-E0DFF709', 'COMPLETED', 0, 15, 'SRV-DUPLICATA', 5, @j1 + INTERVAL 697 MINUTE, @j1 + INTERVAL 723 MINUTE, @j1 + INTERVAL 732 MINUTE, 8),
(43, 'TCK-95EA47A7', 'COMPLETED', 0, 16, 'SRV-IMMAT', 5, @j1 + INTERVAL 735 MINUTE, @j1 + INTERVAL 762 MINUTE, @j1 + INTERVAL 770 MINUTE, 15),
(44, 'TCK-FF44577C', 'CANCELLED', 0, 7, 'SRV-IMMAT', NULL, @j1 + INTERVAL 771 MINUTE, NULL, NULL, 15),
(45, 'TCK-1CD33258', 'COMPLETED', 0, 16, 'SRV-PERMIS', 3, @maintenant - INTERVAL 150 MINUTE, @maintenant - INTERVAL 141 MINUTE, @maintenant - INTERVAL 129 MINUTE, 10),
(46, 'TCK-2980F7BD', 'COMPLETED', 0, 12, 'SRV-IMMAT', 5, @maintenant - INTERVAL 140 MINUTE, @maintenant - INTERVAL 106 MINUTE, @maintenant - INTERVAL 96 MINUTE, 15),
(47, 'TCK-9E74D650', 'COMPLETED', 0, 13, 'SRV-VISITE', 4, @maintenant - INTERVAL 135 MINUTE, @maintenant - INTERVAL 122 MINUTE, @maintenant - INTERVAL 95 MINUTE, 25),
(48, 'TCK-1F684C50', 'COMPLETED', 0, 15, 'SRV-MUTATION', 2, @maintenant - INTERVAL 118 MINUTE, @maintenant - INTERVAL 104 MINUTE, @maintenant - INTERVAL 90 MINUTE, 12),
(49, 'TCK-1E47CAA6', 'COMPLETED', 0, 8, 'SRV-PERMIS', 3, @maintenant - INTERVAL 100 MINUTE, @maintenant - INTERVAL 92 MINUTE, @maintenant - INTERVAL 80 MINUTE, 10),
(50, 'TCK-098DB860', 'MISSED', 0, 14, 'SRV-DUPLICATA', 2, @maintenant - INTERVAL 85 MINUTE, @maintenant - INTERVAL 72 MINUTE, @maintenant - INTERVAL 66 MINUTE, 8),
(51, 'TCK-202CB15A', 'CANCELLED', 0, 9, 'SRV-PERMIS', NULL, @maintenant - INTERVAL 75 MINUTE, NULL, NULL, 10),
(52, 'TCK-85C80EDE', 'IN_PROGRESS', 0, 8, 'SRV-IMMAT', 1, @maintenant - INTERVAL 48 MINUTE, @maintenant - INTERVAL 9 MINUTE, NULL, 15),
(53, 'TCK-5AA26879', 'IN_PROGRESS', 0, 10, 'SRV-VISITE', 4, @maintenant - INTERVAL 52 MINUTE, @maintenant - INTERVAL 17 MINUTE, NULL, 25),
(54, 'TCK-98D1E304', 'CALLED', 0, 9, 'SRV-DUPLICATA', 2, @maintenant - INTERVAL 34 MINUTE, @maintenant - INTERVAL 2 MINUTE, NULL, 8),
(55, 'TCK-A5DC5896', 'WAITING', 0, 7, 'SRV-IMMAT', 5, @maintenant - INTERVAL 55 MINUTE, NULL, NULL, 15),
(56, 'TCK-F92AF541', 'WAITING', 0, 11, 'SRV-IMMAT', NULL, @maintenant - INTERVAL 26 MINUTE, NULL, NULL, 15),
(57, 'TCK-A7E27F8C', 'WAITING', 0, 12, 'SRV-MUTATION', NULL, @maintenant - INTERVAL 21 MINUTE, NULL, NULL, 12),
(58, 'TCK-4D5FAD71', 'WAITING', 0, 13, 'SRV-PERMIS', NULL, @maintenant - INTERVAL 18 MINUTE, NULL, NULL, 10),
(59, 'TCK-075F0E1D', 'WAITING', 0, 14, 'SRV-PERMIS', NULL, @maintenant - INTERVAL 12 MINUTE, NULL, NULL, 10),
(60, 'TCK-6CBDBB71', 'WAITING', 0, 15, 'SRV-VISITE', NULL, @maintenant - INTERVAL 7 MINUTE, NULL, NULL, 25);

-- ---------- Parcours : une ligne par passage à un guichet (guichet NULL = file du service) ----------
INSERT INTO etapes_parcours (id, ticket_id, ordre, guichet_id, agent_id, statut, prioritaire, heure_entree, heure_appel, heure_debut, heure_fin) VALUES
(1, 1, 1, 2, 3, 'COMPLETED', 0, @j5 + INTERVAL 492 MINUTE, @j5 + INTERVAL 510 MINUTE, @j5 + INTERVAL 511 MINUTE, @j5 + INTERVAL 524 MINUTE),
(2, 1, 2, 5, 6, 'COMPLETED', 1, @j5 + INTERVAL 524 MINUTE, @j5 + INTERVAL 530 MINUTE, @j5 + INTERVAL 531 MINUTE, @j5 + INTERVAL 540 MINUTE),
(3, 2, 1, 3, 4, 'COMPLETED', 0, @j5 + INTERVAL 532 MINUTE, @j5 + INTERVAL 536 MINUTE, @j5 + INTERVAL 537 MINUTE, @j5 + INTERVAL 545 MINUTE),
(4, 3, 1, 1, 2, 'COMPLETED', 0, @j5 + INTERVAL 565 MINUTE, @j5 + INTERVAL 582 MINUTE, @j5 + INTERVAL 583 MINUTE, @j5 + INTERVAL 602 MINUTE),
(5, 4, 1, 3, 4, 'COMPLETED', 0, @j5 + INTERVAL 616 MINUTE, @j5 + INTERVAL 634 MINUTE, @j5 + INTERVAL 635 MINUTE, @j5 + INTERVAL 648 MINUTE),
(6, 5, 1, 4, 5, 'COMPLETED', 0, @j5 + INTERVAL 655 MINUTE, @j5 + INTERVAL 660 MINUTE, @j5 + INTERVAL 661 MINUTE, @j5 + INTERVAL 687 MINUTE),
(7, 6, 1, 3, 4, 'COMPLETED', 0, @j5 + INTERVAL 694 MINUTE, @j5 + INTERVAL 698 MINUTE, @j5 + INTERVAL 699 MINUTE, @j5 + INTERVAL 711 MINUTE),
(8, 7, 1, 3, 4, 'COMPLETED', 0, @j5 + INTERVAL 727 MINUTE, @j5 + INTERVAL 737 MINUTE, @j5 + INTERVAL 738 MINUTE, @j5 + INTERVAL 753 MINUTE),
(9, 8, 1, 1, 2, 'COMPLETED', 0, @j5 + INTERVAL 780 MINUTE, @j5 + INTERVAL 790 MINUTE, @j5 + INTERVAL 791 MINUTE, @j5 + INTERVAL 807 MINUTE),
(10, 9, 1, 4, 5, 'MISSED', 0, @j4 + INTERVAL 492 MINUTE, @j4 + INTERVAL 508 MINUTE, NULL, @j4 + INTERVAL 513 MINUTE),
(11, 10, 1, 4, 5, 'MISSED', 0, @j4 + INTERVAL 538 MINUTE, @j4 + INTERVAL 549 MINUTE, NULL, @j4 + INTERVAL 554 MINUTE),
(12, 11, 1, 1, 2, 'COMPLETED', 0, @j4 + INTERVAL 579 MINUTE, @j4 + INTERVAL 593 MINUTE, @j4 + INTERVAL 594 MINUTE, @j4 + INTERVAL 611 MINUTE),
(13, 11, 2, 2, 3, 'COMPLETED', 1, @j4 + INTERVAL 611 MINUTE, @j4 + INTERVAL 616 MINUTE, @j4 + INTERVAL 617 MINUTE, @j4 + INTERVAL 627 MINUTE),
(14, 12, 1, 2, 3, 'COMPLETED', 0, @j4 + INTERVAL 617 MINUTE, @j4 + INTERVAL 629 MINUTE, @j4 + INTERVAL 630 MINUTE, @j4 + INTERVAL 639 MINUTE),
(15, 12, 2, 5, 6, 'COMPLETED', 1, @j4 + INTERVAL 639 MINUTE, @j4 + INTERVAL 642 MINUTE, @j4 + INTERVAL 643 MINUTE, @j4 + INTERVAL 653 MINUTE),
(16, 13, 1, 4, 5, 'COMPLETED', 0, @j4 + INTERVAL 660 MINUTE, @j4 + INTERVAL 669 MINUTE, @j4 + INTERVAL 670 MINUTE, @j4 + INTERVAL 696 MINUTE),
(17, 14, 1, 3, 4, 'COMPLETED', 0, @j4 + INTERVAL 700 MINUTE, @j4 + INTERVAL 716 MINUTE, @j4 + INTERVAL 717 MINUTE, @j4 + INTERVAL 724 MINUTE),
(18, 15, 1, 2, 3, 'COMPLETED', 0, @j4 + INTERVAL 739 MINUTE, @j4 + INTERVAL 757 MINUTE, @j4 + INTERVAL 758 MINUTE, @j4 + INTERVAL 770 MINUTE),
(19, 16, 1, 4, 5, 'COMPLETED', 0, @j4 + INTERVAL 779 MINUTE, @j4 + INTERVAL 797 MINUTE, @j4 + INTERVAL 798 MINUTE, @j4 + INTERVAL 826 MINUTE),
(20, 17, 1, 3, 4, 'COMPLETED', 0, @j4 + INTERVAL 813 MINUTE, @j4 + INTERVAL 831 MINUTE, @j4 + INTERVAL 832 MINUTE, @j4 + INTERVAL 840 MINUTE),
(21, 18, 1, NULL, NULL, 'CANCELLED', 0, @j3 + INTERVAL 499 MINUTE, NULL, NULL, @j3 + INTERVAL 508 MINUTE),
(22, 19, 1, 3, 4, 'MISSED', 0, @j3 + INTERVAL 531 MINUTE, @j3 + INTERVAL 538 MINUTE, NULL, @j3 + INTERVAL 543 MINUTE),
(23, 20, 1, NULL, NULL, 'CANCELLED', 0, @j3 + INTERVAL 576 MINUTE, NULL, NULL, @j3 + INTERVAL 585 MINUTE),
(24, 21, 1, 4, 5, 'COMPLETED', 0, @j3 + INTERVAL 609 MINUTE, @j3 + INTERVAL 621 MINUTE, @j3 + INTERVAL 622 MINUTE, @j3 + INTERVAL 646 MINUTE),
(25, 22, 1, 4, 5, 'COMPLETED', 0, @j3 + INTERVAL 647 MINUTE, @j3 + INTERVAL 657 MINUTE, @j3 + INTERVAL 658 MINUTE, @j3 + INTERVAL 682 MINUTE),
(26, 23, 1, 4, 5, 'COMPLETED', 0, @j3 + INTERVAL 698 MINUTE, @j3 + INTERVAL 708 MINUTE, @j3 + INTERVAL 709 MINUTE, @j3 + INTERVAL 739 MINUTE),
(27, 24, 1, 2, 3, 'COMPLETED', 0, @j3 + INTERVAL 725 MINUTE, @j3 + INTERVAL 730 MINUTE, @j3 + INTERVAL 731 MINUTE, @j3 + INTERVAL 741 MINUTE),
(28, 25, 1, 2, 3, 'COMPLETED', 0, @j3 + INTERVAL 765 MINUTE, @j3 + INTERVAL 769 MINUTE, @j3 + INTERVAL 770 MINUTE, @j3 + INTERVAL 780 MINUTE),
(29, 26, 1, 2, 3, 'COMPLETED', 0, @j3 + INTERVAL 820 MINUTE, @j3 + INTERVAL 831 MINUTE, @j3 + INTERVAL 832 MINUTE, @j3 + INTERVAL 839 MINUTE),
(30, 26, 2, 5, 6, 'COMPLETED', 1, @j3 + INTERVAL 839 MINUTE, @j3 + INTERVAL 845 MINUTE, @j3 + INTERVAL 846 MINUTE, @j3 + INTERVAL 852 MINUTE),
(31, 27, 1, 4, 5, 'COMPLETED', 0, @j3 + INTERVAL 859 MINUTE, @j3 + INTERVAL 872 MINUTE, @j3 + INTERVAL 873 MINUTE, @j3 + INTERVAL 896 MINUTE),
(32, 28, 1, 1, 2, 'COMPLETED', 0, @j2 + INTERVAL 490 MINUTE, @j2 + INTERVAL 494 MINUTE, @j2 + INTERVAL 495 MINUTE, @j2 + INTERVAL 507 MINUTE),
(33, 28, 2, 5, 6, 'COMPLETED', 1, @j2 + INTERVAL 507 MINUTE, @j2 + INTERVAL 514 MINUTE, @j2 + INTERVAL 515 MINUTE, @j2 + INTERVAL 521 MINUTE),
(34, 29, 1, 1, 2, 'COMPLETED', 0, @j2 + INTERVAL 531 MINUTE, @j2 + INTERVAL 547 MINUTE, @j2 + INTERVAL 548 MINUTE, @j2 + INTERVAL 562 MINUTE),
(35, 29, 2, 5, 6, 'COMPLETED', 1, @j2 + INTERVAL 562 MINUTE, @j2 + INTERVAL 565 MINUTE, @j2 + INTERVAL 566 MINUTE, @j2 + INTERVAL 574 MINUTE),
(36, 30, 1, 3, 4, 'COMPLETED', 0, @j2 + INTERVAL 567 MINUTE, @j2 + INTERVAL 577 MINUTE, @j2 + INTERVAL 578 MINUTE, @j2 + INTERVAL 590 MINUTE),
(37, 31, 1, 2, 3, 'COMPLETED', 0, @j2 + INTERVAL 620 MINUTE, @j2 + INTERVAL 636 MINUTE, @j2 + INTERVAL 637 MINUTE, @j2 + INTERVAL 646 MINUTE),
(38, 31, 2, 5, 6, 'COMPLETED', 1, @j2 + INTERVAL 646 MINUTE, @j2 + INTERVAL 650 MINUTE, @j2 + INTERVAL 651 MINUTE, @j2 + INTERVAL 660 MINUTE),
(39, 32, 1, 3, 4, 'MISSED', 0, @j2 + INTERVAL 653 MINUTE, @j2 + INTERVAL 670 MINUTE, NULL, @j2 + INTERVAL 675 MINUTE),
(40, 33, 1, 1, 2, 'COMPLETED', 0, @j2 + INTERVAL 687 MINUTE, @j2 + INTERVAL 705 MINUTE, @j2 + INTERVAL 706 MINUTE, @j2 + INTERVAL 720 MINUTE),
(41, 33, 2, 2, 3, 'COMPLETED', 1, @j2 + INTERVAL 720 MINUTE, @j2 + INTERVAL 727 MINUTE, @j2 + INTERVAL 728 MINUTE, @j2 + INTERVAL 734 MINUTE),
(42, 34, 1, 1, 2, 'COMPLETED', 0, @j2 + INTERVAL 730 MINUTE, @j2 + INTERVAL 739 MINUTE, @j2 + INTERVAL 740 MINUTE, @j2 + INTERVAL 760 MINUTE),
(43, 34, 2, 5, 6, 'COMPLETED', 1, @j2 + INTERVAL 760 MINUTE, @j2 + INTERVAL 766 MINUTE, @j2 + INTERVAL 767 MINUTE, @j2 + INTERVAL 777 MINUTE),
(44, 35, 1, 4, 5, 'COMPLETED', 0, @j2 + INTERVAL 774 MINUTE, @j2 + INTERVAL 787 MINUTE, @j2 + INTERVAL 788 MINUTE, @j2 + INTERVAL 818 MINUTE),
(45, 36, 1, 1, 2, 'COMPLETED', 0, @j2 + INTERVAL 808 MINUTE, @j2 + INTERVAL 818 MINUTE, @j2 + INTERVAL 819 MINUTE, @j2 + INTERVAL 831 MINUTE),
(46, 37, 1, 1, 2, 'COMPLETED', 0, @j1 + INTERVAL 493 MINUTE, @j1 + INTERVAL 506 MINUTE, @j1 + INTERVAL 507 MINUTE, @j1 + INTERVAL 523 MINUTE),
(47, 38, 1, 2, 3, 'COMPLETED', 0, @j1 + INTERVAL 527 MINUTE, @j1 + INTERVAL 531 MINUTE, @j1 + INTERVAL 532 MINUTE, @j1 + INTERVAL 541 MINUTE),
(48, 38, 2, 5, 6, 'COMPLETED', 1, @j1 + INTERVAL 541 MINUTE, @j1 + INTERVAL 543 MINUTE, @j1 + INTERVAL 544 MINUTE, @j1 + INTERVAL 549 MINUTE),
(49, 39, 1, 1, 2, 'MISSED', 0, @j1 + INTERVAL 574 MINUTE, @j1 + INTERVAL 579 MINUTE, NULL, @j1 + INTERVAL 584 MINUTE),
(50, 40, 1, 4, 5, 'COMPLETED', 0, @j1 + INTERVAL 615 MINUTE, @j1 + INTERVAL 631 MINUTE, @j1 + INTERVAL 632 MINUTE, @j1 + INTERVAL 654 MINUTE),
(51, 41, 1, 3, 4, 'COMPLETED', 0, @j1 + INTERVAL 651 MINUTE, @j1 + INTERVAL 664 MINUTE, @j1 + INTERVAL 665 MINUTE, @j1 + INTERVAL 673 MINUTE),
(52, 42, 1, 2, 3, 'COMPLETED', 0, @j1 + INTERVAL 697 MINUTE, @j1 + INTERVAL 705 MINUTE, @j1 + INTERVAL 706 MINUTE, @j1 + INTERVAL 716 MINUTE),
(53, 42, 2, 5, 6, 'COMPLETED', 1, @j1 + INTERVAL 716 MINUTE, @j1 + INTERVAL 723 MINUTE, @j1 + INTERVAL 724 MINUTE, @j1 + INTERVAL 732 MINUTE),
(54, 43, 1, 1, 2, 'COMPLETED', 0, @j1 + INTERVAL 735 MINUTE, @j1 + INTERVAL 743 MINUTE, @j1 + INTERVAL 744 MINUTE, @j1 + INTERVAL 757 MINUTE),
(55, 43, 2, 5, 6, 'COMPLETED', 1, @j1 + INTERVAL 757 MINUTE, @j1 + INTERVAL 762 MINUTE, @j1 + INTERVAL 763 MINUTE, @j1 + INTERVAL 770 MINUTE),
(56, 44, 1, NULL, NULL, 'CANCELLED', 0, @j1 + INTERVAL 771 MINUTE, NULL, NULL, @j1 + INTERVAL 780 MINUTE),
(57, 45, 1, 3, 4, 'COMPLETED', 0, @maintenant - INTERVAL 150 MINUTE, @maintenant - INTERVAL 141 MINUTE, @maintenant - INTERVAL 140 MINUTE, @maintenant - INTERVAL 129 MINUTE),
(58, 46, 1, 1, 2, 'COMPLETED', 0, @maintenant - INTERVAL 140 MINUTE, @maintenant - INTERVAL 128 MINUTE, @maintenant - INTERVAL 127 MINUTE, @maintenant - INTERVAL 112 MINUTE),
(59, 46, 2, 5, 6, 'COMPLETED', 1, @maintenant - INTERVAL 112 MINUTE, @maintenant - INTERVAL 106 MINUTE, @maintenant - INTERVAL 105 MINUTE, @maintenant - INTERVAL 96 MINUTE),
(60, 47, 1, 4, 5, 'COMPLETED', 0, @maintenant - INTERVAL 135 MINUTE, @maintenant - INTERVAL 122 MINUTE, @maintenant - INTERVAL 121 MINUTE, @maintenant - INTERVAL 95 MINUTE),
(61, 48, 1, 2, 3, 'COMPLETED', 0, @maintenant - INTERVAL 118 MINUTE, @maintenant - INTERVAL 104 MINUTE, @maintenant - INTERVAL 103 MINUTE, @maintenant - INTERVAL 90 MINUTE),
(62, 49, 1, 3, 4, 'COMPLETED', 0, @maintenant - INTERVAL 100 MINUTE, @maintenant - INTERVAL 92 MINUTE, @maintenant - INTERVAL 91 MINUTE, @maintenant - INTERVAL 80 MINUTE),
(63, 50, 1, 2, 3, 'MISSED', 0, @maintenant - INTERVAL 85 MINUTE, @maintenant - INTERVAL 72 MINUTE, NULL, @maintenant - INTERVAL 66 MINUTE),
(64, 51, 1, NULL, NULL, 'CANCELLED', 0, @maintenant - INTERVAL 75 MINUTE, NULL, NULL, @maintenant - INTERVAL 61 MINUTE),
(65, 52, 1, 1, 2, 'IN_PROGRESS', 0, @maintenant - INTERVAL 48 MINUTE, @maintenant - INTERVAL 9 MINUTE, @maintenant - INTERVAL 8 MINUTE, NULL),
(66, 53, 1, 4, 5, 'IN_PROGRESS', 0, @maintenant - INTERVAL 52 MINUTE, @maintenant - INTERVAL 17 MINUTE, @maintenant - INTERVAL 15 MINUTE, NULL),
(67, 54, 1, 2, 3, 'CALLED', 0, @maintenant - INTERVAL 34 MINUTE, @maintenant - INTERVAL 2 MINUTE, NULL, NULL),
(68, 55, 1, 1, 2, 'COMPLETED', 0, @maintenant - INTERVAL 55 MINUTE, @maintenant - INTERVAL 30 MINUTE, @maintenant - INTERVAL 29 MINUTE, @maintenant - INTERVAL 11 MINUTE),
(69, 55, 2, 5, NULL, 'WAITING', 1, @maintenant - INTERVAL 11 MINUTE, NULL, NULL, NULL),
(70, 56, 1, NULL, NULL, 'WAITING', 0, @maintenant - INTERVAL 26 MINUTE, NULL, NULL, NULL),
(71, 57, 1, NULL, NULL, 'WAITING', 0, @maintenant - INTERVAL 21 MINUTE, NULL, NULL, NULL),
(72, 58, 1, NULL, NULL, 'WAITING', 0, @maintenant - INTERVAL 18 MINUTE, NULL, NULL, NULL),
(73, 59, 1, NULL, NULL, 'WAITING', 0, @maintenant - INTERVAL 12 MINUTE, NULL, NULL, NULL),
(74, 60, 1, NULL, NULL, 'WAITING', 0, @maintenant - INTERVAL 7 MINUTE, NULL, NULL, NULL);

-- ---------- Étape courante (ajoutée après : les deux tables se référencent) ----------
UPDATE tickets SET etape_courante_id = CASE id
    WHEN 1 THEN 2
    WHEN 2 THEN 3
    WHEN 3 THEN 4
    WHEN 4 THEN 5
    WHEN 5 THEN 6
    WHEN 6 THEN 7
    WHEN 7 THEN 8
    WHEN 8 THEN 9
    WHEN 9 THEN 10
    WHEN 10 THEN 11
    WHEN 11 THEN 13
    WHEN 12 THEN 15
    WHEN 13 THEN 16
    WHEN 14 THEN 17
    WHEN 15 THEN 18
    WHEN 16 THEN 19
    WHEN 17 THEN 20
    WHEN 18 THEN 21
    WHEN 19 THEN 22
    WHEN 20 THEN 23
    WHEN 21 THEN 24
    WHEN 22 THEN 25
    WHEN 23 THEN 26
    WHEN 24 THEN 27
    WHEN 25 THEN 28
    WHEN 26 THEN 30
    WHEN 27 THEN 31
    WHEN 28 THEN 33
    WHEN 29 THEN 35
    WHEN 30 THEN 36
    WHEN 31 THEN 38
    WHEN 32 THEN 39
    WHEN 33 THEN 41
    WHEN 34 THEN 43
    WHEN 35 THEN 44
    WHEN 36 THEN 45
    WHEN 37 THEN 46
    WHEN 38 THEN 48
    WHEN 39 THEN 49
    WHEN 40 THEN 50
    WHEN 41 THEN 51
    WHEN 42 THEN 53
    WHEN 43 THEN 55
    WHEN 44 THEN 56
    WHEN 45 THEN 57
    WHEN 46 THEN 59
    WHEN 47 THEN 60
    WHEN 48 THEN 61
    WHEN 49 THEN 62
    WHEN 50 THEN 63
    WHEN 51 THEN 64
    WHEN 52 THEN 65
    WHEN 53 THEN 66
    WHEN 54 THEN 67
    WHEN 55 THEN 69
    WHEN 56 THEN 70
    WHEN 57 THEN 71
    WHEN 58 THEN 72
    WHEN 59 THEN 73
    WHEN 60 THEN 74
END;

-- ---------- Transferts entre guichets ----------
INSERT INTO transferts_guichet (ticket_id, guichet_origine_id, guichet_destination_id, agent_id, motif, obligatoire, date_transfert) VALUES
(1, 2, 5, 3, 'Paiement de la quittance à la caisse', 1, @j5 + INTERVAL 524 MINUTE),
(11, 1, 2, 2, 'Contrôle du contrat de vente', 1, @j4 + INTERVAL 611 MINUTE),
(12, 2, 5, 3, 'Paiement de la quittance à la caisse', 1, @j4 + INTERVAL 639 MINUTE),
(26, 2, 5, 3, 'Paiement de la quittance à la caisse', 1, @j3 + INTERVAL 839 MINUTE),
(28, 1, 5, 2, 'Paiement et validation du dossier', 1, @j2 + INTERVAL 507 MINUTE),
(29, 1, 5, 2, 'Paiement et validation du dossier', 1, @j2 + INTERVAL 562 MINUTE),
(31, 2, 5, 3, 'Paiement de la quittance à la caisse', 1, @j2 + INTERVAL 646 MINUTE),
(33, 1, 2, 2, 'Contrôle du contrat de vente', 1, @j2 + INTERVAL 720 MINUTE),
(34, 1, 5, 2, 'Paiement et validation du dossier', 1, @j2 + INTERVAL 760 MINUTE),
(38, 2, 5, 3, 'Paiement de la quittance à la caisse', 1, @j1 + INTERVAL 541 MINUTE),
(42, 2, 5, 3, 'Paiement de la quittance à la caisse', 1, @j1 + INTERVAL 716 MINUTE),
(43, 1, 5, 2, 'Paiement et validation du dossier', 1, @j1 + INTERVAL 757 MINUTE),
(46, 1, 5, 2, 'Paiement et validation du dossier', 1, @maintenant - INTERVAL 112 MINUTE),
(55, 1, 5, 2, 'Paiement et validation du dossier', 1, @maintenant - INTERVAL 11 MINUTE);

-- ---------- Notifications des clients ----------
INSERT INTO notifications (destinataire_id, ticket_id, type, titre, message, lue, date_creation) VALUES
(12, 1, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-D7A7A3CC est dans la file « Duplicata de carte grise ».', 1, @j5 + INTERVAL 492 MINUTE),
(12, 1, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-D7A7A3CC : présentez-vous au guichet 2.', 1, @j5 + INTERVAL 510 MINUTE),
(12, 1, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-D7A7A3CC : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j5 + INTERVAL 524 MINUTE),
(12, 1, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-D7A7A3CC : présentez-vous au guichet 5.', 1, @j5 + INTERVAL 530 MINUTE),
(13, 2, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-49889310 est dans la file « Permis de conduire ».', 1, @j5 + INTERVAL 532 MINUTE),
(13, 2, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-49889310 : présentez-vous au guichet 3.', 1, @j5 + INTERVAL 536 MINUTE),
(14, 3, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-35D14880 est dans la file « Immatriculation (carte grise) ».', 1, @j5 + INTERVAL 565 MINUTE),
(14, 3, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-35D14880 : présentez-vous au guichet 1.', 1, @j5 + INTERVAL 582 MINUTE),
(15, 4, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-FFE976AB est dans la file « Permis de conduire ».', 1, @j5 + INTERVAL 616 MINUTE),
(15, 4, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-FFE976AB : présentez-vous au guichet 3.', 1, @j5 + INTERVAL 634 MINUTE),
(16, 5, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-49A047DC est dans la file « Visite technique ».', 1, @j5 + INTERVAL 655 MINUTE),
(16, 5, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-49A047DC : présentez-vous au guichet 4.', 1, @j5 + INTERVAL 660 MINUTE),
(7, 6, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-5D111A9D est dans la file « Permis de conduire ».', 1, @j5 + INTERVAL 694 MINUTE),
(7, 6, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-5D111A9D : présentez-vous au guichet 3.', 1, @j5 + INTERVAL 698 MINUTE),
(8, 7, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-7F9AC098 est dans la file « Permis de conduire ».', 1, @j5 + INTERVAL 727 MINUTE),
(8, 7, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-7F9AC098 : présentez-vous au guichet 3.', 1, @j5 + INTERVAL 737 MINUTE),
(9, 8, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-90624FE3 est dans la file « Immatriculation (carte grise) ».', 1, @j5 + INTERVAL 780 MINUTE),
(9, 8, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-90624FE3 : présentez-vous au guichet 1.', 1, @j5 + INTERVAL 790 MINUTE),
(9, 9, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-0C83E786 est dans la file « Visite technique ».', 1, @j4 + INTERVAL 492 MINUTE),
(9, 9, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-0C83E786 : présentez-vous au guichet 4.', 1, @j4 + INTERVAL 508 MINUTE),
(10, 10, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-E261E34A est dans la file « Visite technique ».', 1, @j4 + INTERVAL 538 MINUTE),
(10, 10, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-E261E34A : présentez-vous au guichet 4.', 1, @j4 + INTERVAL 549 MINUTE),
(11, 11, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-FF8B2A6A est dans la file « Mutation de propriété ».', 1, @j4 + INTERVAL 579 MINUTE),
(11, 11, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-FF8B2A6A : présentez-vous au guichet 1.', 1, @j4 + INTERVAL 593 MINUTE),
(11, 11, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-FF8B2A6A : rendez-vous au guichet 2. Vous êtes prioritaire.', 1, @j4 + INTERVAL 611 MINUTE),
(11, 11, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-FF8B2A6A : présentez-vous au guichet 2.', 1, @j4 + INTERVAL 616 MINUTE),
(12, 12, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-E1CD7BE8 est dans la file « Duplicata de carte grise ».', 1, @j4 + INTERVAL 617 MINUTE),
(12, 12, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-E1CD7BE8 : présentez-vous au guichet 2.', 1, @j4 + INTERVAL 629 MINUTE),
(12, 12, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-E1CD7BE8 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j4 + INTERVAL 639 MINUTE),
(12, 12, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-E1CD7BE8 : présentez-vous au guichet 5.', 1, @j4 + INTERVAL 642 MINUTE),
(13, 13, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-B1515FFF est dans la file « Visite technique ».', 1, @j4 + INTERVAL 660 MINUTE),
(13, 13, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-B1515FFF : présentez-vous au guichet 4.', 1, @j4 + INTERVAL 669 MINUTE),
(14, 14, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-D4D6D278 est dans la file « Permis de conduire ».', 1, @j4 + INTERVAL 700 MINUTE),
(14, 14, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-D4D6D278 : présentez-vous au guichet 3.', 1, @j4 + INTERVAL 716 MINUTE),
(15, 15, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-C8FB4456 est dans la file « Duplicata de carte grise ».', 1, @j4 + INTERVAL 739 MINUTE),
(15, 15, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-C8FB4456 : présentez-vous au guichet 2.', 1, @j4 + INTERVAL 757 MINUTE),
(16, 16, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-D7AA2208 est dans la file « Visite technique ».', 1, @j4 + INTERVAL 779 MINUTE),
(16, 16, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-D7AA2208 : présentez-vous au guichet 4.', 1, @j4 + INTERVAL 797 MINUTE),
(7, 17, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-31D06D9C est dans la file « Permis de conduire ».', 1, @j4 + INTERVAL 813 MINUTE),
(7, 17, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-31D06D9C : présentez-vous au guichet 3.', 1, @j4 + INTERVAL 831 MINUTE),
(16, 18, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-000E05D0 est dans la file « Permis de conduire ».', 1, @j3 + INTERVAL 499 MINUTE),
(16, 18, 'TICKET_CANCELLED', 'Ticket annulé', 'Votre ticket TCK-000E05D0 a été annulé.', 1, @j3 + INTERVAL 508 MINUTE),
(7, 19, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-0B6EC6F3 est dans la file « Permis de conduire ».', 1, @j3 + INTERVAL 531 MINUTE),
(7, 19, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-0B6EC6F3 : présentez-vous au guichet 3.', 1, @j3 + INTERVAL 538 MINUTE),
(8, 20, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-AA220078 est dans la file « Visite technique ».', 1, @j3 + INTERVAL 576 MINUTE),
(8, 20, 'TICKET_CANCELLED', 'Ticket annulé', 'Votre ticket TCK-AA220078 a été annulé.', 1, @j3 + INTERVAL 585 MINUTE),
(9, 21, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-F551ABFD est dans la file « Visite technique ».', 1, @j3 + INTERVAL 609 MINUTE),
(9, 21, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-F551ABFD : présentez-vous au guichet 4.', 1, @j3 + INTERVAL 621 MINUTE),
(10, 22, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-C88F63D6 est dans la file « Visite technique ».', 1, @j3 + INTERVAL 647 MINUTE),
(10, 22, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-C88F63D6 : présentez-vous au guichet 4.', 1, @j3 + INTERVAL 657 MINUTE),
(11, 23, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-CE918208 est dans la file « Visite technique ».', 1, @j3 + INTERVAL 698 MINUTE),
(11, 23, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-CE918208 : présentez-vous au guichet 4.', 1, @j3 + INTERVAL 708 MINUTE),
(12, 24, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-0D26EFA0 est dans la file « Mutation de propriété ».', 1, @j3 + INTERVAL 725 MINUTE),
(12, 24, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-0D26EFA0 : présentez-vous au guichet 2.', 1, @j3 + INTERVAL 730 MINUTE),
(13, 25, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-733C6676 est dans la file « Duplicata de carte grise ».', 1, @j3 + INTERVAL 765 MINUTE),
(13, 25, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-733C6676 : présentez-vous au guichet 2.', 1, @j3 + INTERVAL 769 MINUTE),
(14, 26, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-6F00E7C4 est dans la file « Duplicata de carte grise ».', 1, @j3 + INTERVAL 820 MINUTE),
(14, 26, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-6F00E7C4 : présentez-vous au guichet 2.', 1, @j3 + INTERVAL 831 MINUTE),
(14, 26, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-6F00E7C4 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j3 + INTERVAL 839 MINUTE),
(14, 26, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-6F00E7C4 : présentez-vous au guichet 5.', 1, @j3 + INTERVAL 845 MINUTE),
(15, 27, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-8C1F6387 est dans la file « Visite technique ».', 1, @j3 + INTERVAL 859 MINUTE),
(15, 27, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-8C1F6387 : présentez-vous au guichet 4.', 1, @j3 + INTERVAL 872 MINUTE),
(13, 28, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-7BDCFD55 est dans la file « Immatriculation (carte grise) ».', 1, @j2 + INTERVAL 490 MINUTE),
(13, 28, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-7BDCFD55 : présentez-vous au guichet 1.', 1, @j2 + INTERVAL 494 MINUTE),
(13, 28, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-7BDCFD55 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j2 + INTERVAL 507 MINUTE),
(13, 28, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-7BDCFD55 : présentez-vous au guichet 5.', 1, @j2 + INTERVAL 514 MINUTE),
(14, 29, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-45D6AC42 est dans la file « Immatriculation (carte grise) ».', 1, @j2 + INTERVAL 531 MINUTE),
(14, 29, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-45D6AC42 : présentez-vous au guichet 1.', 1, @j2 + INTERVAL 547 MINUTE),
(14, 29, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-45D6AC42 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j2 + INTERVAL 562 MINUTE),
(14, 29, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-45D6AC42 : présentez-vous au guichet 5.', 1, @j2 + INTERVAL 565 MINUTE),
(15, 30, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-2CB8CEFC est dans la file « Permis de conduire ».', 1, @j2 + INTERVAL 567 MINUTE),
(15, 30, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-2CB8CEFC : présentez-vous au guichet 3.', 1, @j2 + INTERVAL 577 MINUTE),
(16, 31, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-7B67CFA6 est dans la file « Duplicata de carte grise ».', 1, @j2 + INTERVAL 620 MINUTE),
(16, 31, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-7B67CFA6 : présentez-vous au guichet 2.', 1, @j2 + INTERVAL 636 MINUTE),
(16, 31, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-7B67CFA6 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j2 + INTERVAL 646 MINUTE),
(16, 31, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-7B67CFA6 : présentez-vous au guichet 5.', 1, @j2 + INTERVAL 650 MINUTE),
(7, 32, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-36DE6548 est dans la file « Permis de conduire ».', 1, @j2 + INTERVAL 653 MINUTE),
(7, 32, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-36DE6548 : présentez-vous au guichet 3.', 1, @j2 + INTERVAL 670 MINUTE),
(8, 33, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-F6111CF2 est dans la file « Mutation de propriété ».', 1, @j2 + INTERVAL 687 MINUTE),
(8, 33, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-F6111CF2 : présentez-vous au guichet 1.', 1, @j2 + INTERVAL 705 MINUTE),
(8, 33, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-F6111CF2 : rendez-vous au guichet 2. Vous êtes prioritaire.', 1, @j2 + INTERVAL 720 MINUTE),
(8, 33, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-F6111CF2 : présentez-vous au guichet 2.', 1, @j2 + INTERVAL 727 MINUTE),
(9, 34, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-47CD07F7 est dans la file « Immatriculation (carte grise) ».', 1, @j2 + INTERVAL 730 MINUTE),
(9, 34, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-47CD07F7 : présentez-vous au guichet 1.', 1, @j2 + INTERVAL 739 MINUTE),
(9, 34, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-47CD07F7 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j2 + INTERVAL 760 MINUTE),
(9, 34, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-47CD07F7 : présentez-vous au guichet 5.', 1, @j2 + INTERVAL 766 MINUTE),
(10, 35, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-21F34390 est dans la file « Visite technique ».', 1, @j2 + INTERVAL 774 MINUTE),
(10, 35, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-21F34390 : présentez-vous au guichet 4.', 1, @j2 + INTERVAL 787 MINUTE),
(11, 36, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-B8EC796E est dans la file « Immatriculation (carte grise) ».', 1, @j2 + INTERVAL 808 MINUTE),
(11, 36, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-B8EC796E : présentez-vous au guichet 1.', 1, @j2 + INTERVAL 818 MINUTE),
(10, 37, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-2950E9AE est dans la file « Immatriculation (carte grise) ».', 1, @j1 + INTERVAL 493 MINUTE),
(10, 37, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-2950E9AE : présentez-vous au guichet 1.', 1, @j1 + INTERVAL 506 MINUTE),
(11, 38, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-18B0F10E est dans la file « Duplicata de carte grise ».', 1, @j1 + INTERVAL 527 MINUTE),
(11, 38, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-18B0F10E : présentez-vous au guichet 2.', 1, @j1 + INTERVAL 531 MINUTE),
(11, 38, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-18B0F10E : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j1 + INTERVAL 541 MINUTE),
(11, 38, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-18B0F10E : présentez-vous au guichet 5.', 1, @j1 + INTERVAL 543 MINUTE),
(12, 39, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-8FA960D1 est dans la file « Mutation de propriété ».', 1, @j1 + INTERVAL 574 MINUTE),
(12, 39, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-8FA960D1 : présentez-vous au guichet 1.', 1, @j1 + INTERVAL 579 MINUTE),
(13, 40, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-ECBC0534 est dans la file « Visite technique ».', 1, @j1 + INTERVAL 615 MINUTE),
(13, 40, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-ECBC0534 : présentez-vous au guichet 4.', 1, @j1 + INTERVAL 631 MINUTE),
(14, 41, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-AFBC11C4 est dans la file « Permis de conduire ».', 1, @j1 + INTERVAL 651 MINUTE),
(14, 41, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-AFBC11C4 : présentez-vous au guichet 3.', 1, @j1 + INTERVAL 664 MINUTE),
(15, 42, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-E0DFF709 est dans la file « Duplicata de carte grise ».', 1, @j1 + INTERVAL 697 MINUTE),
(15, 42, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-E0DFF709 : présentez-vous au guichet 2.', 1, @j1 + INTERVAL 705 MINUTE),
(15, 42, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-E0DFF709 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j1 + INTERVAL 716 MINUTE),
(15, 42, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-E0DFF709 : présentez-vous au guichet 5.', 1, @j1 + INTERVAL 723 MINUTE),
(16, 43, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-95EA47A7 est dans la file « Immatriculation (carte grise) ».', 1, @j1 + INTERVAL 735 MINUTE),
(16, 43, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-95EA47A7 : présentez-vous au guichet 1.', 1, @j1 + INTERVAL 743 MINUTE),
(16, 43, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-95EA47A7 : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @j1 + INTERVAL 757 MINUTE),
(16, 43, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-95EA47A7 : présentez-vous au guichet 5.', 1, @j1 + INTERVAL 762 MINUTE),
(7, 44, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-FF44577C est dans la file « Immatriculation (carte grise) ».', 1, @j1 + INTERVAL 771 MINUTE),
(7, 44, 'TICKET_CANCELLED', 'Ticket annulé', 'Votre ticket TCK-FF44577C a été annulé.', 1, @j1 + INTERVAL 780 MINUTE),
(16, 45, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-1CD33258 est dans la file « Permis de conduire ».', 1, @maintenant - INTERVAL 150 MINUTE),
(16, 45, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-1CD33258 : présentez-vous au guichet 3.', 1, @maintenant - INTERVAL 141 MINUTE),
(12, 46, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-2980F7BD est dans la file « Immatriculation (carte grise) ».', 1, @maintenant - INTERVAL 140 MINUTE),
(12, 46, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-2980F7BD : présentez-vous au guichet 1.', 1, @maintenant - INTERVAL 128 MINUTE),
(12, 46, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-2980F7BD : rendez-vous au guichet 5. Vous êtes prioritaire.', 1, @maintenant - INTERVAL 112 MINUTE),
(12, 46, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-2980F7BD : présentez-vous au guichet 5.', 1, @maintenant - INTERVAL 106 MINUTE),
(13, 47, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-9E74D650 est dans la file « Visite technique ».', 1, @maintenant - INTERVAL 135 MINUTE),
(13, 47, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-9E74D650 : présentez-vous au guichet 4.', 1, @maintenant - INTERVAL 122 MINUTE),
(15, 48, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-1F684C50 est dans la file « Mutation de propriété ».', 1, @maintenant - INTERVAL 118 MINUTE),
(15, 48, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-1F684C50 : présentez-vous au guichet 2.', 1, @maintenant - INTERVAL 104 MINUTE),
(8, 49, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-1E47CAA6 est dans la file « Permis de conduire ».', 1, @maintenant - INTERVAL 100 MINUTE),
(8, 49, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-1E47CAA6 : présentez-vous au guichet 3.', 1, @maintenant - INTERVAL 92 MINUTE),
(14, 50, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-098DB860 est dans la file « Duplicata de carte grise ».', 1, @maintenant - INTERVAL 85 MINUTE),
(14, 50, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-098DB860 : présentez-vous au guichet 2.', 1, @maintenant - INTERVAL 72 MINUTE),
(9, 51, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-202CB15A est dans la file « Permis de conduire ».', 1, @maintenant - INTERVAL 75 MINUTE),
(9, 51, 'TICKET_CANCELLED', 'Ticket annulé', 'Votre ticket TCK-202CB15A a été annulé.', 1, @maintenant - INTERVAL 61 MINUTE),
(8, 52, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-85C80EDE est dans la file « Immatriculation (carte grise) ».', 0, @maintenant - INTERVAL 48 MINUTE),
(8, 52, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-85C80EDE : présentez-vous au guichet 1.', 0, @maintenant - INTERVAL 9 MINUTE),
(10, 53, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-5AA26879 est dans la file « Visite technique ».', 0, @maintenant - INTERVAL 52 MINUTE),
(10, 53, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-5AA26879 : présentez-vous au guichet 4.', 0, @maintenant - INTERVAL 17 MINUTE),
(9, 54, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-98D1E304 est dans la file « Duplicata de carte grise ».', 0, @maintenant - INTERVAL 34 MINUTE),
(9, 54, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-98D1E304 : présentez-vous au guichet 2.', 0, @maintenant - INTERVAL 2 MINUTE),
(7, 55, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-A5DC5896 est dans la file « Immatriculation (carte grise) ».', 0, @maintenant - INTERVAL 55 MINUTE),
(7, 55, 'TICKET_CALLED', 'C’est votre tour', 'Ticket TCK-A5DC5896 : présentez-vous au guichet 1.', 0, @maintenant - INTERVAL 30 MINUTE),
(7, 55, 'TICKET_TRANSFERRED', 'Changement de guichet', 'Ticket TCK-A5DC5896 : rendez-vous au guichet 5. Vous êtes prioritaire.', 0, @maintenant - INTERVAL 11 MINUTE),
(11, 56, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-F92AF541 est dans la file « Immatriculation (carte grise) ».', 0, @maintenant - INTERVAL 26 MINUTE),
(11, 56, 'TURN_APPROACHING', 'Votre tour approche', 'Ticket TCK-F92AF541 : 3 personnes au maximum avant vous.', 0, @maintenant - INTERVAL 25 MINUTE),
(12, 57, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-A7E27F8C est dans la file « Mutation de propriété ».', 0, @maintenant - INTERVAL 21 MINUTE),
(12, 57, 'TURN_APPROACHING', 'Votre tour approche', 'Ticket TCK-A7E27F8C : 3 personnes au maximum avant vous.', 0, @maintenant - INTERVAL 20 MINUTE),
(13, 58, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-4D5FAD71 est dans la file « Permis de conduire ».', 0, @maintenant - INTERVAL 18 MINUTE),
(13, 58, 'TURN_APPROACHING', 'Votre tour approche', 'Ticket TCK-4D5FAD71 : 3 personnes au maximum avant vous.', 0, @maintenant - INTERVAL 17 MINUTE),
(14, 59, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-075F0E1D est dans la file « Permis de conduire ».', 0, @maintenant - INTERVAL 12 MINUTE),
(14, 59, 'TURN_APPROACHING', 'Votre tour approche', 'Ticket TCK-075F0E1D : 3 personnes au maximum avant vous.', 0, @maintenant - INTERVAL 11 MINUTE),
(15, 60, 'TICKET_CREATED', 'Ticket enregistré', 'Votre ticket TCK-6CBDBB71 est dans la file « Visite technique ».', 0, @maintenant - INTERVAL 7 MINUTE),
(15, 60, 'TURN_APPROACHING', 'Votre tour approche', 'Ticket TCK-6CBDBB71 : 3 personnes au maximum avant vous.', 0, @maintenant - INTERVAL 6 MINUTE);

-- ---------- Rendez-vous : à venir, passés et annulés ----------
INSERT INTO rendez_vous (utilisateur_id, service_id, procedure_id, date_rendez_vous, heure_debut, heure_fin, statut) VALUES
(7, 'SRV-MUTATION', 2, @f2, '09:00:00', '10:00:00', 'CONFIRMED'),
(8, 'SRV-PERMIS', 4, @f1, '10:00:00', '11:00:00', 'CONFIRMED'),
(9, 'SRV-VISITE', 6, @f1, '14:00:00', '15:00:00', 'CONFIRMED'),
(10, 'SRV-DUPLICATA', 3, @f3, '11:00:00', '12:00:00', 'CONFIRMED'),
(11, 'SRV-IMMAT', 1, @f4, '08:00:00', '09:00:00', 'CONFIRMED'),
(12, 'SRV-PERMIS', 5, @f5, '15:00:00', '16:00:00', 'CONFIRMED'),
(16, 'SRV-MUTATION', 2, @f2, '10:00:00', '11:00:00', 'CANCELLED'),
(7, 'SRV-VISITE', 6, @p4, '09:00:00', '10:00:00', 'CONFIRMED'),
(13, 'SRV-IMMAT', 1, @p3, '11:00:00', '12:00:00', 'CONFIRMED'),
(14, 'SRV-PERMIS', 4, @p1, '14:00:00', '15:00:00', 'CANCELLED');
