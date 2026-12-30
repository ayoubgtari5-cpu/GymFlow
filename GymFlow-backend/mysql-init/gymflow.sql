-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: programme_db
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `programme_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `programme_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */;

USE `programme_db`;

--
-- Table structure for table `exercice`
--

DROP TABLE IF EXISTS `exercice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `exercice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `equipement_id` bigint(20) DEFAULT NULL,
  `etat_equipement` enum('A_VERIFIER','DISPONIBLE','HORS_SERVICE') NOT NULL,
  `media_url` varchar(500) DEFAULT NULL,
  `muscle_cible` varchar(50) NOT NULL,
  `niveau` enum('AVANCE','DEBUTANT','INTERMEDIAIRE') NOT NULL,
  `nom` varchar(100) NOT NULL,
  `repetitions` int(11) NOT NULL,
  `series` int(11) NOT NULL,
  `temps_repos_secondes` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exercice`
--

LOCK TABLES `exercice` WRITE;
/*!40000 ALTER TABLE `exercice` DISABLE KEYS */;
INSERT INTO `exercice` VALUES (6,5,'DISPONIBLE',NULL,'jambes','DEBUTANT','Course',10,3,58);
/*!40000 ALTER TABLE `exercice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `programme`
--

DROP TABLE IF EXISTS `programme`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `programme` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `coach_id` bigint(20) NOT NULL,
  `duree_semaines` int(11) NOT NULL,
  `membre_id` bigint(20) DEFAULT NULL,
  `niveau` enum('AVANCE','DEBUTANT','INTERMEDIAIRE') NOT NULL,
  `objectif` varchar(100) NOT NULL,
  `titre` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `programme`
--

LOCK TABLES `programme` WRITE;
/*!40000 ALTER TABLE `programme` DISABLE KEYS */;
/*!40000 ALTER TABLE `programme` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `programme_exercice`
--

DROP TABLE IF EXISTS `programme_exercice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `programme_exercice` (
  `programme_id` bigint(20) NOT NULL,
  `exercice_id` bigint(20) NOT NULL,
  PRIMARY KEY (`programme_id`,`exercice_id`),
  KEY `FKljatp2sg0cmgw2xy9umh13g0s` (`exercice_id`),
  CONSTRAINT `FK44y3jun7780a8c812eji0nn7u` FOREIGN KEY (`programme_id`) REFERENCES `programme` (`id`),
  CONSTRAINT `FKljatp2sg0cmgw2xy9umh13g0s` FOREIGN KEY (`exercice_id`) REFERENCES `exercice` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `programme_exercice`
--

LOCK TABLES `programme_exercice` WRITE;
/*!40000 ALTER TABLE `programme_exercice` DISABLE KEYS */;
/*!40000 ALTER TABLE `programme_exercice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seance`
--

DROP TABLE IF EXISTS `seance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `seance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `commentaire` varchar(500) DEFAULT NULL,
  `date_realisation` date NOT NULL,
  `semaine` int(11) NOT NULL,
  `exercice_id` bigint(20) NOT NULL,
  `programme_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_seance_programme_semaine_exercice` (`programme_id`,`semaine`,`exercice_id`),
  KEY `FKn31gyyywrcbj62q74ah8bc216` (`exercice_id`),
  CONSTRAINT `FK9wwjep3t5nfcwnfhquk3v2t6a` FOREIGN KEY (`programme_id`) REFERENCES `programme` (`id`),
  CONSTRAINT `FKn31gyyywrcbj62q74ah8bc216` FOREIGN KEY (`exercice_id`) REFERENCES `exercice` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seance`
--

LOCK TABLES `seance` WRITE;
/*!40000 ALTER TABLE `seance` DISABLE KEYS */;
/*!40000 ALTER TABLE `seance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Current Database: `gymflow_abonnements`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `gymflow_abonnements` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */;

USE `gymflow_abonnements`;

--
-- Table structure for table `abonnement`
--

