-- MySQL dump 10.13  Distrib 8.0.33, for Win64 (x86_64)
--
-- Host: localhost    Database: second_hand_trading
-- ------------------------------------------------------
-- Server version	8.0.33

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
-- Current Database: `second_hand_trading`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `second_hand_trading` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `second_hand_trading`;

--
-- Table structure for table `sh_address`
--

DROP TABLE IF EXISTS `sh_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `consignee_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货人姓名',
  `consignee_phone` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货人手机号',
  `province_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '省',
  `city_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '市',
  `region_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '区',
  `detail_address` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '详细地址',
  `default_flag` tinyint NOT NULL COMMENT '是否默认地址',
  `user_id` bigint NOT NULL COMMENT '用户主键id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_index` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='地址表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_address`
--

LOCK TABLES `sh_address` WRITE;
/*!40000 ALTER TABLE `sh_address` DISABLE KEYS */;
INSERT INTO `sh_address` (`id`, `consignee_name`, `consignee_phone`, `province_name`, `city_name`, `region_name`, `detail_address`, `default_flag`, `user_id`) VALUES (36,'小张','12345678910','男生宿舍','14号楼','二层','205，楼道东边，靠着厕所',1,40);
INSERT INTO `sh_address` (`id`, `consignee_name`, `consignee_phone`, `province_name`, `city_name`, `region_name`, `detail_address`, `default_flag`, `user_id`) VALUES (37,'小新','98765432110','男生宿舍','11号楼','三层','305楼道东侧挨着厕所',1,36);
INSERT INTO `sh_address` (`id`, `consignee_name`, `consignee_phone`, `province_name`, `city_name`, `region_name`, `detail_address`, `default_flag`, `user_id`) VALUES (38,'小伟','18713790195','男生宿舍','11号楼','二层','205',1,37);
INSERT INTO `sh_address` (`id`, `consignee_name`, `consignee_phone`, `province_name`, `city_name`, `region_name`, `detail_address`, `default_flag`, `user_id`) VALUES (39,'美美','15263698569','女生宿舍','9号楼','一层','103 楼道最东边',1,38);
INSERT INTO `sh_address` (`id`, `consignee_name`, `consignee_phone`, `province_name`, `city_name`, `region_name`, `detail_address`, `default_flag`, `user_id`) VALUES (40,'李娜','15896565656','女生宿舍','9号楼','四层','406 楼道最东边，按着厕所',1,39);
/*!40000 ALTER TABLE `sh_address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_admin`
--

DROP TABLE IF EXISTS `sh_admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_admin` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `account_number` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '管理员账号',
  `admin_password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码（BCrypt加密）',
  `admin_name` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '管理员名字',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `account_number` (`account_number`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='管理员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_admin`
--

LOCK TABLES `sh_admin` WRITE;
/*!40000 ALTER TABLE `sh_admin` DISABLE KEYS */;
INSERT INTO `sh_admin` (`id`, `account_number`, `admin_password`, `admin_name`) VALUES (1,'admin','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','超级管理员');
INSERT INTO `sh_admin` (`id`, `account_number`, `admin_password`, `admin_name`) VALUES (2,'admin1','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','超级管理员二号');
/*!40000 ALTER TABLE `sh_admin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_browse_history`
--

DROP TABLE IF EXISTS `sh_browse_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_browse_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `idle_id` bigint NOT NULL COMMENT '商品ID',
  `view_time` datetime NOT NULL COMMENT '最近浏览时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_user_idle` (`user_id`,`idle_id`) USING BTREE,
  KEY `idx_user_time` (`user_id`,`view_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=64 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户浏览历史表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_browse_history`
--

LOCK TABLES `sh_browse_history` WRITE;
/*!40000 ALTER TABLE `sh_browse_history` DISABLE KEYS */;
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (2,36,179,'2026-12-22 23:01:35');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (4,43,179,'2026-12-22 23:38:08');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (24,43,195,'2026-12-23 09:18:39');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (25,36,195,'2026-12-23 09:44:30');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (34,36,85,'2026-12-22 23:44:43');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (37,43,188,'2026-12-23 09:19:13');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (39,37,178,'2026-12-23 09:35:27');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (40,45,188,'2026-12-23 09:34:36');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (43,37,188,'2026-12-23 09:43:43');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (46,1,178,'2026-12-23 09:37:26');
INSERT INTO `sh_browse_history` (`id`, `user_id`, `idle_id`, `view_time`) VALUES (47,37,170,'2026-12-23 09:38:34');
/*!40000 ALTER TABLE `sh_browse_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_chat_message`
--

DROP TABLE IF EXISTS `sh_chat_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `sender_id` bigint NOT NULL COMMENT '发送者用户ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者用户ID',
  `idle_id` bigint DEFAULT NULL COMMENT '关联商品ID',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `msg_type` tinyint NOT NULL DEFAULT '1' COMMENT '消息类型（1文本、2图片、3自提约定、4议价卡片）',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读（0未读、1已读）',
  `create_time` datetime NOT NULL COMMENT '发送时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_sender_receiver` (`sender_id`,`receiver_id`,`create_time`) USING BTREE,
  KEY `idx_receiver_read` (`receiver_id`,`is_read`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='站内即时聊天消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_chat_message`
--

LOCK TABLES `sh_chat_message` WRITE;
/*!40000 ALTER TABLE `sh_chat_message` DISABLE KEYS */;
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (2,36,43,179,'同学你好，这件闲置还在吗？',3,1,'2026-12-22 22:58:07');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (3,43,36,179,'在的同学',1,1,'2026-12-22 22:59:12');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (7,36,43,195,'同学你好，这件闲置还在吗？',3,1,'2026-12-22 23:41:01');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (8,43,36,195,'在的',1,1,'2026-12-22 23:41:17');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (9,36,43,195,'{\"price\":\"27.00\",\"note\":\"同学可以按这个价格成交吗？今天就能校内自提\",\"status\":\"REJECTED\",\"idleId\":195,\"idleName\":\"噜噜玩偶\",\"replyNote\":\"抱歉，这个价格偏低了，可以再商量下~\"}',4,1,'2026-12-22 23:41:35');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (10,36,43,195,'{\"price\":\"27.00\",\"note\":\"同学可以按这个价格成交吗？今天就能校内自提\",\"status\":\"ACCEPTED\",\"idleId\":195,\"idleName\":\"噜噜玩偶\",\"replyNote\":\"好的，同意按此议价成交，请点击下方按钮直接下单！\"}',4,1,'2026-12-22 23:41:42');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (11,43,37,188,'同学你好，这件闲置还在吗？',3,1,'2026-12-23 09:19:15');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (12,43,37,188,'可以小刀一下吗？今天就可以校内自提',3,1,'2026-12-23 09:19:20');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (14,37,36,NULL,'同学你好，看到你在求购《求购二手静音机械键盘或蓝牙鼠标》（预算 ¥160），我这边正好有闲置想出，方便沟通下成色和校内自提时间吗？',1,1,'2026-12-23 09:40:03');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (16,36,37,NULL,'同学你好，这件闲置还在吗？',3,1,'2026-12-23 09:42:57');
INSERT INTO `sh_chat_message` (`id`, `sender_id`, `receiver_id`, `idle_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES (17,36,37,NULL,'约定校内自提地点：男生宿舍 11号楼 一楼大厅 ｜ 时间：今天下课后 17:30 - 19:00（当面验货交接）',3,1,'2026-12-23 09:43:20');
/*!40000 ALTER TABLE `sh_chat_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_favorite`
--

DROP TABLE IF EXISTS `sh_favorite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键id',
  `create_time` datetime NOT NULL COMMENT '加入收藏的时间',
  `user_id` bigint NOT NULL COMMENT '用户主键id',
  `idle_id` bigint NOT NULL COMMENT '闲置物主键id',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `user_id` (`user_id`,`idle_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='收藏信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_favorite`
--

LOCK TABLES `sh_favorite` WRITE;
/*!40000 ALTER TABLE `sh_favorite` DISABLE KEYS */;
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (57,'2022-03-18 08:38:40',38,107);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (60,'2022-04-11 02:54:05',40,97);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (61,'2024-06-17 07:09:01',37,184);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (62,'2024-09-16 06:35:31',36,181);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (63,'2024-09-16 06:36:35',36,179);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (64,'2024-09-16 06:37:00',36,178);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (65,'2024-09-16 06:37:08',36,169);
INSERT INTO `sh_favorite` (`id`, `create_time`, `user_id`, `idle_id`) VALUES (66,'2024-09-16 06:42:17',37,181);
/*!40000 ALTER TABLE `sh_favorite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_idle_item`
--

DROP TABLE IF EXISTS `sh_idle_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_idle_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `idle_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '闲置物名称',
  `idle_details` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '详情',
  `picture_list` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图集',
  `idle_price` decimal(10,2) NOT NULL COMMENT '价格',
  `idle_place` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发货地区',
  `idle_label` int NOT NULL COMMENT '分类标签',
  `item_condition` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '9成新' COMMENT '商品成色（全新/99新/95新/9成新/8成新及以下）',
  `release_time` datetime NOT NULL COMMENT '发布时间',
  `idle_status` tinyint NOT NULL COMMENT '状态（发布1、下架2、删除0、草稿箱3、交易锁定4、已售出5）',
  `user_id` bigint NOT NULL COMMENT '用户主键id',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_index` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=206 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='二手商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_idle_item`
--

LOCK TABLES `sh_idle_item` WRITE;
/*!40000 ALTER TABLE `sh_idle_item` DISABLE KEYS */;
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (81,'三星手机','二手闲置三星手机','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/01856a33e42be186.jpg\"]',1000.00,'14号楼',1,'9成新','2022-02-24 08:10:28',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (82,'折叠手机','几个月前买的折叠手机，不想要了','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/365a7a7f9645d01e.jpg\"]',2999.00,'14号楼',1,'9成新','2022-02-24 08:28:59',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (83,'苹果6','9成新 好使  需要联系吧  手机都是自己用的 手机很多  都能用 想要哪个都行 图片里选','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/44d4b1698a20e659.jpg\",\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/22d39e43182ee90a.jpg\"]',2800.00,'14号楼',1,'9成新','2022-02-24 08:31:37',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (84,'新国标电动续航50公里到300公里','新国标电动自行车，外卖电动自行车，库房直发，高配置电动自行车，全部采用钢丝真空轮胎，液晶仪表，汽车盘刹，LED灯光同城免费送货上门，满意后付款。','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/46bfb1f560d5a491.jpg\"]',1980.00,'14号楼',5,'9成新','2022-02-24 08:34:05',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (85,'二手书直接卖','毕业了不要了','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/e4fd2834694c01a1.jpg\"]',26.00,'14号楼',4,'9成新','2022-02-24 08:37:21',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (86,'道德经妙解','道德经妙解，看了都懂','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/75ae6f775997c031.jpg\"]',56.00,'14号楼',4,'9成新','2022-02-24 08:38:48',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (87,'从0到1','创业必看','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/f95d1f996c4ab3ee.jpg\"]',66.00,'14号楼',4,'9成新','2022-02-24 08:40:13',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (88,'海尔老彩电','家里换新，想要的联系','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/6fb48bf146aae1ec.jpg\"]',260.00,'14号楼',2,'9成新','2022-02-24 08:42:24',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (89,'伊莱克斯滚筒洗衣机','伊莱克斯5公斤滚筒洗衣机 二手滚筒洗衣机 二手洗衣机','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/b2a9ebeb982b19b2.jpg\"]',980.00,'3号楼',2,'9成新','2022-02-24 08:46:02',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (90,'惠普4530笔记本电脑','惠普4530二手笔记本电脑','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/449d72818dd815c9.jpg\"]',900.00,'3号楼',1,'9成新','2022-02-24 08:47:36',2,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (91,'二手Mac电脑','换新了，需要的赶紧联系','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/14949eba1e9502c2.jpg\"]',4500.00,'3号楼',1,'9成新','2022-02-24 08:49:25',2,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (92,'全自动两用帐篷','全自动两用帐篷，8成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/562cc665f27ea341.jpg\"]',150.00,'3号楼',3,'9成新','2022-02-24 08:51:34',2,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (93,'考研圣经','备考没用完，有想要的可以联系','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/759a85d955f70674.png\"]',30.00,'3号楼',4,'9成新','2022-02-27 07:44:36',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (94,'水壶','即将毕业，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/a41aef85de586746.jpg\"]',10.00,'16号楼',2,'9成新','2022-03-10 07:04:13',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (95,'湿巾','之前买多了，有想要的便宜点卖给你','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/d1e5f1476b4c9a28.jpg\"]',5.00,'16号楼',2,'9成新','2022-03-10 07:06:13',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (96,'湿巾','之前买多了，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/efd2f2282e20eafb.jpg\"]',5.00,'16号楼',2,'9成新','2022-03-10 07:09:36',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (97,'拖把','非常好用','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/c9e672d87d139f3a.jpg\",\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/1b60c26d86e5bd80.jpg\"]',10.00,'16号楼',2,'9成新','2022-03-10 07:10:21',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (98,'水桶','打扫宿舍可以用，冲凉水澡可以用','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/35e030da7a9e614d.jpg\"]',10.00,'16号楼',2,'9成新','2022-03-10 07:11:32',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (99,'篮球','乔丹的，买的时候二百多','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/954275f33f04bb56.jpg\"]',60.00,'16号楼',3,'9成新','2022-03-10 07:13:05',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (100,'羽毛球拍','九成新，没玩过几次，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/1c0aff195666c7f0.jpg\"]',40.00,'16号楼',3,'9成新','2022-03-10 08:00:41',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (101,'足球','最近加了排球队，想买个二手足球，老哥们谁有不想要的足球呀！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/652a0f410e9e545e.jpg\"]',-40.00,'16号楼',5,'9成新','2022-03-10 08:15:56',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (102,'来本python','容易入门的那种','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/ea21d723ce0f97cf.jpg\"]',0.00,'14号楼',5,'9成新','2022-03-10 11:21:38',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (103,'足球','求一个二手足球','[]',0.00,'10号楼',5,'9成新','2022-03-10 12:20:29',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (104,'求一副乒乓球拍','20~30左右','[]',0.00,'5号楼',5,'9成新','2022-03-10 13:48:18',0,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (105,'键盘','手感超好，八成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/6d9d3dd15a53372c.jpg\",\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/232d45443e914a57.jpg\"]',120.00,'11号楼',1,'9成新','2022-03-11 01:05:27',2,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (106,'平板电脑','考研必备，七成新，有需要的联系','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/8e92912a775a290b.jpg\"]',1500.00,'11号楼',1,'9成新','2022-03-11 01:07:12',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (107,'速度拳击球','散打专用，八成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/84cc0814c3aa0429.jpg\"]',100.00,'11号楼',3,'9成新','2022-03-11 01:10:44',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (108,'想买本机器学习的书','那种数学公式比较详细的最好，抱拳了老铁们！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/3918547d0f7dbf6d.jpg\"]',0.00,'14号楼',5,'9成新','2022-03-15 09:36:01',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (109,'历史书，八成新','刚买了不久，不想用了','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/2c1509a427e7b34b.jpg\"]',50.00,'14号楼',4,'9成新','2022-03-18 08:38:18',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (110,'求一本高等数学的课本','急求！！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/d77204545aef7519.jpg\"]',0.00,'10号楼',5,'9成新','2022-03-18 08:42:47',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (111,'书','很便宜','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/2a7e3d1bc01c6345.jpg\"]',40.00,'12号楼',2,'9成新','2022-03-18 12:59:01',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (112,'113','213','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/7f4415e798d0be53.jpg\"]',123.23,'11号楼',3,'9成新','2022-03-18 12:59:37',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (113,'123','123456789','[]',10.00,'11号楼',1,'9成新','2022-04-11 06:36:47',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (114,'4524','42524','[]',60.00,'8号楼',2,'9成新','2022-05-01 08:19:19',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (115,'178274','2782782','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/64ab99c6e62e5c9e.jpg\"]',60.00,'8号楼',1,'9成新','2022-05-01 08:20:20',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (116,'245','453','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/76eb9aa5685125fb.png\"]',70.00,'8号楼',2,'9成新','2022-05-01 08:25:09',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (117,'212','1212','[]',30.00,'11号楼',1,'9成新','2022-05-01 08:27:09',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (118,'544','4854','[]',30.00,'10号楼',1,'9成新','2022-05-01 08:28:14',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (119,'452','452','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/64605342011bb3fe.png\"]',50.00,'7号楼',4,'9成新','2022-05-01 08:30:46',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (120,'752','17','[]',40.00,'8号楼',4,'9成新','2022-05-01 08:32:11',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (121,'524','52','[]',30.00,'8号楼',3,'9成新','2022-05-01 08:38:54',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (122,'dfas','asdf','[]',30.00,'13号楼',3,'9成新','2022-05-01 08:39:35',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (123,'ad','asdf','[]',20.00,'7号楼',3,'9成新','2022-05-01 08:41:31',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (124,'4425','452542','[]',10.00,'7号楼',3,'9成新','2022-05-01 08:43:59',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (125,'asdf','asdf','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/87ef0a8ef4bdf21c.png\"]',100.00,'9号楼',1,'9成新','2022-05-01 08:52:00',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (126,'21','785785','[]',5785.00,'9号楼',2,'9成新','2022-05-01 08:54:45',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (127,'4521','4252','[]',80.00,'9号楼',1,'9成新','2022-05-01 08:55:33',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (128,'dv','dfad','[]',20.00,'8号楼',1,'9成新','2022-05-01 08:57:06',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (129,'5234','452','[]',40.00,'11号楼',4,'9成新','2022-05-01 08:58:16',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (130,'adsf','adf','[]',20.00,'9号楼',1,'9成新','2022-05-01 08:59:24',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (131,'asdf','123','[]',20.00,'10号楼',1,'9成新','2022-05-01 09:00:16',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (132,'153','153','[]',190.00,'11号楼',3,'9成新','2022-05-01 09:04:42',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (133,'adsf','adsf','[]',10.00,'10号楼',1,'9成新','2022-05-01 09:08:11',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (134,'dasf','asdf','[]',20.00,'8号楼',2,'9成新','2022-05-01 09:10:32',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (135,'Python','入门级书籍','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/4a6c78b95e26b0ac.jpg\"]',30.00,'11号楼',4,'9成新','2022-05-07 01:48:17',1,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (136,'Java','自学java就买到它，很好用，九成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/f52b95e883af2b8e.jpg\"]',50.00,'11号楼',4,'9成新','2022-05-07 01:49:06',1,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (137,'趣学pthon','有要的老铁联系我，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/f8512dd4f2334bb0.jpg\"]',20.00,'11号楼',4,'9成新','2022-05-07 01:50:08',1,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (138,'机械键盘','超级好用，入手半年左右，八成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/84ae9a33cd858682.jpg\"]',100.00,'11号楼',1,'9成新','2022-05-07 01:51:12',1,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (139,'水壶','马上毕业，水壶低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/eacdb945fcbc1f75.jpg\"]',10.00,'11号楼',2,'9成新','2022-05-07 01:52:14',1,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (140,'水桶','有哪位老铁收购，用来洗澡很方便','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/2bc1de7ce803e820.jpg\"]',10.00,'11号楼',2,'9成新','2022-05-07 01:53:03',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (141,'数控系统手动编程','低价出售，七成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/66f65f7a535282f3.jpg\"]',20.00,'14号楼',4,'9成新','2022-05-07 01:54:20',1,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (142,'C语言','大学教材，有学弟学妹需要吗','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/c8001ba6e7b8acbe.jpg\"]',20.00,'14号楼',4,'9成新','2022-05-07 01:55:07',2,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (143,'史记等中国经典书籍','低价出售，快来抢购把','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/e37641fd98a0c219.jpg\"]',30.00,'14号楼',4,'9成新','2022-05-07 01:56:20',1,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (144,'篮球','九成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/0066034f3f01d943.jpg\"]',100.00,'14号楼',3,'9成新','2022-05-07 01:57:18',1,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (145,'排球','八成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/07a51bfed316ae73.jpg\"]',30.00,'14号楼',3,'9成新','2022-05-07 01:57:48',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (146,'乒乓球拍','外赠两个球，九成新','[]',40.00,'14号楼',3,'9成新','2022-05-07 01:58:36',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (147,'乒乓球','外赠两个球，八成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/ef161f2b894b582b.jpg\"]',30.00,'14号楼',3,'9成新','2022-05-07 01:59:12',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (148,'运动器材找我','详细了解，加我微信wzh126516854','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/f01a78c57f6b902d.jpg\"]',0.00,'14号楼',5,'9成新','2022-05-07 02:05:16',1,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (149,'平板电脑','低价出售，二手平板，用了一年','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/7b880d1476fef7b4.jpg\"]',2100.00,'2号楼',1,'9成新','2022-05-07 02:06:53',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (150,'笔记本电脑','九成新，','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/e22049da1f0bff84.jpg\"]',3156.00,'2号楼',1,'9成新','2022-05-07 02:07:30',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (151,'平板平板！！','低价出售，全新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/e2d5601888a890e7.jpg\"]',2000.00,'2号楼',1,'9成新','2022-05-07 02:08:45',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (152,'wewfa','asdfasd','[]',20.00,'11号楼',1,'9成新','2022-05-07 02:09:15',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (153,'asdf','adf','[]',20.00,'10号楼',1,'9成新','2022-05-07 02:16:44',0,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (154,'dfasdf','asdfasdf','[]',10.00,'8号楼',1,'9成新','2022-05-07 02:16:54',0,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (155,'efa','asdf','[]',20.00,'10号楼',1,'9成新','2022-05-07 02:21:46',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (156,'dawf','大师傅','[]',20.00,'11号楼',1,'9成新','2022-05-07 02:23:14',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (157,'dsf','asdf','[]',10.00,'8号楼',1,'9成新','2022-05-07 02:28:22',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (158,'dfas','adf','[]',20.00,'6号楼',1,'9成新','2022-05-07 02:28:31',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (159,'4252','452','[]',20.00,'8号楼',2,'9成新','2022-05-12 12:44:44',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (160,'417','14','[]',40.00,'10号楼',2,'9成新','2022-05-12 12:44:56',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (161,'adsf','adf','[]',20.00,'10号楼',2,'9成新','2022-05-12 13:05:40',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (162,'adf','adf','[]',20.00,'8号楼',2,'9成新','2022-05-12 13:05:50',0,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (163,'adsf','asdf','[]',30.00,'10号楼',2,'9成新','2022-05-12 13:08:25',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (164,'asdf','adf','[]',20.00,'8号楼',1,'9成新','2022-05-12 13:08:36',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (165,'asdf','asdf','[]',10.00,'11号楼',2,'9成新','2022-05-12 13:08:45',0,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (166,'出售哑铃','宿舍健身必备，低价出售一对','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/5c8865223372354a.jpg\"]',60.00,'7号楼',3,'9成新','2022-05-13 11:48:06',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (167,'健身哑铃','宿舍健身必备！！低价出售！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/60ac5b2d010ba138.png\"]',50.00,'2号楼',3,'9成新','2022-05-13 11:49:38',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (168,'时尚机械键盘','好看又好用，九成新，用了不到2个月，紧急出售！！','[]',128.00,'2号楼',1,'9成新','2022-05-13 11:51:23',0,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (169,'机械键盘','好看又好用，九成新，用了不到2个月，紧急出售！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/d8ec616777caa100.jpg\"]',128.00,'2号楼',1,'9成新','2022-05-13 11:52:06',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (170,'篮球','5成新，需要的找我','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/1fcff7fc616be3f6.jpg\"]',80.00,'2号楼',3,'9成新','2022-05-13 11:53:07',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (171,'乒乓球拍','低价出售，很好用，红双喜的！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/158f264ea5d1fd24.png\"]',70.00,'2号楼',3,'9成新','2022-05-13 11:54:27',1,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (172,'湿巾','低价出售，可以团购哦！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/4c2df422dd3f1219.jpg\"]',10.00,'9号楼',2,'9成新','2022-05-13 11:57:11',1,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (173,'拖把','超级好用，临近毕业低价出售给学弟学妹们^_^','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/da91fed02af86d3e.jpg\",\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/5ac5709caef0bfab.jpg\"]',20.00,'10号楼',2,'9成新','2022-05-13 11:58:30',1,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (174,'学习用品低价出售！！','笔记本，笔，学习用品十分全面','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/5c9dc19beb15f22b.jpg\"]',0.00,'9号楼',5,'9成新','2022-05-13 12:04:03',2,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (175,'剑指offer','面试必备！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/79394f2b3272a350.jpg\"]',50.00,'9号楼',4,'9成新','2022-05-13 12:05:47',1,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (176,'Java大蓝书','学Java就用它，低价买给学弟学妹','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/c94e91da661b6229.jpg\"]',20.00,'9号楼',4,'9成新','2022-05-13 12:07:43',1,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (177,'爱华辅导平板电脑','低价出售，7成新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/62b6099d866b4c0f.jpg\"]',300.00,'9号楼',1,'9成新','2022-05-13 12:11:14',1,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (178,'华为平板','考研可以用，16G+128G,全新','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/f1dfa1e06b7ff648.jpg\"]',3200.00,'9号楼',1,'9成新','2022-05-13 12:12:46',1,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (179,'平板批发价','买平板找我，靠谱！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/7ab115dabd34a7d1.jpg\",\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/e38382371c348267.jpg\"]',530.00,'12号楼',1,'9成新','2022-05-13 12:16:35',2,43);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (180,'键盘','6成新，用了一年多，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/f86b716f478f73b2.jpg\"]',60.00,'12号楼',1,'9成新','2022-05-13 12:17:49',0,43);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (181,'黑色机械键盘','黑轴，多种光效','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/bcdfcb94022d32c3.gif\"]',135.00,'14号楼',1,'9成新','2022-05-13 23:23:42',2,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (182,'水桶','夏天洗澡可以用','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/40ce046d3d6af752.jpg\"]',20.00,'14号楼',2,'9成新','2022-05-13 23:25:55',2,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (183,'排球','九成新，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/9f723aef3b373354.jpg\"]',30.00,'14号楼',3,'9成新','2022-05-13 23:27:28',2,40);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (184,'C语言经典编程282例','本科辅助教材，有要的学弟学妹可以抢购！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/d8c4ca70e21f8080.jpg\"]',10.00,'12号楼',4,'9成新','2022-05-13 23:30:31',2,36);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (185,'垃圾桶！！','低价出售垃圾桶','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/108cf62c6f2898b3.jpg\"]',5.00,'11号楼',2,'9成新','2022-05-13 23:32:30',2,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (186,'羽毛球拍','九成新，就玩过几次，毕业了，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/5e2fa22532df3789.jpg\"]',60.00,'9号楼',3,'9成新','2022-05-13 23:34:49',2,38);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (187,'苹果13','用了一年了，低价出售','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/67e600e4fac4f435.png\"]',3400.00,'9号楼',1,'9成新','2022-05-13 23:42:13',2,39);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (188,'衣服架','有需要的没？低价出售！！','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/742e5550a0a12624.jpg\"]',10.00,'12号楼',2,'9成新','2022-05-13 23:50:22',2,37);
INSERT INTO `sh_idle_item` (`id`, `idle_name`, `idle_details`, `picture_list`, `idle_price`, `idle_place`, `idle_label`, `item_condition`, `release_time`, `idle_status`, `user_id`) VALUES (195,'噜噜玩偶','好看好玩','[\"https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/2026/12/22/51591bfe9ddf496a921d184589d5cc43.jpg\"]',30.00,'男生宿舍 10号楼 一楼大厅',5,'99新','2026-12-22 23:40:36',5,43);
/*!40000 ALTER TABLE `sh_idle_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_message`
--

DROP TABLE IF EXISTS `sh_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '用户主键id',
  `idle_id` bigint NOT NULL COMMENT '闲置主键id',
  `content` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '留言内容',
  `create_time` datetime NOT NULL COMMENT '留言时间',
  `to_user` bigint NOT NULL COMMENT '所回复的用户',
  `to_message` bigint DEFAULT NULL COMMENT '所回复的留言',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `user_id_index` (`user_id`) USING BTREE,
  KEY `idle_id_index` (`idle_id`) USING BTREE,
  KEY `to_user_index` (`to_user`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='留言表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_message`
--

LOCK TABLES `sh_message` WRITE;
/*!40000 ALTER TABLE `sh_message` DISABLE KEYS */;
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (36,37,85,'可以便宜吗','2022-02-24 08:52:50',36,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (37,38,92,'能便宜点吗','2022-02-27 07:32:09',37,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (38,37,92,'一口价130，再低不卖了','2022-02-27 07:33:46',37,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (39,37,92,'可笑','2022-02-27 07:34:34',37,38);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (40,37,92,'那你别买了','2022-02-27 07:34:49',37,39);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (41,37,92,'不能','2022-02-27 07:35:03',38,37);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (42,38,92,'咋下架了，150我要了','2022-02-27 07:36:27',37,41);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (43,37,90,'啥时候买的，老铁','2022-02-27 07:37:51',37,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (44,37,90,'前年，用着还行','2022-02-27 07:38:43',37,43);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (47,38,104,'我这有，马上毕业不玩了','2022-03-10 14:14:00',39,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (48,39,104,'那太好了，你发布一下，我看看','2022-03-10 14:14:46',38,47);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (49,38,104,'好的，没问题','2022-03-10 14:15:08',39,48);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (50,38,103,'我这有','2022-03-15 09:38:32',39,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (51,39,103,'老哥，多少钱好商量','2022-03-15 09:40:11',38,50);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (52,38,103,'30把，不算贵把，玩了一年左右，还挺新的','2022-03-15 09:40:49',39,51);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (53,38,107,'能不能便宜点？','2022-03-18 08:39:26',40,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (54,38,110,'我这有','2022-03-18 08:43:01',38,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (55,39,81,'再便宜点，老哥','2022-04-10 12:07:22',36,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (56,38,171,'还送两个球啊，老铁们快来抢购啦！！','2022-05-13 11:54:53',38,NULL);
INSERT INTO `sh_message` (`id`, `user_id`, `idle_id`, `content`, `create_time`, `to_user`, `to_message`) VALUES (57,36,179,'可以再便宜点么','2026-12-22 23:00:04',43,NULL);
/*!40000 ALTER TABLE `sh_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_notification`
--

DROP TABLE IF EXISTS `sh_notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `type` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提醒类型（CONSULT新咨询、ORDER新订单与动态、REVIEW新评价、SYSTEM系统通知）',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提醒标题',
  `content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提醒正文',
  `related_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `related_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '前端点击跳转路由',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读（0未读、1已读）',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_notify_user_read` (`user_id`,`is_read`,`create_time`) USING BTREE,
  KEY `idx_notify_user_type` (`user_id`,`type`,`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=113 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='全站消息推送提醒表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_notification`
--

LOCK TABLES `sh_notification` WRITE;
/*!40000 ALTER TABLE `sh_notification` DISABLE KEYS */;
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (31,36,'CONSULT','对方婉拒了您的议价','《噜噜玩偶》议价 ¥27.00 未被接受，可继续在私信中协商。',195,'/message?peerId=43&idleId=195',1,'2026-12-22 23:41:38');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (32,36,'CONSULT','对方已同意您的议价！','《噜噜玩偶》议价 ¥27.00 已达成，可前往私信窗口按议价金额直接下单。',195,'/message?peerId=43&idleId=195',1,'2026-12-22 23:41:45');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (33,43,'ORDER','收到新订单，请及时接单','买家「小新」下单了《噜噜玩偶》（¥27，校内当面交易），接单后将自动锁定该商品。',155,'/order?id=155',1,'2026-12-22 23:41:58');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (34,36,'ORDER','卖家已接单并锁定商品','卖家已接受《噜噜玩偶》订单并锁定商品，请按校内约定地点与时间当面验货自提。',155,'/order?id=155',1,'2026-12-22 23:42:38');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (35,36,'ORDER','卖家已确认交接，请确认收货','卖家已确认交付《噜噜玩偶》，请当面验货无误后点击“确认收货”完成交易。',155,'/order?id=155',1,'2026-12-22 23:42:49');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (36,43,'ORDER','交易完成，商品已自动标记售出','买家已确认收货，《噜噜玩偶》订单已完成并自动标记为“已售出”下架，欢迎前往订单页评价买家！',155,'/order?id=155',0,'2026-12-22 23:43:04');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (37,43,'REVIEW','收到买家新评价（5星，信用分+2）','《噜噜玩偶》评价内容：很爽快的卖家',155,'/order?id=155',0,'2026-12-22 23:43:23');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (38,36,'REVIEW','收到卖家新评价（5星，信用分+2）','《噜噜玩偶》评价内容：很好地买家',155,'/order?id=155',1,'2026-12-22 23:43:32');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (49,37,'SYSTEM','违规商品反馈核实成立，信用分已扣除','您被反馈的「其他违规行为」经核实成立，已扣除 10 信用分。处理说明：经核实违规属实，已下架商品并扣除卖家信用分',6,'/me',1,'2026-12-23 09:34:22');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (50,45,'SYSTEM','您提交的违规商品反馈已有处理结果','裁决结果：核实成立并已处罚。处理说明：经核实违规属实，已下架商品并扣除卖家信用分',6,'/me?tab=9',1,'2026-12-23 09:34:22');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (91,38,'CONSULT','对方已同意您的议价！','《E2E全链路测试机械键盘》议价 ¥115.00 已达成，可前往私信窗口按议价金额直接下单。',202,'/message?peerId=47&idleId=202',0,'2026-12-23 10:04:29');
INSERT INTO `sh_notification` (`id`, `user_id`, `type`, `title`, `content`, `related_id`, `related_url`, `is_read`, `create_time`) VALUES (107,38,'CONSULT','对方已同意您的议价！','《E2E全链路测试机械键盘》议价 ¥115.00 已达成，可前往私信窗口按议价金额直接下单。',205,'/message?peerId=48&idleId=205',0,'2026-12-23 10:07:07');
/*!40000 ALTER TABLE `sh_notification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_order`
--

DROP TABLE IF EXISTS `sh_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `order_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL COMMENT '用户主键id',
  `idle_id` bigint NOT NULL COMMENT '闲置物品主键id',
  `order_price` decimal(10,2) NOT NULL COMMENT '订单总价',
  `payment_status` tinyint NOT NULL COMMENT '支付状态',
  `payment_way` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '支付方式',
  `trade_type` tinyint NOT NULL DEFAULT '1' COMMENT '交易方式（1校内当面交易、2在线模拟支付）',
  `meetup_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '约定校内自提时间',
  `order_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '买家下单备注/议价说明',
  `cancel_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '取消或卖家拒绝原因',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `accept_time` datetime DEFAULT NULL COMMENT '卖家接单锁定时间',
  `deliver_time` datetime DEFAULT NULL COMMENT '卖家确认交接时间',
  `finish_time` datetime DEFAULT NULL COMMENT '买家确认收货完成时间',
  `order_status` tinyint NOT NULL COMMENT '订单状态（0待卖家接单、1已接单待面交、2已交接待收货、3已完成、4已取消、5卖家已拒绝）',
  `is_deleted` tinyint DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_order_idle_status` (`idle_id`,`order_status`),
  KEY `idx_order_user_status` (`user_id`,`order_status`)
) ENGINE=InnoDB AUTO_INCREMENT=176 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_order`
--

LOCK TABLES `sh_order` WRITE;
/*!40000 ALTER TABLE `sh_order` DISABLE KEYS */;
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (68,'164689994012510003',39,87,66.00,0,NULL,1,NULL,NULL,NULL,'2022-03-10 08:12:20',NULL,NULL,NULL,NULL,4,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (70,'164691168730110005',38,102,0.00,0,NULL,1,NULL,NULL,NULL,'2022-03-10 11:28:07',NULL,NULL,NULL,NULL,4,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (71,'164759277305710002',38,107,100.00,1,'支付宝',2,NULL,NULL,NULL,'2022-03-18 08:39:33','2022-03-18 08:39:42',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (72,'164761068330710003',39,109,50.00,1,'支付宝',2,NULL,NULL,NULL,'2022-03-18 13:38:03','2022-03-18 13:38:10',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (76,'164775343807010002',40,111,40.00,1,'支付宝',2,NULL,NULL,NULL,'2022-03-20 05:17:18','2022-03-20 05:17:22',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (77,'164775408670810003',40,98,10.00,1,'支付宝',2,NULL,NULL,NULL,'2022-03-20 05:28:07','2022-03-20 05:28:12',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (84,'165128114788910002',40,97,10.00,1,'支付宝',2,NULL,NULL,NULL,'2022-04-30 01:12:28','2022-04-30 01:13:32',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (88,'165137420148510002',40,94,10.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 03:03:21','2022-05-01 03:03:24',NULL,NULL,NULL,2,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (89,'165137443662610002',40,86,56.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 03:07:17','2022-05-01 03:07:20',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (90,'165139133995610002',40,82,2999.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 07:49:00','2022-05-01 07:49:03',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (91,'165139163036010003',40,81,1000.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 07:53:50','2022-05-01 07:53:54',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (92,'165139167437610004',40,87,66.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 07:54:34','2022-05-01 07:54:44',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (93,'165139272504710005',40,91,4500.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 08:12:05','2022-05-01 08:12:08',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (94,'165139298343010006',40,85,26.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 08:16:23','2022-05-01 08:16:28',NULL,NULL,NULL,2,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (108,'165139482795710020',37,106,1500.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-01 08:47:08','2022-05-01 08:47:11',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (126,'165215893712710002',40,145,30.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-10 05:02:17','2022-05-10 05:02:20',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (127,'165235801234910002',40,144,100.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-12 12:20:12','2022-05-12 12:20:15',NULL,NULL,NULL,2,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (128,'165235923022310003',40,140,10.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-12 12:40:30','2022-05-12 12:40:33',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (129,'165235927244510004',40,142,20.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-12 12:41:12','2022-05-12 12:42:03',NULL,NULL,NULL,2,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (137,'165244809903710002',40,180,60.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-13 13:21:39','2022-05-13 13:21:47',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (138,'165248490209310002',38,182,20.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-13 23:35:02','2022-05-13 23:36:14',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (139,'165248537276210003',39,185,5.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-13 23:42:53','2022-05-13 23:47:44',NULL,NULL,NULL,2,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (140,'165250648676810004',37,187,3400.00,1,'支付宝',2,NULL,NULL,NULL,'2022-05-14 05:34:47','2022-05-14 05:34:50',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (141,'171860639424210002',37,186,60.00,1,'支付宝',2,NULL,NULL,NULL,'2024-06-17 06:39:54','2024-06-17 06:40:05',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (142,'171860760077010002',37,183,30.00,1,'支付宝',2,NULL,NULL,NULL,'2024-06-17 07:00:01','2024-06-17 07:00:06',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (143,'171860815971710002',37,184,10.00,1,'支付宝',2,NULL,NULL,NULL,'2024-06-17 07:09:20','2024-06-17 07:09:26',NULL,NULL,NULL,2,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (144,'172646853276410002',36,181,135.00,1,'支付宝',2,NULL,NULL,NULL,'2024-09-16 06:35:33','2024-09-16 06:36:02',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (145,'172646893899310003',37,181,135.00,1,'支付宝',2,NULL,NULL,NULL,'2024-09-16 06:42:19','2024-09-16 06:42:22',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (147,'179795168434510002',36,179,530.00,1,'支付宝',2,NULL,NULL,NULL,'2026-12-22 23:01:24','2026-12-22 23:01:28',NULL,NULL,NULL,1,NULL);
INSERT INTO `sh_order` (`id`, `order_number`, `user_id`, `idle_id`, `order_price`, `payment_status`, `payment_way`, `trade_type`, `meetup_time`, `order_remark`, `cancel_reason`, `create_time`, `payment_time`, `accept_time`, `deliver_time`, `finish_time`, `order_status`, `is_deleted`) VALUES (155,'179795411823410002',36,195,27.00,1,'校内当面交易',1,'今天下课后 17:30 - 19:00','IM议价达成：¥27.00',NULL,'2026-12-22 23:41:58','2026-12-22 23:43:04','2026-12-22 23:42:38','2026-12-22 23:42:49','2026-12-22 23:43:04',3,NULL);
/*!40000 ALTER TABLE `sh_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_order_address`
--

DROP TABLE IF EXISTS `sh_order_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_order_address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `order_id` bigint NOT NULL COMMENT '订单id',
  `consignee_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货人',
  `consignee_phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '电话',
  `detail_address` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货地址',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `orderId` (`order_id`) USING BTREE,
  KEY `order_id_index` (`order_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='订单地址表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_order_address`
--

LOCK TABLES `sh_order_address` WRITE;
/*!40000 ALTER TABLE `sh_order_address` DISABLE KEYS */;
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (55,68,'王宝来','12345678910','男生宿舍14号楼二层205宿舍，在楼道最西侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (56,69,'哈哈哈','12345678965','男生宿舍11号楼一层106号，楼道西侧，靠厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (57,70,'哈哈哈','12345678965','男生宿舍11号楼一层106号，楼道西侧，靠厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (58,71,'哈哈哈','12345678965','男生宿舍11号楼一层106号，楼道西侧，靠厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (59,72,'王宝来','12345678910','男生宿舍14号楼二层205宿舍，在楼道最西侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (60,76,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (61,77,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (62,78,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (63,81,'小新','98765432110','男生宿舍11号楼三层305楼道东侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (64,82,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (65,83,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (66,84,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (67,85,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (68,86,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (69,87,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (70,88,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (71,89,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (72,90,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (73,91,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (74,92,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (75,93,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (76,94,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (77,96,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (78,97,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (79,98,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (80,99,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (81,100,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (82,101,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (83,102,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (84,103,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (85,104,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (86,105,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (87,106,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (88,107,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (89,108,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (90,109,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (91,110,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (92,111,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (93,112,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (94,113,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (95,114,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (96,115,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (97,116,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (98,80,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (99,117,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (100,118,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (101,119,'小新','98765432110','男生宿舍11号楼三层305楼道东侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (102,120,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (103,121,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (104,122,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (105,123,'小新','98765432110','男生宿舍11号楼三层305楼道东侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (106,124,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (107,125,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (108,126,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (109,127,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (110,128,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (111,129,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (112,130,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (113,131,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (114,132,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (115,133,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (116,134,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (117,135,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (118,136,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (119,137,'小张','12345678910','男生宿舍14号楼二层205，楼道东边，靠着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (120,138,'张莉莉','15263698569','女生宿舍9号楼一层103 楼道最东边');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (121,139,'李娜','15896565656','女生宿舍9号楼四层406 楼道最东边，按着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (122,140,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (123,141,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (124,142,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (125,143,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (126,144,'小新','98765432110','男生宿舍11号楼三层305楼道东侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (127,145,'小伟','18713790195','男生宿舍11号楼二层205');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (128,147,'小新','98765432110','男生宿舍11号楼三层305楼道东侧挨着厕所');
INSERT INTO `sh_order_address` (`id`, `order_id`, `consignee_name`, `consignee_phone`, `detail_address`) VALUES (129,155,'小新','98765432110','男生宿舍11号楼三层305楼道东侧挨着厕所');
/*!40000 ALTER TABLE `sh_order_address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_order_review`
--

DROP TABLE IF EXISTS `sh_order_review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_order_review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `idle_id` bigint NOT NULL COMMENT '商品ID',
  `reviewer_id` bigint NOT NULL COMMENT '评价人用户ID',
  `reviewee_id` bigint NOT NULL COMMENT '被评价人用户ID',
  `reviewer_role` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '评价人角色（BUYER/SELLER）',
  `rating` tinyint NOT NULL COMMENT '评分（1-5星）',
  `content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '评价内容',
  `credit_delta` int NOT NULL DEFAULT '0' COMMENT '本次评价导致的信用分变动',
  `create_time` datetime NOT NULL COMMENT '评价时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_order_reviewer` (`order_id`,`reviewer_id`) USING BTREE,
  KEY `idx_reviewee` (`reviewee_id`,`create_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='订单双向评价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_order_review`
--

LOCK TABLES `sh_order_review` WRITE;
/*!40000 ALTER TABLE `sh_order_review` DISABLE KEYS */;
INSERT INTO `sh_order_review` (`id`, `order_id`, `idle_id`, `reviewer_id`, `reviewee_id`, `reviewer_role`, `rating`, `content`, `credit_delta`, `create_time`) VALUES (7,155,195,36,43,'BUYER',5,'很爽快的卖家',2,'2026-12-22 23:43:23');
INSERT INTO `sh_order_review` (`id`, `order_id`, `idle_id`, `reviewer_id`, `reviewee_id`, `reviewer_role`, `rating`, `content`, `credit_delta`, `create_time`) VALUES (8,155,195,43,36,'SELLER',5,'很好地买家',2,'2026-12-22 23:43:32');
/*!40000 ALTER TABLE `sh_order_review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_report`
--

DROP TABLE IF EXISTS `sh_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_report` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `reporter_id` bigint NOT NULL COMMENT '举报人用户ID',
  `idle_id` bigint NOT NULL COMMENT '被举报商品ID',
  `order_id` bigint DEFAULT NULL COMMENT '关联订单ID（交易纠纷举报时填写）',
  `target_user_id` bigint NOT NULL COMMENT '被举报卖家ID',
  `report_scene` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'IDLE_VIOLATION' COMMENT '举报场景（IDLE_VIOLATION违规商品反馈、ORDER_DISPUTE交易纠纷举报）',
  `reason_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报类型',
  `reason_detail` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报详情说明',
  `evidence_urls` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '证据图片JSON数组',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '处理状态（0待处理、1成立并已下架、2已驳回）',
  `handle_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '管理员处理说明',
  `handler_id` bigint DEFAULT NULL COMMENT '处理管理员ID',
  `create_time` datetime NOT NULL COMMENT '举报时间',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_report_status` (`status`,`create_time`) USING BTREE,
  KEY `idx_report_idle` (`idle_id`) USING BTREE,
  KEY `idx_report_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户举报表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_report`
--

LOCK TABLES `sh_report` WRITE;
/*!40000 ALTER TABLE `sh_report` DISABLE KEYS */;
INSERT INTO `sh_report` (`id`, `reporter_id`, `idle_id`, `order_id`, `target_user_id`, `report_scene`, `reason_type`, `reason_detail`, `evidence_urls`, `status`, `handle_remark`, `handler_id`, `create_time`, `handle_time`) VALUES (6,45,188,NULL,37,'IDLE_VIOLATION','其他违规行为','虚假产品','[]',1,'经核实违规属实，已下架商品并扣除卖家信用分',1,'2026-12-23 09:34:03','2026-12-23 09:34:22');
/*!40000 ALTER TABLE `sh_report` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_sensitive_word`
--

DROP TABLE IF EXISTS `sh_sensitive_word`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_sensitive_word` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `word` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '敏感词',
  `category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '违规违禁' COMMENT '词库分类',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用（1启用、0停用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_word` (`word`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='平台敏感词库表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_sensitive_word`
--

LOCK TABLES `sh_sensitive_word` WRITE;
/*!40000 ALTER TABLE `sh_sensitive_word` DISABLE KEYS */;
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (1,'代考','学术违规',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (2,'替考','学术违规',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (3,'论文代写','学术违规',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (4,'毕业论文代做','学术违规',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (5,'假证','违法违禁',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (6,'办证','违法违禁',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (7,'管制刀具','危险违禁',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (8,'烟花爆竹','危险违禁',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (9,'赌博','违法违禁',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (10,'刷单','欺诈广告',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (11,'高利贷','非法金融',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (12,'校园贷','非法金融',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (13,'微信号加我','站外引流',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (14,'走私','违法违禁',1,'2026-12-22 22:24:43');
INSERT INTO `sh_sensitive_word` (`id`, `word`, `category`, `enabled`, `create_time`) VALUES (15,'盗版光盘','侵权违禁',1,'2026-12-22 22:24:43');
/*!40000 ALTER TABLE `sh_sensitive_word` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_user`
--

DROP TABLE IF EXISTS `sh_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `account_number` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '账号（手机号）',
  `user_password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录密码（BCrypt加密）',
  `nickname` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '昵称',
  `avatar` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '头像',
  `sign_in_time` datetime NOT NULL COMMENT '注册时间',
  `user_status` tinyint DEFAULT NULL COMMENT '状态（1代表封禁）',
  `student_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '学号/工号',
  `campus_email` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '校园邮箱',
  `real_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '真实姓名',
  `college` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '所属院系',
  `campus_card_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '校园卡认证图片URL',
  `auth_status` tinyint NOT NULL DEFAULT '0' COMMENT '校园身份认证状态（0未认证、1审核中、2已认证、3已驳回）',
  `auth_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '认证审核备注',
  `credit_score` int NOT NULL DEFAULT '100' COMMENT '信用积分（初始100，范围0-120）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `account_number` (`account_number`) USING BTREE,
  UNIQUE KEY `uk_student_no` (`student_no`),
  UNIQUE KEY `uk_campus_email` (`campus_email`)
) ENGINE=InnoDB AUTO_INCREMENT=49 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_user`
--

LOCK TABLES `sh_user` WRITE;
/*!40000 ALTER TABLE `sh_user` DISABLE KEYS */;
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (36,'98765432110','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','小新','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/a88ee7bfe71d7045.jpg','2022-03-11 00:53:55',0,'2022010036','xiaoxin@campus.edu.cn','林小新','计算机学院',NULL,2,NULL,102);
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (37,'18713790195','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','山山','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/2026/12/22/ae65523088f34309b4ecb7759601bb4c.jpg','2022-02-25 11:20:58',0,'2022010037','shanshan@campus.edu.cn','陈山山','软件学院',NULL,2,NULL,90);
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (38,'15263698569','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','宣化街','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/04f0d95b2137afa3.jpg','2022-02-24 07:39:39',0,'2022010038','xuanhua@campus.edu.cn','张美美','外国语学院',NULL,2,NULL,100);
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (39,'15896565656','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','娜娜','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/8c04d6af85251196.jpg','2022-02-24 08:43:04',0,'2022010039','nana@campus.edu.cn','李娜','经济管理学院',NULL,2,NULL,100);
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (40,'12345678910','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','洪金宝','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/61f0cb9f477faf9f.png','2022-03-10 06:23:41',0,'2022010040','zhangxiaozhang@campus.edu.cn','张洪','机械工程学院',NULL,2,NULL,100);
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (43,'12312313212','$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q','张亮','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/migrated/e2ce358b11d01f1e.jpg','2022-05-01 10:09:40',0,'2022010043','zhangliang@campus.edu.cn','张亮','电子信息学院',NULL,2,NULL,102);
INSERT INTO `sh_user` (`id`, `account_number`, `user_password`, `nickname`, `avatar`, `sign_in_time`, `user_status`, `student_no`, `campus_email`, `real_name`, `college`, `campus_card_url`, `auth_status`, `auth_remark`, `credit_score`) VALUES (45,'19858138025','$2a$10$kQ4iD2glALz5f5Q1YVc2UuQF3WBTzxjM5jWHrfBg.QcepOPfbfMyC','nuonuo','https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png','2026-12-23 09:29:54',0,'2024220403039','3214419059@campus.edu.cn','刘旭','计算机学院','https://second-handtrading.oss-cn-beijing.aliyuncs.com/campus-secondhand/2026/12/23/2ce149b49f53454282251c85698d7fde.jpg',2,'核验无误，校园身份审核通过',100);
/*!40000 ALTER TABLE `sh_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sh_wanted_item`
--

DROP TABLE IF EXISTS `sh_wanted_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sh_wanted_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '发布求购的买家用户ID',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '求购标题',
  `description` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '求购详情与成色规格要求',
  `category_label` int NOT NULL COMMENT '分类标签（1数码科技、2教材书籍、3生活用品、4运动健身、5毕业闲置）',
  `max_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '期望最高预算（元）',
  `item_condition` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '9成新' COMMENT '期望最低成色',
  `trade_place` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '期望校内自提地点',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（1求购中、2已求到、0已删除）',
  `create_time` datetime NOT NULL COMMENT '发布时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_wanted_status_time` (`status`,`create_time`) USING BTREE,
  KEY `idx_wanted_user` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='校内求购信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sh_wanted_item`
--

LOCK TABLES `sh_wanted_item` WRITE;
/*!40000 ALTER TABLE `sh_wanted_item` DISABLE KEYS */;
INSERT INTO `sh_wanted_item` (`id`, `user_id`, `title`, `description`, `category_label`, `max_price`, `item_condition`, `trade_place`, `status`, `create_time`, `update_time`) VALUES (1,38,'求购高等数学同济第七版上下册教材','希望笔记整洁、无缺页，附带习题全解更佳，可在图书馆一楼大厅当面验书自提。',2,35.00,'9成新','图书馆 一楼大厅',1,'2026-12-22 23:24:11','2026-12-22 23:24:11');
INSERT INTO `sh_wanted_item` (`id`, `user_id`, `title`, `description`, `category_label`, `max_price`, `item_condition`, `trade_place`, `status`, `create_time`, `update_time`) VALUES (2,39,'急求宿舍用护眼台灯/折叠小桌板','九成新以上，支持充插两用优先，女生宿舍9号楼或一食堂门口自提都可以。',3,50.00,'95新','女生宿舍 9号楼 一层',1,'2026-12-22 23:24:11','2026-12-22 23:24:11');
INSERT INTO `sh_wanted_item` (`id`, `user_id`, `title`, `description`, `category_label`, `max_price`, `item_condition`, `trade_place`, `status`, `create_time`, `update_time`) VALUES (3,36,'求购二手静音机械键盘或蓝牙鼠标','平时写代码用，希望按键无双击、成色良好，支持南门菜鸟驿站或男生宿舍11号楼面交验货。',1,160.00,'9成新','男生宿舍 11号楼 一楼大厅',1,'2026-12-22 23:24:11','2026-12-22 23:24:11');
/*!40000 ALTER TABLE `sh_wanted_item` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-23 10:33:09
