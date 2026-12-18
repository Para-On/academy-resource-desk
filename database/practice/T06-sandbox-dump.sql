-- T06 • Synthetic Acacia snapshot for the restore drill. Restore it into the sandbox catalog only:
--   docker compose exec -T db sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -u learner sandbox' < database/practice/T06-sandbox-dump.sql
-- Then compare counts with the live acacia catalog. Expected: 2 departments, 2 employees, 3 resources, 3 requests.

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
DROP TABLE IF EXISTS `departments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `departments` (
  `id` bigint NOT NULL,
  `name` varchar(80) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `departments` WRITE;
/*!40000 ALTER TABLE `departments` DISABLE KEYS */;
INSERT INTO `departments` VALUES (2,'Finance'),(1,'Operations');
/*!40000 ALTER TABLE `departments` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `employees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employees` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(12) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(160) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `department_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  UNIQUE KEY `email` (`email`),
  KEY `department_id` (`department_id`),
  CONSTRAINT `employees_ibfk_1` FOREIGN KEY (`department_id`) REFERENCES `departments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `employees` WRITE;
/*!40000 ALTER TABLE `employees` DISABLE KEYS */;
INSERT INTO `employees` VALUES (11,'E011','Ana Cruz','ana@example.test',1,'2026-12-18 03:10:46','2026-12-18 03:10:46',1),(12,'E012','Ben Lim','ben@example.test',1,'2026-12-18 03:10:46','2026-12-18 03:10:46',2);
/*!40000 ALTER TABLE `employees` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `resources`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `resources` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sku` varchar(12) NOT NULL,
  `name` varchar(100) NOT NULL,
  `opening_stock` int NOT NULL,
  `available` int NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `resources_chk_1` CHECK ((`available` <= `opening_stock`))
) ENGINE=InnoDB AUTO_INCREMENT=104 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `resources` WRITE;
/*!40000 ALTER TABLE `resources` DISABLE KEYS */;
INSERT INTO `resources` VALUES (101,'MON','Monitor',3,3),(102,'HUB','USB Hub',0,0),(103,'KEY','Keyboard',10,8);
/*!40000 ALTER TABLE `resources` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `requests` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `employee_id` bigint NOT NULL,
  `resource_id` bigint NOT NULL,
  `quantity` int NOT NULL,
  `purpose` varchar(200) NOT NULL,
  `status` varchar(16) DEFAULT 'PENDING',
  `submitted_at` timestamp(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
  `decided_at` timestamp(6) NULL DEFAULT NULL,
  `decided_by` int DEFAULT NULL,
  `reason` varchar(200) DEFAULT NULL,
  `pending_marker` int GENERATED ALWAYS AS (if((`status` = _utf8mb4'PENDING'),1,NULL)) VIRTUAL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `pending` (`employee_id`,`resource_id`,`pending_marker`),
  KEY `resource_id` (`resource_id`),
  CONSTRAINT `requests_ibfk_1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`),
  CONSTRAINT `requests_ibfk_2` FOREIGN KEY (`resource_id`) REFERENCES `resources` (`id`),
  CONSTRAINT `requests_chk_1` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `requests` WRITE;
/*!40000 ALTER TABLE `requests` DISABLE KEYS */;
INSERT INTO `requests` (`id`, `employee_id`, `resource_id`, `quantity`, `purpose`, `status`, `submitted_at`, `decided_at`, `decided_by`, `reason`) VALUES (1,11,101,1,'Second screen','PENDING','2026-06-15 01:00:00.000000',NULL,NULL,NULL),(2,12,103,2,'New starters','APPROVED','2026-06-15 01:05:00.000000','2026-06-15 02:00:00.000000',21,NULL),(3,11,103,1,'Spare','REJECTED','2026-06-15 01:10:00.000000','2026-06-15 02:05:00.000000',21,'Not needed this quarter');
/*!40000 ALTER TABLE `requests` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

