-- MySQL dump 10.13  Distrib 5.7.17, for Win64 (x86_64)
-- DATOS FICTICIOS SOLO PARA PRUEBAS (sin información personal real).
-- Usuarios de ejemplo:
--   Alumno (no becado) -> codigo 0000000001 / clave 0000000001 (solo app Android)
--   Alumno (becado)    -> codigo 0000000002 / clave 0000000002 (solo app Android)
--   Secretaria         -> codigo 12345678   / clave 12345678   (solo app Android)
--   Validador          -> codigo 11223344   / clave 11223344   (solo app Android)
--   Administrador      -> codigo 87654321   / clave 87654321   (solo panel web)
-- El menu y las compras usan CURDATE() para que las pruebas funcionen
-- el mismo dia en que se importe el dump.
--
-- Host: localhost    Database: comedor
-- ------------------------------------------------------
-- Server version	5.6.28-log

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
-- Table structure for table `alumnos`
--

DROP TABLE IF EXISTS `alumnos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `alumnos` (
  `alum_id` int(11) NOT NULL AUTO_INCREMENT,
  `usu_id` int(11) NOT NULL,
  `alum_nombres` varchar(100) DEFAULT NULL,
  `alum_apellido_pa` varchar(150) DEFAULT NULL,
  `alum_apellido_ma` varchar(150) DEFAULT NULL,
  `alum_codigo` varchar(20) NOT NULL,
  `alum_correo` varchar(100) DEFAULT NULL,
  `alum_celular` varchar(11) DEFAULT NULL,
  `alum_saldo` decimal(10,2) NOT NULL DEFAULT 0.00,
  `alum_beca` enum('si','no') NOT NULL DEFAULT 'no',
  PRIMARY KEY (`alum_id`),
  UNIQUE KEY `uk_alumnos_usuario` (`usu_id`),
  UNIQUE KEY `uk_alumnos_codigo` (`alum_codigo`),
  KEY `idx_alumnos_nombre` (`alum_nombres`,`alum_apellido_pa`,`alum_apellido_ma`),
  CONSTRAINT `fk_alumnos_usuario` FOREIGN KEY (`usu_id`) REFERENCES `usuario` (`usu_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `alumnos`
--

