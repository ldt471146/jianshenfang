-- MySQL dump 10.13  Distrib 8.0.27, for Win64 (x86_64)
--
-- Host: localhost    Database: gym_management
-- ------------------------------------------------------
-- Server version	8.0.27

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `gym_management`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `gym_management` /*!40100 DEFAULT CHARACTER SET utf8 */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `gym_management`;

--
-- Table structure for table `announcement`
--

DROP TABLE IF EXISTS `announcement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL,
  `content` text NOT NULL,
  `pinned` tinyint(1) NOT NULL DEFAULT '0',
  `published_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `announcement`
--

LOCK TABLES `announcement` WRITE;
/*!40000 ALTER TABLE `announcement` DISABLE KEYS */;
INSERT INTO `announcement` VALUES (1,'清明节营业时间调整','节日期间营业时间调整为 09:00 - 20:00，请提前预约课程。',1,'2026-03-30 06:09:46','2026-03-30 06:01:41','2026-03-30 06:01:41'),(4,'周末闭关维修','周末因为某些原因要闭关维修',1,'2026-03-31 06:57:34','2026-03-31 06:57:34','2026-03-31 06:57:34'),(5,'111','111111',1,'2026-03-31 08:34:21','2026-03-31 08:34:21','2026-03-31 08:34:21');
/*!40000 ALTER TABLE `announcement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `coach`
--

DROP TABLE IF EXISTS `coach`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coach` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `specialty` varchar(100) DEFAULT NULL,
  `level` varchar(50) DEFAULT NULL,
  `intro` varchar(500) DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coach`
--

LOCK TABLES `coach` WRITE;
/*!40000 ALTER TABLE `coach` DISABLE KEYS */;
INSERT INTO `coach` VALUES (1,'李教练','13900000000','力量训练','高级私教','专注会员训练体验与训练计划落地。',1,'2026-03-30 06:01:41','2026-03-31 05:31:36',6),(2,'王教练','13900000000','有氧塑形','团课明星','专注会员训练体验与训练计划落地。',1,'2026-03-30 06:01:41','2026-03-31 05:31:36',7),(3,'周教练','13900000000','瑜伽拉伸','康复教练','专注会员训练体验与训练计划落地。',1,'2026-03-30 06:01:41','2026-03-31 05:31:36',8);
/*!40000 ALTER TABLE `coach` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course`
--

DROP TABLE IF EXISTS `course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `coach_id` bigint NOT NULL,
  `start_time` timestamp NOT NULL,
  `end_time` timestamp NOT NULL,
  `location` varchar(100) NOT NULL,
  `capacity` int NOT NULL,
  `booked_count` int NOT NULL DEFAULT '0',
  `description` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `creator_user_id` bigint DEFAULT NULL,
  `approval_status` varchar(20) NOT NULL DEFAULT 'APPROVED',
  `review_by` bigint DEFAULT NULL,
  `review_time` timestamp NULL DEFAULT NULL,
  `review_remark` varchar(255) DEFAULT NULL,
  `charge_type` varchar(20) NOT NULL DEFAULT 'FREE',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id`),
  KEY `fk_course_coach` (`coach_id`),
  CONSTRAINT `fk_course_coach` FOREIGN KEY (`coach_id`) REFERENCES `coach` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course`
--

LOCK TABLES `course` WRITE;
/*!40000 ALTER TABLE `course` DISABLE KEYS */;
INSERT INTO `course` VALUES (1,'晨间燃脂训练营',1,'2026-03-31 11:00:00','2026-03-31 12:00:00','A馆团课室',20,1,'高效热身与燃脂循环','2026-03-30 06:01:41','2026-03-31 08:30:37',NULL,'APPROVED',NULL,NULL,NULL,'FREE',0.00),(2,'核心塑形课',2,'2026-04-01 11:00:00','2026-04-01 12:00:00','B馆训练区',18,0,'针对腰腹核心的系统训练','2026-03-30 06:01:41','2026-03-30 06:01:41',NULL,'APPROVED',NULL,NULL,NULL,'FREE',0.00),(3,'晚间舒展瑜伽',3,'2026-04-02 11:00:00','2026-04-02 12:00:00','静心教室',25,0,'缓解久坐疲劳，提升柔韧性','2026-03-30 06:01:41','2026-03-31 05:05:27',NULL,'APPROVED',NULL,NULL,NULL,'FREE',0.00),(6,'马拉松专业训练',1,'2026-03-31 16:00:00','2026-04-01 16:00:00','体育馆A',20,2,'想要专业的马拉松你就来','2026-03-31 06:15:25','2026-03-31 06:54:30',6,'APPROVED',1,'2026-03-31 06:15:46',NULL,'FREE',0.00),(7,'仰卧起坐',1,'2026-03-31 16:00:00','2026-05-13 16:00:00','体育馆B',21,1,'来吧','2026-03-31 06:55:41','2026-03-31 08:30:34',6,'APPROVED',1,'2026-03-31 06:56:25',NULL,'FREE',0.00),(8,'跑步',1,'2026-03-31 16:00:00','2026-04-01 16:00:00','体育馆1',20,0,'','2026-03-31 08:32:12','2026-03-31 08:32:22',6,'APPROVED',1,'2026-03-31 08:32:22',NULL,'PAID',9999.00);
/*!40000 ALTER TABLE `course` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_booking`
--

DROP TABLE IF EXISTS `course_booking`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course_booking` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `course_id` bigint NOT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `cancelled_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`,`course_id`),
  KEY `fk_booking_course` (`course_id`),
  CONSTRAINT `fk_booking_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`),
  CONSTRAINT `fk_booking_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_booking`
--

LOCK TABLES `course_booking` WRITE;
/*!40000 ALTER TABLE `course_booking` DISABLE KEYS */;
INSERT INTO `course_booking` VALUES (3,2,3,'CANCELLED','2026-03-31 05:05:20','2026-03-31 05:05:27'),(4,2,1,'CANCELLED','2026-03-31 06:00:47','2026-03-31 06:07:22'),(5,3,6,'BOOKED','2026-03-31 06:16:50',NULL);
/*!40000 ALTER TABLE `course_booking` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membership_card`
--

DROP TABLE IF EXISTS `membership_card`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_card` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `membership_type` varchar(20) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `status` varchar(20) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `remark` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `fk_membership_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membership_card`
--

LOCK TABLES `membership_card` WRITE;
/*!40000 ALTER TABLE `membership_card` DISABLE KEYS */;
INSERT INTO `membership_card` VALUES (1,2,'YEAR','2026-03-25','2027-06-30','ACTIVE',1299.00,'系统初始化会员','2026-03-30 06:01:41','2026-03-31 04:52:15'),(5,3,'MONTH','2026-03-31','2026-04-30','ACTIVE',99.00,'会员升级审批通过','2026-03-31 06:16:33','2026-03-31 06:16:33');
/*!40000 ALTER TABLE `membership_card` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membership_payment`
--

DROP TABLE IF EXISTS `membership_payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_payment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `card_id` bigint NOT NULL,
  `payment_type` varchar(20) NOT NULL,
  `membership_type` varchar(20) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_payment_user` (`user_id`),
  KEY `fk_payment_card` (`card_id`),
  CONSTRAINT `fk_payment_card` FOREIGN KEY (`card_id`) REFERENCES `membership_card` (`id`),
  CONSTRAINT `fk_payment_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membership_payment`
--

LOCK TABLES `membership_payment` WRITE;
/*!40000 ALTER TABLE `membership_payment` DISABLE KEYS */;
INSERT INTO `membership_payment` VALUES (1,2,1,'OPEN','YEAR',1299.00,'2026-03-25','2027-03-30','2026-03-30 06:01:41'),(5,2,1,'RENEW','YEAR',399.00,'2027-03-30','2027-06-30','2026-03-31 04:52:15'),(7,3,5,'OPEN','MONTH',99.00,'2026-03-31','2026-04-30','2026-03-31 06:16:33');
/*!40000 ALTER TABLE `membership_payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membership_plan`
--

DROP TABLE IF EXISTS `membership_plan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `membership_type` varchar(20) NOT NULL,
  `duration_days` int NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `description` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membership_plan`
--

LOCK TABLES `membership_plan` WRITE;
/*!40000 ALTER TABLE `membership_plan` DISABLE KEYS */;
INSERT INTO `membership_plan` VALUES (1,'周卡','WEEK',7,59.00,1,'适合短期体验与轻度训练','2026-03-31 08:04:48','2026-03-31 08:04:48'),(2,'月卡','MONTH',30,199.00,1,'适合日常规律训练用户','2026-03-31 08:04:48','2026-03-31 08:04:48'),(3,'年卡','YEAR',365,999.00,1,'适合长期健身会员','2026-03-31 08:04:48','2026-03-31 08:04:48'),(4,'福利月卡','MONTH',30,129.00,1,'搞活动了','2026-03-31 08:33:27','2026-03-31 08:33:36');
/*!40000 ALTER TABLE `membership_plan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membership_upgrade_request`
--

DROP TABLE IF EXISTS `membership_upgrade_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membership_upgrade_request` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `membership_type` varchar(20) NOT NULL,
  `duration_months` int NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `payment_channel_mock` varchar(30) DEFAULT NULL,
  `payment_reference` varchar(100) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `review_by` bigint DEFAULT NULL,
  `review_time` timestamp NULL DEFAULT NULL,
  `review_remark` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `plan_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_membership_request_user` (`user_id`),
  KEY `fk_membership_request_review_user` (`review_by`),
  CONSTRAINT `fk_membership_request_review_user` FOREIGN KEY (`review_by`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_membership_request_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membership_upgrade_request`
--

LOCK TABLES `membership_upgrade_request` WRITE;
/*!40000 ALTER TABLE `membership_upgrade_request` DISABLE KEYS */;
INSERT INTO `membership_upgrade_request` VALUES (2,3,'MONTH',1,99.00,'MOCK_ALIPAY','MOCK-1774937779947','APPROVED',1,'2026-03-31 06:16:33',NULL,'2026-03-31 06:16:20','2026-03-31 06:16:33',NULL);
/*!40000 ALTER TABLE `membership_upgrade_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `real_name` varchar(50) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `gender` varchar(10) DEFAULT NULL,
  `role` varchar(20) NOT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$gGnevydXn12FJ8HCrks7quiz40UHosGVHXXKkVkDyNn7mGhSGEucK','管理员','13800000000',NULL,NULL,'ADMIN',1,'2026-03-30 06:01:40','2026-03-30 06:01:40'),(2,'member','$2a$10$6Ey.WIBYCdVaLqpdjdJU1O1pTc2JpEiVP/sW3rvKKlqVtxaX7Iy8G','会员用户','13800000002',NULL,NULL,'USER',1,'2026-03-30 06:01:41','2026-03-30 06:01:41'),(3,'user01','$2a$10$Az7UqQXH9VCNv.1K2GNjpuETO2fHGIyOCxeaLFMkXuTOwLiV8Xhhq','普通用户','13800000003',NULL,NULL,'USER',1,'2026-03-30 06:01:41','2026-03-30 06:01:41'),(6,'coach01','$2a$10$26mrwRUccv2oL6T1DfmKBO1wzZ4g92cXTKyaRaw026z0V8zUW44g6','李教练','13900001001',NULL,NULL,'COACH',1,'2026-03-31 05:31:36','2026-03-31 05:31:36'),(7,'coach02','$2a$10$CLvpFqBy3.tWezFNVpVxW./wqmihJGr3iNUXysC9oTX58qq0mYFO.','王教练','13900001002',NULL,NULL,'COACH',1,'2026-03-31 05:31:36','2026-03-31 05:31:36'),(8,'coach03','$2a$10$wwDI67AWG4ZoV5p6P1qbb.9/0Mb5/iV39PZAX66oy1ezW2BYZRg9a','周教练','13900001003',NULL,NULL,'COACH',1,'2026-03-31 05:31:36','2026-03-31 05:31:36');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-31 18:03:43