DROP TABLE IF EXISTS `abonnement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `abonnement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_debut` date NOT NULL,
  `date_fin` date NOT NULL,
  `date_suspension` date DEFAULT NULL,
  `membre_email` varchar(150) DEFAULT NULL,
  `membre_en_cours` varchar(100) DEFAULT NULL,
  `membre_id` varchar(100) NOT NULL,
  `rappel_envoye` bit(1) NOT NULL,
  `renouvellement_automatique` bit(1) NOT NULL,
  `statut` enum('ACTIF','EXPIRE','RESILIE','SUSPENDU') NOT NULL,
  `formule_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_abonnement_membre_en_cours` (`membre_en_cours`),
  KEY `FK7skagnucw03scqmtelhuftxm6` (`formule_id`),
  CONSTRAINT `FK7skagnucw03scqmtelhuftxm6` FOREIGN KEY (`formule_id`) REFERENCES `formule` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `abonnement`
--

LOCK TABLES `abonnement` WRITE;
/*!40000 ALTER TABLE `abonnement` DISABLE KEYS */;
INSERT INTO `abonnement` VALUES (4,'2026-12-30','2027-01-29',NULL,NULL,'ayoub gtari','ayoub gtari','\0','\0','ACTIF',1),(5,'2026-12-30','2027-01-29',NULL,NULL,NULL,'amine','\0','\0','RESILIE',1);
/*!40000 ALTER TABLE `abonnement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `formule`
--

DROP TABLE IF EXISTS `formule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `formule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `acces_cours_collectifs` bit(1) NOT NULL,
  `active` bit(1) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `duree_mois` int(11) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `prix` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKr7x7x5f54f7t58gf4piytf3bv` (`nom`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `formule`
--

LOCK TABLES `formule` WRITE;
/*!40000 ALTER TABLE `formule` DISABLE KEYS */;
INSERT INTO `formule` VALUES (1,'','','Acces illimite',1,'Premium 1214',89.90);
/*!40000 ALTER TABLE `formule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shedlock`
--

DROP TABLE IF EXISTS `shedlock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shedlock` (
  `name` varchar(64) NOT NULL,
  `lock_until` datetime(3) NOT NULL,
  `locked_at` datetime(3) NOT NULL,
  `locked_by` varchar(255) NOT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shedlock`
--

LOCK TABLES `shedlock` WRITE;
/*!40000 ALTER TABLE `shedlock` DISABLE KEYS */;
/*!40000 ALTER TABLE `shedlock` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Current Database: `equipement_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `equipement_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */;

USE `equipement_db`;

--
-- Table structure for table `equipement`
--

DROP TABLE IF EXISTS `equipement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `equipement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `categorie` varchar(50) NOT NULL,
  `etat` enum('EN_SERVICE','HORS_SERVICE') NOT NULL,
  `marque` varchar(100) DEFAULT NULL,
  `nom` varchar(100) NOT NULL,
  `photo_url` varchar(500) DEFAULT NULL,
  `quantite` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `equipement`
--

