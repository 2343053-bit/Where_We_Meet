-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: where_we_meet
-- ------------------------------------------------------
-- Server version	8.0.46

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

--
-- Current Database: `where_we_meet`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `where_we_meet` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `where_we_meet`;

--
-- Table structure for table `friendship`
--

DROP TABLE IF EXISTS `friendship`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `friendship` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `accepted` bit(1) NOT NULL,
  `receiver_id` varchar(255) NOT NULL,
  `requester_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKhypmsg9f5tn2mycuyrogvuup9` (`receiver_id`),
  KEY `FK1fq87087ad80pvf2p7akdkck9` (`requester_id`),
  CONSTRAINT `FK1fq87087ad80pvf2p7akdkck9` FOREIGN KEY (`requester_id`) REFERENCES `member` (`id`),
  CONSTRAINT `FKhypmsg9f5tn2mycuyrogvuup9` FOREIGN KEY (`receiver_id`) REFERENCES `member` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `friendship`
--

LOCK TABLES `friendship` WRITE;
/*!40000 ALTER TABLE `friendship` DISABLE KEYS */;
INSERT INTO `friendship` VALUES (2,_binary '','student2','student1'),(3,_binary '','student3','student1'),(4,_binary '','student4','student1'),(5,_binary '','student3','student2'),(6,_binary '','student4','student2'),(7,_binary '','student4','student3');
/*!40000 ALTER TABLE `friendship` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `landmark`
--

DROP TABLE IF EXISTS `landmark`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `landmark` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `landmark`
--

LOCK TABLES `landmark` WRITE;
/*!40000 ALTER TABLE `landmark` DISABLE KEYS */;
INSERT INTO `landmark` VALUES (2,'서울 용산구 한강대로 405',37.5548375992165,126.971732581232,'서울역'),(3,'경기 수원시 팔달구 덕영대로 924',37.2655920786365,127.000179930083,'수원역'),(4,'경기 평택시 경기대로 777',36.9906,127.0852,'평택지제역'),(5,'강원 춘천시 공지로 591',37.8845,127.7167,'춘천역'),(6,'강원 원주시 북원로 1860',37.3182,127.9197,'원주역'),(7,'강원 강릉시 용지로 176',37.7637,128.8996,'강릉역'),(8,'충남 아산시 배방읍 희망로 100',36.7945,127.1046,'천안아산역'),(9,'충북 청주시 흥덕구 오송읍 오송가락로 123',36.6202,127.3275,'오송역'),(10,'대전 동구 중앙로 215',36.3323,127.4342,'대전역'),(11,'전북 익산시 익산대로 153',35.9466,126.946,'익산역'),(12,'전북 전주시 덕진구 동부대로 680',35.8497,127.1617,'전주역'),(13,'광주 광산구 상무대로 201',35.1378,126.7914,'광주송정역'),(14,'전남 목포시 영산로 98',34.7911,126.3866,'목포역'),(15,'전남 순천시 팔마로 135',34.9459,127.5034,'순천역'),(16,'전남 여수시 망양로 2',34.753,127.748,'여수엑스포역'),(17,'대구 동구 동대구로 550',35.8793,128.6286,'동대구역'),(18,'경북 김천시 남면 혁신1로 51',36.1137,128.1812,'김천구미역'),(19,'경북 안동시 경동로 122-16',36.5658,128.7111,'안동역'),(20,'경북 영주시 선비로 64',36.811,128.624,'영주역'),(21,'경북 포항시 북구 흥해읍 포항역로 1',36.0716,129.3428,'포항역'),(22,'경북 경주시 건천읍 신경주역로 80',35.7983,129.1386,'신경주역'),(23,'부산 동구 중앙대로 206',35.1151,129.0422,'부산역'),(24,'울산 울주군 삼남읍 울산역로 177',35.5512,129.1386,'울산역'),(25,'경남 창원시 의창구 상남로 381',35.2385,128.6935,'창원중앙역'),(26,'경남 진주시 진주역로 130',35.149,128.1168,'진주역'),(27,'제주 제주시 공항로 2',33.507,126.493,'제주국제공항'),(28,'충북 충주시 충원대로 539',36.9758631538888,127.909112018655,'충주역'),(29,'충북 제천시 의림대로 1',37.1290456885255,128.203236987442,'제천'),(30,'전북특별자치도 정읍시 서부산업도로 305',35.5754841690656,126.842377584782,'정읍역'),(31,'전북특별자치도 남원시 교룡로 71',35.4112340368782,127.361395171277,'남원역');
/*!40000 ALTER TABLE `landmark` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `member`
--

DROP TABLE IF EXISTS `member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member` (
  `id` varchar(255) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `nickname` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `phone_number` varchar(255) DEFAULT NULL,
  `profile_image_path` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `member`
--

LOCK TABLES `member` WRITE;
/*!40000 ALTER TABLE `member` DISABLE KEYS */;
INSERT INTO `member` VALUES ('admin','','admin@gmail.com','administrator','$2a$10$YR90B9yFb4pFE9QCe6mvM./iSyMOlS7VpZ3f27y3UEGGoWiBGCoie','010-2345-6789',NULL,'관리자'),('student1','부산 사하구 낙동대로550번길 37','example1@example.com','홍길동','$2a$10$jKTWkPkiw2q.0a5fCXWlD.B81X.DrdmElI40SOWKqacZpKoBzpNH6','010-1234-1234',NULL,'홍길동'),('student2','부산 남구 수영로 지하 324','example2@example.com','이순신','$2a$10$f7ya4OXlWSTU84t6mV8HiO.1zCTwRRz6le7cffgPR0xx2StgUHwPG','010-5678-5678',NULL,'이순신'),('student3','부산 금정구 금강로279번길 91','example3@example.com','김홍도','$2a$10$FLe4vN1U5axrygiA3vt61.t77ddA2tPsQuqxyKLHr2ZntSsi02UnC','010-2345-2345',NULL,'김홍도'),('student4','서울 마포구 새창로 7','example4@example.com','척춘경','$2a$10$xhrLLTNCY1HadkuIZjnvxeyDum0EayRDwWjVI3V2seaNlnMea5laW','010-4321-4321',NULL,'척춘경');
/*!40000 ALTER TABLE `member` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-10 16:33:31