LOCK TABLES `alumnos` WRITE;
/*!40000 ALTER TABLE `alumnos` DISABLE KEYS */;
INSERT INTO `alumnos` (`alum_id`, `usu_id`, `alum_nombres`, `alum_apellido_pa`, `alum_apellido_ma`, `alum_codigo`, `alum_correo`, `alum_celular`, `alum_saldo`, `alum_beca`) VALUES
(1, 3, 'Ana', 'Perez', 'Lopez', '0000000001', 'ana.perez@example.com', '900000001', 10.00, 'no'),
(2, 4, 'Luis', 'Torres', 'Quispe', '0000000002', 'luis.torres@example.com', '900000004', 0.00, 'si');
/*!40000 ALTER TABLE `alumnos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `compra`
--

DROP TABLE IF EXISTS `compra`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `compra` (
  `comp_id` int(11) NOT NULL AUTO_INCREMENT,
  `comp_qr` varchar(64) DEFAULT NULL,
  `comp_fecha` date DEFAULT NULL,
  `comp_desayuno` enum('si','no') NOT NULL DEFAULT 'no',
  `comp_des_estado` enum('pendiente','usado','vencido') NOT NULL DEFAULT 'pendiente',
  `comp_des_validado_en` datetime DEFAULT NULL,
  `comp_des_validador_id` int(11) DEFAULT NULL,
  `comp_almuerzo` enum('si','no') DEFAULT NULL,
  `comp_alm_estado` enum('pendiente','usado','vencido') NOT NULL DEFAULT 'pendiente',
  `comp_alm_validado_en` datetime DEFAULT NULL,
  `comp_alm_validador_id` int(11) DEFAULT NULL,
  `comp_cena` enum('si','no') DEFAULT NULL,
  `comp_cen_estado` enum('pendiente','usado','vencido') NOT NULL DEFAULT 'pendiente',
  `comp_cen_validado_en` datetime DEFAULT NULL,
  `comp_cen_validador_id` int(11) DEFAULT NULL,
  `alum_id` int(11) NOT NULL,
  `menu_id` int(11) NOT NULL,
  PRIMARY KEY (`comp_id`),
  UNIQUE KEY `uk_compra_alumno_menu` (`alum_id`,`menu_id`),
  KEY `idx_compra_fecha` (`comp_fecha`),
  KEY `fk_alumnos_has_menu_menu1_idx` (`menu_id`),
  KEY `fk_alumnos_has_menu_alumnos_idx` (`alum_id`),
  CONSTRAINT `fk_compra_alumnos` FOREIGN KEY (`alum_id`) REFERENCES `alumnos` (`alum_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_compra_menu` FOREIGN KEY (`menu_id`) REFERENCES `menu` (`menu_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `compra`
--

LOCK TABLES `compra` WRITE;
/*!40000 ALTER TABLE `compra` DISABLE KEYS */;
INSERT INTO `compra` (`comp_id`, `comp_qr`, `comp_fecha`, `comp_desayuno`, `comp_almuerzo`, `comp_cena`, `alum_id`, `menu_id`) VALUES
(1, '####', CURDATE(), 'no', 'no', 'no', 1, 1);
/*!40000 ALTER TABLE `compra` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `menu`
--

DROP TABLE IF EXISTS `menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `menu` (
  `menu_id` int(11) NOT NULL AUTO_INCREMENT,
  `menu_fecha` date DEFAULT NULL,
  `menu_desayuno` varchar(100) DEFAULT NULL,
  `menu_des_cont` int(11) DEFAULT NULL,
  `menu_des_contbeca` int(11) DEFAULT NULL,
  `menu_alm_entrada` varchar(60) DEFAULT NULL,
  `menu_alm_postre` varchar(60) DEFAULT NULL,
  `menu_almuerzo` varchar(100) DEFAULT NULL,
  `menu_alm_bebida` varchar(60) DEFAULT NULL,
  `menu_alm_cont` int(11) DEFAULT NULL,
  `menu_alm_contbeca` int(11) DEFAULT NULL,
  `menu_cen_entrada` varchar(60) DEFAULT NULL,
  `menu_cen_postre` varchar(60) DEFAULT NULL,
  `menu_cena` varchar(100) DEFAULT NULL,
  `menu_cen_bebida` varchar(60) DEFAULT NULL,
  `menu_cen_cont` int(11) DEFAULT NULL,
  `menu_cen_contbeca` int(11) DEFAULT NULL,
  PRIMARY KEY (`menu_id`),
  UNIQUE KEY `uk_menu_fecha` (`menu_fecha`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `menu`
--

LOCK TABLES `menu` WRITE;
/*!40000 ALTER TABLE `menu` DISABLE KEYS */;
INSERT INTO `menu` (`menu_id`, `menu_fecha`, `menu_desayuno`, `menu_des_cont`, `menu_des_contbeca`, `menu_alm_entrada`, `menu_alm_postre`, `menu_almuerzo`, `menu_alm_bebida`, `menu_alm_cont`, `menu_alm_contbeca`, `menu_cen_entrada`, `menu_cen_postre`, `menu_cena`, `menu_cen_bebida`, `menu_cen_cont`, `menu_cen_contbeca`) VALUES
(1, CURDATE(), 'Avena con banana', 20, 5, 'Sopa de verduras', 'Gelatina', 'Arroz con pollo', 'Chicha morada', 20, 5, 'Caldo de gallina', 'Papaya', 'Tallarines con pollo', 'Refresco de limon', 20, 5);
/*!40000 ALTER TABLE `menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `configuracion_turnos`
--

DROP TABLE IF EXISTS `configuracion_turnos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `configuracion_turnos` (
  `turno` enum('desayuno','almuerzo','cena') NOT NULL,
  `habilitado` enum('si','no') NOT NULL DEFAULT 'si',
  `hora_inicio` time NOT NULL DEFAULT '07:00:00',
  `hora_fin` time NOT NULL DEFAULT '20:30:00',
  `precio` decimal(10,2) NOT NULL DEFAULT 5.00,
  `motivo` varchar(150) DEFAULT NULL,
  `actualizado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`turno`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `configuracion_turnos` WRITE;
/*!40000 ALTER TABLE `configuracion_turnos` DISABLE KEYS */;
INSERT INTO `configuracion_turnos` (`turno`, `habilitado`, `hora_inicio`, `hora_fin`, `precio`, `motivo`) VALUES
('desayuno', 'si', '07:00:00', '09:30:00', 2.50, NULL),
('almuerzo', 'si', '12:00:00', '14:30:00', 5.00, NULL),
('cena', 'si', '18:00:00', '20:30:00', 4.00, NULL);
/*!40000 ALTER TABLE `configuracion_turnos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock`
--

DROP TABLE IF EXISTS `stock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock` (
  `stoc_id` int(11) NOT NULL AUTO_INCREMENT,
  `stoc_periodo` varchar(45) DEFAULT NULL,
  `stoc_becados` int(11) DEFAULT NULL,
  PRIMARY KEY (`stoc_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock`
--

LOCK TABLES `stock` WRITE;
/*!40000 ALTER TABLE `stock` DISABLE KEYS */;
INSERT INTO `stock` (`stoc_id`, `stoc_periodo`, `stoc_becados`) VALUES
(1, CONCAT(YEAR(CURDATE()), '-I'), 5);
/*!40000 ALTER TABLE `stock` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `usu_id` int(11) NOT NULL AUTO_INCREMENT,
  `usu_nombre` varchar(100) DEFAULT NULL,
  `usu_apellido` varchar(150) DEFAULT NULL,
  `usu_direccion` varchar(150) DEFAULT NULL,
  `usu_celular` varchar(11) DEFAULT NULL,
  `usu_codigo_dni` varchar(20) NOT NULL,
  `usu_contrasena` varchar(255) NOT NULL,
  `usu_correo` varchar(100) DEFAULT NULL,
  `usu_rol` enum('alumno','secretaria','validador','administrador') NOT NULL DEFAULT 'alumno',
  `usu_estado` enum('activo','inactivo') NOT NULL DEFAULT 'activo',
  PRIMARY KEY (`usu_id`),
  UNIQUE KEY `uk_usuario_dni` (`usu_codigo_dni`),
  KEY `idx_usuario_rol_id` (`usu_rol`,`usu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` (`usu_id`, `usu_nombre`, `usu_apellido`, `usu_direccion`, `usu_celular`, `usu_codigo_dni`, `usu_contrasena`, `usu_correo`, `usu_rol`, `usu_estado`) VALUES
(1, 'Maria', 'Gomez Ruiz', 'Av. Central 123', '900000002', '12345678', '$2y$10$ZukHfq0215fr3DKGc9BWQOMewTlh6hPWjHHmn2qcZUz2lv2JAtQLu', 'maria.gomez@example.com', 'secretaria', 'activo'),
(2, 'Carlos', 'Mendoza Vega', 'Av. Universidad 450', '900000003', '87654321', '$2y$10$FMUH8/y.7moNQc.4IlrGGeDEOOmDfNSqGXsqmoFwDuQPmUUB6mQ7W', 'admin@example.com', 'administrador', 'activo'),
(3, 'Ana', 'Perez Lopez', NULL, '900000001', '0000000001', '$2y$10$uRjef36BmW2PRKR6BlZtbeCfVxYpPUn8pp0tzqkCw/KKW2WbJTnNa', 'ana.perez@example.com', 'alumno', 'activo'),
(4, 'Luis', 'Torres Quispe', NULL, '900000004', '0000000002', '$2y$10$ri.Dthga3CqQUSrg4kV2FO.I0d5hJGDr7Xh9p0m0901DJJB9Y3SWG', 'luis.torres@example.com', 'alumno', 'activo'),
(5, 'Jorge', 'Navarro Cruz', 'Comedor Universitario', '900000005', '11223344', '$2y$10$MCoqmNcEPRNd0cXqD.NtyeBbFLR4jRAut/rDdZtkQcWJMuh4uvMqq', 'validador@example.com', 'validador', 'activo');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimientos_saldo`
--

DROP TABLE IF EXISTS `movimientos_saldo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimientos_saldo` (
  `mov_id` int(11) NOT NULL AUTO_INCREMENT,
  `alum_id` int(11) NOT NULL,
  `ejecutado_por_usu_id` int(11) DEFAULT NULL,
  `mov_tipo` enum('recarga','ajuste_manual','compra_desayuno','compra_almuerzo','compra_cena') NOT NULL,
  `mov_monto` decimal(10,2) NOT NULL,
  `mov_saldo_anterior` decimal(10,2) NOT NULL,
  `mov_saldo_nuevo` decimal(10,2) NOT NULL,
  `mov_observacion` varchar(200) DEFAULT NULL,
  `mov_fecha` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`mov_id`),
  KEY `idx_mov_alum_fecha` (`alum_id`,`mov_fecha`,`mov_id`),
  KEY `idx_mov_ejecutor_fecha` (`ejecutado_por_usu_id`,`mov_fecha`),
  KEY `idx_mov_tipo_fecha` (`mov_tipo`,`mov_fecha`),
  KEY `idx_mov_fecha` (`mov_fecha`),
  CONSTRAINT `fk_movimientos_alumno` FOREIGN KEY (`alum_id`) REFERENCES `alumnos` (`alum_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_movimientos_usuario` FOREIGN KEY (`ejecutado_por_usu_id`) REFERENCES `usuario` (`usu_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `movimientos_saldo` WRITE;
/*!40000 ALTER TABLE `movimientos_saldo` DISABLE KEYS */;
INSERT INTO `movimientos_saldo` (`mov_id`, `alum_id`, `ejecutado_por_usu_id`, `mov_tipo`, `mov_monto`, `mov_saldo_anterior`, `mov_saldo_nuevo`, `mov_observacion`) VALUES
(1, 1, 1, 'recarga', 10.00, 0.00, 10.00, 'Saldo inicial de prueba en caja');
/*!40000 ALTER TABLE `movimientos_saldo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recuperacion_claves`
--

DROP TABLE IF EXISTS `recuperacion_claves`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `recuperacion_claves` (
  `rec_id` int(11) NOT NULL AUTO_INCREMENT,
  `usu_id` int(11) NOT NULL,
  `generado_por_admin_id` int(11) DEFAULT NULL,
  `rec_codigo_hash` varchar(64) NOT NULL,
  `rec_expira_en` datetime NOT NULL,
  `rec_intentos` tinyint(4) NOT NULL DEFAULT 0,
  `rec_usado_en` datetime DEFAULT NULL,
  `rec_creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`rec_id`),
  KEY `idx_rec_usu_estado` (`usu_id`,`rec_usado_en`,`rec_expira_en`),
  KEY `fk_recuperacion_admin` (`generado_por_admin_id`),
  CONSTRAINT `fk_recuperacion_usuario` FOREIGN KEY (`usu_id`) REFERENCES `usuario` (`usu_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_recuperacion_admin` FOREIGN KEY (`generado_por_admin_id`) REFERENCES `usuario` (`usu_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping events for database 'comedor'
--

--
-- Dumping routines for database 'comedor'
--
SET NAMES utf8mb4;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_becados_desayuno` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_becados_desayuno`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_desayuno='si' and a.alum_beca='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_compra_desayuno` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_compra_desayuno`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_desayuno='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_nobecados_desayuno` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_nobecados_desayuno`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_desayuno='si' and a.alum_beca='no');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_becados_almuerzo` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_becados_almuerzo`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_almuerzo='si' and a.alum_beca='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_becados_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_becados_cena`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_cena='si' and a.alum_beca='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_compra_almuerzo` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_compra_almuerzo`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_almuerzo='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_compra_almuerzo_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_compra_almuerzo_cena`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_cena='si' and c.comp_almuerzo='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_compra_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_compra_cena`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_cena='si');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_nobecados_almuerzo` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_nobecados_almuerzo`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_almuerzo='si' and a.alum_beca='no');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_nobecados_almu_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_nobecados_almu_cena`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_almuerzo='si' and c.comp_cena='si' and a.alum_beca='no');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `cantidad_nobecados_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER FUNCTION `cantidad_nobecados_cena`() RETURNS int(11) READS SQL DATA
BEGIN
RETURN (select count(*) from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_cena='si' and a.alum_beca='no');
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `editar_menu` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `editar_menu`(IN `fecha` DATE, IN `desayuno` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almen` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
 IN `almpostre` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almuerzo` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almbeb` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
 IN `cenaen` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cenapos` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cena` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cenabeb` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, in menuid int)
BEGIN
UPDATE `menu`
SET
`menu_fecha` = fecha,
`menu_desayuno` = desayuno,
`menu_alm_entrada` = almen,
`menu_alm_postre` = almpostre,
`menu_almuerzo` = almuerzo,
`menu_alm_bebida` = almbeb,
`menu_cen_entrada` = cenaen,
`menu_cen_postre` = cenapos,
`menu_cena` = cena,
`menu_cen_bebida` = cenabeb
WHERE `menu_id` = menuid;
commit;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `generar_recarga` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `generar_recarga`(IN `alumcod` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `recarga` DECIMAL(10,2), IN `ejecutor_usu_id` INT)
BEGIN
declare idal int default null;
declare es_becado char(5) default null;
declare estado_usu varchar(15) default null;
declare saldo_anterior decimal(10,2) default 0.00;
declare recarga_norm decimal(10,2) default 0.00;
declare saldo_nuevo decimal(10,2) default 0.00;
declare continue handler for not found begin end;
declare exit handler for sqlexception begin
    rollback;
    select 'Error al procesar la recarga' mensaje;
end;

start transaction;

set recarga_norm = coalesce(round(recarga, 2), 0.00);

select a.alum_id, a.alum_beca, a.alum_saldo, u.usu_estado
into idal, es_becado, saldo_anterior, estado_usu
from alumnos a
inner join usuario u on u.usu_id = a.usu_id
where a.alum_codigo = alumcod
limit 1 for update;

if idal is null then
    rollback;
    select 'Alumno no encontrado' mensaje;
elseif estado_usu <> 'activo' then
    rollback;
    select 'Cuenta de alumno inactiva' mensaje;
elseif recarga is null or recarga_norm <= 0 then
    rollback;
    select 'Monto de recarga inválido' mensaje;
elseif es_becado='no' then
    set saldo_nuevo = round(saldo_anterior + recarga_norm, 2);
    UPDATE `alumnos` SET `alum_saldo` = saldo_nuevo WHERE `alum_id` = idal;
    INSERT INTO `movimientos_saldo` (`alum_id`, `ejecutado_por_usu_id`, `mov_tipo`, `mov_monto`, `mov_saldo_anterior`, `mov_saldo_nuevo`, `mov_observacion`)
    VALUES (idal, ejecutor_usu_id, 'recarga', recarga_norm, saldo_anterior, saldo_nuevo, concat('Recarga de saldo en ventanilla de Secretaría (S/ ', cast(recarga_norm as char), ')'));
    commit;
    select concat('Usted recargó S/ ', cast(recarga_norm as char), ' a su cuenta') mensaje;
else
    rollback;
    select 'Alumno es becado' mensaje;
end if;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `list_consumo_almuerzo_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `list_consumo_almuerzo_cena`()
BEGIN
select a.alum_codigo, concat(a.alum_nombres,' ',a.alum_apellido_pa,' ', a.alum_apellido_ma) alumno from alumnos a, compra c, menu m
where a.alum_id=c.alum_id and m.menu_id=c.menu_id
and c.comp_fecha=date(now()) and c.comp_cena='si';
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `registrar_alumno` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `registrar_alumno`(IN `n` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `ap` VARCHAR(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `am` VARCHAR(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cod` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cor` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `celular` VARCHAR(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `beca` ENUM('si','no') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci)
BEGIN
declare existe int default 0;
declare nuevo_usu_id int default 0;
declare exit handler for sqlexception begin
    rollback;
    select 'Error al registrar el alumno' mensaje;
end;

select count(*) into existe from usuario where usu_codigo_dni = cod;

if existe > 0 then
    select 'Ya existe un usuario registrado con ese código' mensaje;
else
    start transaction;
    INSERT INTO `usuario`
    (`usu_nombre`, `usu_apellido`, `usu_celular`, `usu_codigo_dni`, `usu_contrasena`, `usu_correo`, `usu_rol`, `usu_estado`)
    VALUES
    (n, trim(concat(ap, ' ', am)), celular, cod, cod, cor, 'alumno', 'activo');
    set nuevo_usu_id = last_insert_id();

    INSERT INTO `alumnos`
    (`usu_id`, `alum_nombres`, `alum_apellido_pa`, `alum_apellido_ma`, `alum_codigo`, `alum_correo`, `alum_celular`, `alum_saldo`, `alum_beca`)
    VALUES
    (nuevo_usu_id, n, ap, am, cod, cor, celular, 0.00, beca);
    commit;
    select 'El registro se registro correctamente' mensaje;
end if;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `registrar_compra_almuerzo` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `registrar_compra_almuerzo`(IN `alumcod` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci)
BEGIN
declare idal int default null;
declare usuid int default null;
declare menuid int default null;
declare compid int default null;
declare becado char(5) default null;
declare estado_usu varchar(15) default null;
declare saldo decimal(10,2) default 0.00;
declare stock_reg int default 0;
declare stock_beca int default 0;
declare ya_almuerzo char(5) default null;
declare turno_habilitado char(5) default 'si';
declare turno_motivo varchar(150) default null;
declare turno_hora_fin time default '23:59:59';
declare turno_precio decimal(10,2) default 5.00;
declare saldo_nuevo decimal(10,2) default 0.00;
declare qr_token varchar(64) default null;
declare continue handler for not found begin end;
declare exit handler for sqlexception begin
    rollback;
    select 'Error al procesar la compra' mensaje;
end;

start transaction;

select habilitado, motivo, hora_fin, precio into turno_habilitado, turno_motivo, turno_hora_fin, turno_precio
from configuracion_turnos where turno = 'almuerzo' limit 1;
set turno_precio = coalesce(turno_precio, 5.00);

select a.alum_id, a.usu_id, a.alum_beca, a.alum_saldo, u.usu_estado
into idal, usuid, becado, saldo, estado_usu
from alumnos a
inner join usuario u on u.usu_id = a.usu_id
where a.alum_codigo=alumcod limit 1 for update;

select menu_id, menu_alm_cont, menu_alm_contbeca into menuid, stock_reg, stock_beca
from menu where menu_fecha=curdate() limit 1 for update;

if turno_habilitado <> 'si' then
    rollback;
    select coalesce(nullif(trim(turno_motivo), ''), 'Turno deshabilitado por el administrador') mensaje;
elseif curtime() > turno_hora_fin then
    rollback;
    select concat('El horario de almuerzo finalizó a las ', TIME_FORMAT(turno_hora_fin, '%H:%i')) mensaje;
elseif idal is null then
    rollback;
    select 'Alumno no encontrado' mensaje;
elseif estado_usu <> 'activo' then
    rollback;
    select 'Cuenta de alumno inactiva' mensaje;
elseif menuid is null then
    rollback;
    select 'No hay menú registrado para hoy' mensaje;
else
    select comp_id, comp_almuerzo into compid, ya_almuerzo
    from compra where alum_id=idal and menu_id=menuid and comp_fecha=curdate() limit 1 for update;

    set qr_token = UPPER(SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16));

    if ya_almuerzo = 'si' then
        rollback;
        select 'Usted ya compró su almuerzo' mensaje;
    elseif becado = 'si' then
        if stock_beca is null or stock_beca <= 0 then
            rollback;
            select 'Sin stock disponible' mensaje;
        else
            if compid is null then
                INSERT INTO `compra` (`comp_qr`,`comp_fecha`,`comp_desayuno`,`comp_almuerzo`,`comp_cena`,`alum_id`,`menu_id`)
                VALUES (qr_token,curdate(),'no','si','no',idal,menuid);
            else
                UPDATE `compra`
                SET `comp_almuerzo` = 'si',
                    `comp_qr` = COALESCE(NULLIF(NULLIF(`comp_qr`, '####'), ''), qr_token)
                WHERE `comp_id` = compid;
            end if;
            UPDATE `menu` SET `menu_alm_contbeca` = (menu_alm_contbeca-1) WHERE `menu_id` = menuid;
            commit;
            select 'Compra exitosa' mensaje;
        end if;
    else
        if saldo is null or saldo < turno_precio then
            rollback;
            select concat('Saldo insuficiente (requiere S/ ', cast(turno_precio as char), ')') mensaje;
        elseif stock_reg is null or stock_reg <= 0 then
            rollback;
            select 'Sin stock disponible' mensaje;
        else
            if compid is null then
                INSERT INTO `compra` (`comp_qr`,`comp_fecha`,`comp_desayuno`,`comp_almuerzo`,`comp_cena`,`alum_id`,`menu_id`)
                VALUES (qr_token,curdate(),'no','si','no',idal,menuid);
            else
                UPDATE `compra`
                SET `comp_almuerzo` = 'si',
                    `comp_qr` = COALESCE(NULLIF(NULLIF(`comp_qr`, '####'), ''), qr_token)
                WHERE `comp_id` = compid;
            end if;
            set saldo_nuevo = round(saldo - turno_precio, 2);
            UPDATE `alumnos` SET `alum_saldo` = saldo_nuevo WHERE `alum_id` = idal;
            UPDATE `menu` SET `menu_alm_cont` = (menu_alm_cont-1) WHERE `menu_id` = menuid;
            INSERT INTO `movimientos_saldo` (`alum_id`, `ejecutado_por_usu_id`, `mov_tipo`, `mov_monto`, `mov_saldo_anterior`, `mov_saldo_nuevo`, `mov_observacion`)
            VALUES (idal, usuid, 'compra_almuerzo', -turno_precio, saldo, saldo_nuevo, concat('Compra de ticket de almuerzo (S/ ', cast(turno_precio as char), ')'));
            commit;
            select 'Compra exitosa' mensaje;
        end if;
    end if;
end if;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `registrar_compra_cena` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `registrar_compra_cena`(IN `alumcod` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci)
BEGIN
declare idal int default null;
declare usuid int default null;
declare menuid int default null;
declare compid int default null;
declare becado char(5) default null;
declare estado_usu varchar(15) default null;
declare saldo decimal(10,2) default 0.00;
declare stock_reg int default 0;
declare stock_beca int default 0;
declare ya_cena char(5) default null;
declare turno_habilitado char(5) default 'si';
declare turno_motivo varchar(150) default null;
declare turno_hora_fin time default '23:59:59';
declare turno_precio decimal(10,2) default 4.00;
declare saldo_nuevo decimal(10,2) default 0.00;
declare qr_token varchar(64) default null;
declare continue handler for not found begin end;
declare exit handler for sqlexception begin
    rollback;
    select 'Error al procesar la compra' mensaje;
end;

start transaction;

select habilitado, motivo, hora_fin, precio into turno_habilitado, turno_motivo, turno_hora_fin, turno_precio
from configuracion_turnos where turno = 'cena' limit 1;
set turno_precio = coalesce(turno_precio, 4.00);

select a.alum_id, a.usu_id, a.alum_beca, a.alum_saldo, u.usu_estado
into idal, usuid, becado, saldo, estado_usu
from alumnos a
inner join usuario u on u.usu_id = a.usu_id
where a.alum_codigo=alumcod limit 1 for update;

select menu_id, menu_cen_cont, menu_cen_contbeca into menuid, stock_reg, stock_beca
from menu where menu_fecha=curdate() limit 1 for update;

if turno_habilitado <> 'si' then
    rollback;
    select coalesce(nullif(trim(turno_motivo), ''), 'Turno deshabilitado por el administrador') mensaje;
elseif curtime() > turno_hora_fin then
    rollback;
    select concat('El horario de cena finalizó a las ', TIME_FORMAT(turno_hora_fin, '%H:%i')) mensaje;
elseif idal is null then
    rollback;
    select 'Alumno no encontrado' mensaje;
elseif estado_usu <> 'activo' then
    rollback;
    select 'Cuenta de alumno inactiva' mensaje;
elseif menuid is null then
    rollback;
    select 'No hay menú registrado para hoy' mensaje;
else
    select comp_id, comp_cena into compid, ya_cena
    from compra where comp_fecha=curdate() and menu_id=menuid and alum_id=idal limit 1 for update;

    set qr_token = UPPER(SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16));

    if ya_cena = 'si' then
        rollback;
        select 'Usted ya compró cena' mensaje;
    elseif becado = 'si' then
        if stock_beca is null or stock_beca <= 0 then
            rollback;
            select 'Sin stock disponible' mensaje;
        else
            if compid is null then
                INSERT INTO `compra`(`comp_qr`,`comp_fecha`,`comp_desayuno`,`comp_almuerzo`,`comp_cena`,`alum_id`,`menu_id`)
                VALUES (qr_token,curdate(),'no','no','si',idal,menuid);
            else
                UPDATE `compra`
                SET `comp_cena` = 'si',
                    `comp_qr` = COALESCE(NULLIF(NULLIF(`comp_qr`, '####'), ''), qr_token)
                WHERE `comp_id` = compid;
            end if;
            UPDATE `menu` SET `menu_cen_contbeca` = (menu_cen_contbeca-1) WHERE `menu_id` = menuid;
            commit;
            select 'Compra exitosa' mensaje;
        end if;
    else
        if saldo is null or saldo < turno_precio then
            rollback;
            select concat('Saldo insuficiente (requiere S/ ', cast(turno_precio as char), ')') mensaje;
        elseif stock_reg is null or stock_reg <= 0 then
            rollback;
            select 'Sin stock disponible' mensaje;
        else
            if compid is null then
                INSERT INTO `compra`(`comp_qr`,`comp_fecha`,`comp_desayuno`,`comp_almuerzo`,`comp_cena`,`alum_id`,`menu_id`)
                VALUES (qr_token,curdate(),'no','no','si',idal,menuid);
            else
                UPDATE `compra`
                SET `comp_cena` = 'si',
                    `comp_qr` = COALESCE(NULLIF(NULLIF(`comp_qr`, '####'), ''), qr_token)
                WHERE `comp_id` = compid;
            end if;
            set saldo_nuevo = round(saldo - turno_precio, 2);
            UPDATE `alumnos` SET `alum_saldo` = saldo_nuevo WHERE `alum_id` = idal;
            UPDATE `menu` SET `menu_cen_cont` = (menu_cen_cont-1) WHERE `menu_id` = menuid;
            INSERT INTO `movimientos_saldo` (`alum_id`, `ejecutado_por_usu_id`, `mov_tipo`, `mov_monto`, `mov_saldo_anterior`, `mov_saldo_nuevo`, `mov_observacion`)
            VALUES (idal, usuid, 'compra_cena', -turno_precio, saldo, saldo_nuevo, concat('Compra de ticket de cena (S/ ', cast(turno_precio as char), ')'));
            commit;
            select 'Compra exitosa' mensaje;
        end if;
    end if;
end if;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `registrar_compra_desayuno` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `registrar_compra_desayuno`(IN `alumcod` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci)
BEGIN
declare idal int default null;
declare usuid int default null;
declare menuid int default null;
declare compid int default null;
declare becado char(5) default null;
declare estado_usu varchar(15) default null;
declare saldo decimal(10,2) default 0.00;
declare stock_reg int default 0;
declare stock_beca int default 0;
declare ya_desayuno char(5) default null;
declare turno_habilitado char(5) default 'si';
declare turno_motivo varchar(150) default null;
declare turno_hora_fin time default '23:59:59';
declare turno_precio decimal(10,2) default 2.50;
declare saldo_nuevo decimal(10,2) default 0.00;
declare qr_token varchar(64) default null;
declare continue handler for not found begin end;
declare exit handler for sqlexception begin
    rollback;
    select 'Error al procesar la compra' mensaje;
end;

start transaction;

select habilitado, motivo, hora_fin, precio into turno_habilitado, turno_motivo, turno_hora_fin, turno_precio
from configuracion_turnos where turno = 'desayuno' limit 1;
set turno_precio = coalesce(turno_precio, 2.50);

select a.alum_id, a.usu_id, a.alum_beca, a.alum_saldo, u.usu_estado
into idal, usuid, becado, saldo, estado_usu
from alumnos a
inner join usuario u on u.usu_id = a.usu_id
where a.alum_codigo=alumcod limit 1 for update;

select menu_id, menu_des_cont, menu_des_contbeca into menuid, stock_reg, stock_beca
from menu where menu_fecha=curdate() limit 1 for update;

if turno_habilitado <> 'si' then
    rollback;
    select coalesce(nullif(trim(turno_motivo), ''), 'Turno deshabilitado por el administrador') mensaje;
elseif curtime() > turno_hora_fin then
    rollback;
    select concat('El horario de desayuno finalizó a las ', TIME_FORMAT(turno_hora_fin, '%H:%i')) mensaje;
elseif idal is null then
    rollback;
    select 'Alumno no encontrado' mensaje;
elseif estado_usu <> 'activo' then
    rollback;
    select 'Cuenta de alumno inactiva' mensaje;
elseif menuid is null then
    rollback;
    select 'No hay menú registrado para hoy' mensaje;
else
    select comp_id, comp_desayuno into compid, ya_desayuno
    from compra where comp_fecha=curdate() and menu_id=menuid and alum_id=idal limit 1 for update;

    set qr_token = UPPER(SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16));

    if ya_desayuno = 'si' then
        rollback;
        select 'Usted ya compró su desayuno' mensaje;
    elseif becado = 'si' then
        if stock_beca is null or stock_beca <= 0 then
            rollback;
            select 'Sin stock disponible' mensaje;
        else
            if compid is null then
                INSERT INTO `compra` (`comp_qr`,`comp_fecha`,`comp_desayuno`,`comp_almuerzo`,`comp_cena`,`alum_id`,`menu_id`)
                VALUES (qr_token,curdate(),'si','no','no',idal,menuid);
            else
                UPDATE `compra`
                SET `comp_desayuno` = 'si',
                    `comp_qr` = COALESCE(NULLIF(NULLIF(`comp_qr`, '####'), ''), qr_token)
                WHERE `comp_id` = compid;
            end if;
            UPDATE `menu` SET `menu_des_contbeca` = (menu_des_contbeca-1) WHERE `menu_id` = menuid;
            commit;
            select 'Compra exitosa' mensaje;
        end if;
    else
        if saldo is null or saldo < turno_precio then
            rollback;
            select concat('Saldo insuficiente (requiere S/ ', cast(turno_precio as char), ')') mensaje;
        elseif stock_reg is null or stock_reg <= 0 then
            rollback;
            select 'Sin stock disponible' mensaje;
        else
            if compid is null then
                INSERT INTO `compra` (`comp_qr`,`comp_fecha`,`comp_desayuno`,`comp_almuerzo`,`comp_cena`,`alum_id`,`menu_id`)
                VALUES (qr_token,curdate(),'si','no','no',idal,menuid);
            else
                UPDATE `compra`
                SET `comp_desayuno` = 'si',
                    `comp_qr` = COALESCE(NULLIF(NULLIF(`comp_qr`, '####'), ''), qr_token)
                WHERE `comp_id` = compid;
            end if;
            set saldo_nuevo = round(saldo - turno_precio, 2);
            UPDATE `alumnos` SET `alum_saldo` = saldo_nuevo WHERE `alum_id` = idal;
            UPDATE `menu` SET `menu_des_cont` = (menu_des_cont-1) WHERE `menu_id` = menuid;
            INSERT INTO `movimientos_saldo` (`alum_id`, `ejecutado_por_usu_id`, `mov_tipo`, `mov_monto`, `mov_saldo_anterior`, `mov_saldo_nuevo`, `mov_observacion`)
            VALUES (idal, usuid, 'compra_desayuno', -turno_precio, saldo, saldo_nuevo, concat('Compra de ticket de desayuno (S/ ', cast(turno_precio as char), ')'));
            commit;
            select 'Compra exitosa' mensaje;
        end if;
    end if;
end if;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `registrar_menu` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_unicode_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_AUTO_VALUE_ON_ZERO' */ ;
DELIMITER ;;
CREATE DEFINER=CURRENT_USER PROCEDURE `registrar_menu`(IN `fecha` DATE, IN `desayuno` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almen` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almpostre` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almuerzo` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `almbeb` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cenaen` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cenapos` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cena` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci, IN `cenabeb` VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci)
BEGIN
declare becados int default 0;
declare existe int default 0;
declare continue handler for not found set becados = 0;

select count(*) into existe from menu where menu_fecha = fecha;

if existe > 0 then
    select 'Ya existe un menú registrado para esta fecha' mensaje;
else
    select coalesce(stoc_becados, 0) into becados from stock order by stoc_id desc limit 1;
    set becados = GREATEST(COALESCE(becados, 0), 0);

    INSERT INTO `menu`
    (`menu_fecha`,`menu_desayuno`,`menu_des_cont`,`menu_des_contbeca`,`menu_alm_entrada`,`menu_alm_postre`,`menu_almuerzo`,`menu_alm_bebida`,
    `menu_alm_cont`,`menu_cen_entrada`,`menu_cen_postre`,`menu_cena`,`menu_cen_bebida`,`menu_cen_cont`,
    menu_alm_contbeca, menu_cen_contbeca)
    VALUES
    (fecha,desayuno,GREATEST(320-becados, 0),becados,almen,almpostre,almuerzo,almbeb,GREATEST(650-becados, 0),
    cenaen,cenapos,cena,cenabeb,GREATEST(360-becados, 0),becados,becados);

    select 'Menú registrado correctamente' mensaje;
end if;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2019-07-09  8:03:03