LOCK TABLES `equipement` WRITE;
/*!40000 ALTER TABLE `equipement` DISABLE KEYS */;
INSERT INTO `equipement` VALUES (2,'cardio','EN_SERVICE','Life Fitness','Velo elliptique',NULL,5),(3,'musculation','EN_SERVICE','Hammer Strength','Banc de developpe couche',NULL,4),(5,'cardio','EN_SERVICE',NULL,'Tapis de course',NULL,3);
/*!40000 ALTER TABLE `equipement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maintenance`
--

DROP TABLE IF EXISTS `maintenance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `maintenance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_reparation` date DEFAULT NULL,
  `date_signalement` date NOT NULL,
  `description_panne` varchar(500) NOT NULL,
  `signale_par_id` bigint(20) DEFAULT NULL,
  `statut` enum('EN_COURS','OUVERTE','TERMINEE') NOT NULL,
  `equipement_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2qgc664klk9wnp1x15un11l1r` (`equipement_id`),
  CONSTRAINT `FK2qgc664klk9wnp1x15un11l1r` FOREIGN KEY (`equipement_id`) REFERENCES `equipement` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maintenance`
--

LOCK TABLES `maintenance` WRITE;
/*!40000 ALTER TABLE `maintenance` DISABLE KEYS */;
INSERT INTO `maintenance` VALUES (6,'2026-12-10','2026-12-10','Pedale cassee',NULL,'TERMINEE',2),(8,'2026-12-30','2026-12-30','Courroie cassee (test RabbitMQ)',NULL,'TERMINEE',5);
/*!40000 ALTER TABLE `maintenance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Current Database: `boutique_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `boutique_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `boutique_db`;

--
-- Table structure for table `commande`
--

DROP TABLE IF EXISTS `commande`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `commande` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `membre_id` varchar(100) NOT NULL,
  `date_commande` datetime(6) NOT NULL DEFAULT current_timestamp(6),
  `montant_total` decimal(10,2) NOT NULL,
  `statut` enum('EN_ATTENTE','VALIDEE','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `commande`
--

LOCK TABLES `commande` WRITE;
/*!40000 ALTER TABLE `commande` DISABLE KEYS */;
INSERT INTO `commande` VALUES (1,'amine','2026-12-30 16:21:10.201160',191.80,'ANNULEE');
/*!40000 ALTER TABLE `commande` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ligne_commande`
--

DROP TABLE IF EXISTS `ligne_commande`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ligne_commande` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `produit_id` int(11) DEFAULT NULL,
  `produit_nom` varchar(100) NOT NULL,
  `quantite` int(11) NOT NULL,
  `prix_unitaire` decimal(10,2) NOT NULL,
  `commande_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_87fe65406e9822a805187b8c47a` (`commande_id`),
  KEY `FK_c5d545c092270e1e35c4abc2433` (`produit_id`),
  CONSTRAINT `FK_87fe65406e9822a805187b8c47a` FOREIGN KEY (`commande_id`) REFERENCES `commande` (`id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `FK_c5d545c092270e1e35c4abc2433` FOREIGN KEY (`produit_id`) REFERENCES `produit` (`id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ligne_commande`
--

LOCK TABLES `ligne_commande` WRITE;
/*!40000 ALTER TABLE `ligne_commande` DISABLE KEYS */;
INSERT INTO `ligne_commande` VALUES (1,1,'Whey proteine 1 kg',2,89.90,1),(2,5,'Shaker 600 ml',1,12.00,1);
/*!40000 ALTER TABLE `ligne_commande` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `produit`
--

DROP TABLE IF EXISTS `produit`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `produit` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nom` varchar(100) NOT NULL,
  `categorie` varchar(50) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `prix` decimal(10,2) NOT NULL,
  `quantite_stock` int(11) NOT NULL,
  `photo_url` varchar(500) DEFAULT NULL,
  `cree_le` datetime(6) NOT NULL DEFAULT current_timestamp(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `IDX_fea5da68e3fe8714d0661f8968` (`nom`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `produit`
--

LOCK TABLES `produit` WRITE;
/*!40000 ALTER TABLE `produit` DISABLE KEYS */;
INSERT INTO `produit` VALUES (1,'Whey proteine 1 kg','complement','Proteine en poudre, gout vanille',89.90,20,NULL,'2026-12-30 16:17:49.231834'),(2,'Creatine monohydrate 300 g','complement','Force et puissance',49.50,15,NULL,'2026-12-30 16:17:49.238079'),(3,'BCAA 250 g','complement','Acides amines pour la recuperation',39.00,4,NULL,'2026-12-30 16:17:49.458696'),(4,'Gants de musculation','accessoire','Taille M',25.00,30,NULL,'2026-12-30 16:17:49.459590'),(5,'Shaker 600 ml','accessoire',NULL,12.00,40,NULL,'2026-12-30 16:17:49.460280'),(6,'T-shirt GymFlow','vetement','Coton, taille L',35.00,25,NULL,'2026-12-30 16:17:49.460923'),(7,'Boisson isotonique','boisson',NULL,4.50,60,NULL,'2026-12-30 16:17:49.461481');
/*!40000 ALTER TABLE `produit` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-30 17:43:46
