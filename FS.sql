-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: fs
-- ------------------------------------------------------
-- Server version	8.0.44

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

-- 让 `mysql -uroot -p < FS.sql` 可以直接执行：
-- mysqldump 默认不输出 CREATE DATABASE / USE，原文件直接跑会报 ERROR 1046。
CREATE DATABASE IF NOT EXISTS `fs` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `fs`;

--
-- Table structure for table `config`
--

DROP TABLE IF EXISTS `config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '配置参数名称',
  `value` varchar(100) DEFAULT NULL COMMENT '配置参数值',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COMMENT='配置文件';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `config`
--

LOCK TABLES `config` WRITE;
/*!40000 ALTER TABLE `config` DISABLE KEYS */;
INSERT INTO `config` VALUES (1,'人气披萨推荐','/api/upload/banner1.jpg'),(2,'街头卤味精选','/api/upload/banner2.jpg'),(3,'招牌肉蟹煲','/api/upload/banner3.jpg'),(7,'新鲜刺身上新','/api/upload/banner4.jpg');
/*!40000 ALTER TABLE `config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `defaultuser`
--

DROP TABLE IF EXISTS `defaultuser`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `defaultuser` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `username` varchar(200) NOT NULL COMMENT '用户名',
  `mima` varchar(200) NOT NULL COMMENT '密码',
  `name` varchar(200) DEFAULT NULL COMMENT '姓名',
  `sex` varchar(200) DEFAULT NULL COMMENT '性别',
  `age` int DEFAULT NULL COMMENT '年龄',
  `phone` varchar(200) DEFAULT NULL COMMENT '电话',
  `picture` varchar(200) DEFAULT NULL COMMENT '照片',
  `email` varchar(200) DEFAULT NULL COMMENT '邮箱',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COMMENT='注册用户';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `defaultuser`
--

LOCK TABLES `defaultuser` WRITE;
/*!40000 ALTER TABLE `defaultuser` DISABLE KEYS */;
INSERT INTO `defaultuser` VALUES (41,'2026-08-23 03:17:36','用户名1','$2b$10$AuRHRtBoleotsR9ISdlZAOCKrk7V1xNXq2usOh1mrUqc8H28NMZH2','苏念安','女',21,'0731-****2001','/api/upload/yonghu_zhaopian1.jpg','user1@example.com'),(42,'2026-08-23 03:17:36','用户名2','$2b$10$whKrkYx7nGyJtXhZZzrYI.cTfxkJFNow760bSvaMg3v3XAWxEeOWG','许星辞','男',22,'0731-****2002','/api/upload/yonghu_zhaopian2.jpg','user2@example.com'),(43,'2026-08-23 03:17:36','用户名3','$2b$10$jJCzPRtEmtIvzGyXQ2q9WeUM18EjPcjGQd99kgRTA/WU6oz788/QK','孟晚棠','女',20,'0731-****2003','/api/upload/yonghu_zhaopian3.jpg','user3@example.com'),(44,'2026-08-23 03:17:36','用户名4','$2b$10$qgaxamC.Nz.bD.FnJqsrdug2mPr97caHmKq.uhBEqLJGDzBvLx9AG','陆则言','男',23,'0731-****2004','/api/upload/yonghu_zhaopian4.jpg','user4@example.com'),(45,'2026-08-23 03:17:36','用户名5','$2b$10$gf5HC0BL3H8RMFq019QMDekuR.rnhtiLc7ZskEwN2W9xexcBQC1Ye','宋清和','女',21,'0731-****2005','/api/upload/yonghu_zhaopian5.jpg','user5@example.com'),(46,'2026-08-23 03:17:36','用户名6','$2b$10$SMQPFFwg9REjRvatLZgFEubTfRnCO8oBd0JyUIjCCKr.USPjYHSbK','祁司远','男',24,'0731-****2006','/api/upload/yonghu_zhaopian6.jpg','user6@example.com');
/*!40000 ALTER TABLE `defaultuser` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `discussmeishijianshang`
--

DROP TABLE IF EXISTS `discussmeishijianshang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `discussmeishijianshang` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `refid` bigint NOT NULL COMMENT '关联表id',
  `userid` bigint NOT NULL COMMENT '用户id',
  `nickname` varchar(200) DEFAULT NULL COMMENT '用户名',
  `content` longtext NOT NULL COMMENT '评论内容',
  `reply` longtext COMMENT '回复内容',
  PRIMARY KEY (`id`),
  KEY `idx_refid` (`refid`),
  KEY `idx_userid` (`userid`)
) ENGINE=InnoDB AUTO_INCREMENT=1380000000197 DEFAULT CHARSET=utf8mb4 COMMENT='美食鉴赏评论表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `discussmeishijianshang`
--

LOCK TABLES `discussmeishijianshang` WRITE;
/*!40000 ALTER TABLE `discussmeishijianshang` DISABLE KEYS */;
INSERT INTO `discussmeishijianshang` VALUES (61,'2026-08-23 03:17:36',22,11,'林晚秋','鱼片厚度很实在，入口冰凉鲜甜，醋饭比例也好。','感谢喜欢，建议工作日下午来，不用排队。'),(62,'2026-08-23 03:17:36',23,13,'沈亦然','猪蹄卤得软糯，芝麻香气很足，打包回宿舍也没变味。',NULL),(63,'2026-08-23 03:17:36',24,14,'顾青野','鸡爪炖到脱骨，酱汁拌年糕最好吃，两个人吃分量很够。','可以选微辣，汤底不会太咸。'),(64,'2026-08-23 03:17:36',25,15,'陈知遥','饼底边缘有焦香，蘑菇和黑橄榄给得很足，性价比不错。',NULL),(65,'2026-08-23 03:17:36',26,16,'江叙白','泡椒味很正，牛蛙没有腥气，豆花吸满汤汁是亮点。','怕辣可以加一份豆花缓冲。'),(66,'2026-08-23 03:17:36',27,1380000000209,'李清让','奶油很轻，花纹好看，适合生日或下午茶拍照。',NULL),(1380000000316,'2026-08-23 03:17:36',26,1380000000209,'李清让','蛙肉弹嫩，酸辣度平衡，配米饭特别下饭。',NULL),(1380000000196,'2026-08-23 03:17:36',22,1380000000465,'周砚礼','刺身新鲜，摆盘干净，价格在这个分量里算合理。',NULL);
/*!40000 ALTER TABLE `discussmeishijianshang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `meishijianshang`
--

DROP TABLE IF EXISTS `meishijianshang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `meishijianshang` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `fabushijian` date DEFAULT NULL COMMENT '发布时间',
  `meishimingcheng` varchar(200) DEFAULT NULL COMMENT '美食名称',
  `meishileibie` varchar(200) DEFAULT NULL COMMENT '美食类别',
  `meishijieshao` longtext COMMENT '美食介绍',
  `shangpusuozaidi` varchar(200) DEFAULT NULL COMMENT '商铺所在地',
  `tuijianzhishu` tinyint DEFAULT NULL COMMENT '推荐指数 1-5',
  `meishizhaopian` varchar(200) DEFAULT NULL COMMENT '美食照片',
  `shangpinjiage` decimal(10,2) DEFAULT NULL COMMENT '商品价格',
  `yonghuming` varchar(200) DEFAULT NULL COMMENT '用户名',
  `xingming` varchar(200) DEFAULT NULL COMMENT '姓名',
  `thumbsupnum` int DEFAULT '0' COMMENT '赞',
  `crazilynum` int DEFAULT '0' COMMENT '踩',
  `clicktime` datetime DEFAULT NULL COMMENT '最近点击时间',
  `clicknum` int DEFAULT '0' COMMENT '点击次数',
  `audit_status` varchar(20) NOT NULL DEFAULT 'APPROVED' COMMENT '审核状态',
  CONSTRAINT `chk_audit_status` CHECK (`audit_status` IN ('PENDING','APPROVED','REJECTED')),
  `audit_reason` varchar(500) DEFAULT NULL COMMENT '审核说明',
  `audit_by` varchar(200) DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `content_version` int NOT NULL DEFAULT '1' COMMENT '内容版本',
  `submit_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最近提交时间',
  KEY `idx_meishijianshang_audit_status` (`audit_status`),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1380000000573 DEFAULT CHARSET=utf8mb4 COMMENT='美食鉴赏';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `meishijianshang`
--

LOCK TABLES `meishijianshang` WRITE;
/*!40000 ALTER TABLE `meishijianshang` DISABLE KEYS */;
INSERT INTO `meishijianshang` (`id`,`addtime`,`fabushijian`,`meishimingcheng`,`meishileibie`,`meishijieshao`,`shangpusuozaidi`,`tuijianzhishu`,`meishizhaopian`,`shangpinjiage`,`yonghuming`,`xingming`,`thumbsupnum`,`crazilynum`,`clicktime`,`clicknum`) VALUES (22,'2026-08-23 03:17:36','2026-08-23','厚切金枪鱼刺身','日式料理','厚切鱼腩油脂丰润，配现磨山葵与手握醋饭，冷柜保鲜，当日限量供应。','南湖大学城文苑路88号B1层12号',5,'/api/upload/meishijianshang_meishizhaopian2_v2.jpg','58.00','用户2','周砚礼',86,7,'2026-08-24 16:37:48',1267),(23,'2026-08-23 03:17:36','2026-08-23','秘制卤香猪蹄','烧卤熟食','老卤慢焖两小时，皮糯肉香不腻，撒芝麻后炭火微烤，宵夜人气单品。','南湖大学城西门美食街17号',4,'/api/upload/meishijianshang_meishizhaopian3_v2.jpg','28.00','用户3','沈亦然',64,11,'2026-08-23 11:17:36',968),(24,'2026-08-23 03:17:36','2026-08-23','招牌肉蟹煲','特色煲类','鲜蟹配鸡爪与年糕，酱汁浓稠微辣，两人份足够，适合聚餐分享。','南湖大学城学府街206号一层',5,'/api/upload/meishijianshang_meishizhaopian4_v2.jpg','98.00','用户4','顾青野',132,18,'2026-08-23 11:17:36',1875),(25,'2026-08-23 03:17:36','2026-08-23','彩蔬蘑菇披萨','西式轻食','手工饼底现烤，马苏里拉拉丝顺滑，黑橄榄与口蘑清爽解腻。','南湖大学城青春广场东侧A12号',4,'/api/upload/meishijianshang_meishizhaopian5_v2.jpg','49.00','用户5','陈知遥',78,9,'2026-08-23 11:17:36',1142),(26,'2026-08-23 03:17:36','2026-08-23','泡椒牛蛙煲','湘味热炒','牛蛙嫩滑无腥味，泡椒酸辣开胃，配豆花与宽粉越煮越入味。','南湖大学城南门商业街33号',5,'/api/upload/meishijianshang_meishizhaopian6_v2.jpg','68.00','用户6','江叙白',118,16,'2026-08-23 11:17:36',1658),(27,'2026-08-23 03:17:36','2026-08-23','蓝铃花奶油蛋糕','烘焙甜点','动物奶油轻盈不甜腻，蓝铃花造型清新，下午茶搭配红茶刚好。','南湖大学城樱花道8号一层',4,'/api/upload/picture1_v2.jpg','45.00','用户1','林晚秋',92,8,'2026-08-24 23:28:27',1389);
/*!40000 ALTER TABLE `meishijianshang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `content_audit_log`
--

DROP TABLE IF EXISTS `content_audit_log`;
CREATE TABLE `content_audit_log` (
  `id` bigint NOT NULL COMMENT '主键',
  `content_id` bigint NOT NULL COMMENT '内容 ID',
  `content_version` int NOT NULL COMMENT '内容版本',
  `action` varchar(20) NOT NULL COMMENT '审核结果',
  `operator` varchar(200) NOT NULL COMMENT '操作人',
  `reason` varchar(500) DEFAULT NULL COMMENT '审核说明',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_audit_content` (`content_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容审核日志';

--
-- Table structure for tables `ai_summary` and `ai_usage`（AI 食客共识）
--

DROP TABLE IF EXISTS `ai_summary`;
CREATE TABLE `ai_summary` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content_id` bigint NOT NULL COMMENT '美食内容 ID（meishijianshang.id）',
  `content_version` int DEFAULT NULL COMMENT '生成时内容版本，用于判定摘要过期',
  `summary_text` mediumtext COMMENT '摘要正文（Markdown）',
  `comment_count` int NOT NULL COMMENT '生成时评论数',
  `model` varchar(120) DEFAULT NULL COMMENT '生成模型',
  `generated_by` bigint DEFAULT NULL COMMENT '生成人 userid',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_content_id` (`content_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 食客共识摘要缓存';

DROP TABLE IF EXISTS `ai_usage`;
CREATE TABLE `ai_usage` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户 ID',
  `content_id` bigint NOT NULL COMMENT '美食内容 ID（meishijianshang.id）',
  `window_bucket` bigint NOT NULL DEFAULT 0 COMMENT '10分钟时间桶（配额唯一键）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_content_bucket` (`user_id`, `content_id`, `window_bucket`),
  KEY `idx_created` (`created_at`),
  KEY `idx_user_content_time` (`user_id`, `content_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 生成配额日志';

--
-- Table structure for table `storeup`
--

DROP TABLE IF EXISTS `storeup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `storeup` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `userid` bigint NOT NULL COMMENT '用户id',
  `refid` bigint DEFAULT NULL COMMENT '收藏id',
  `tablename` varchar(200) DEFAULT NULL COMMENT '表名',
  `name` varchar(200) NOT NULL COMMENT '收藏名称',
  `picture` varchar(200) NOT NULL COMMENT '收藏图片',
  PRIMARY KEY (`id`),
  KEY `idx_userid` (`userid`),
  KEY `idx_refid` (`refid`),
  UNIQUE KEY `uk_storeup_user_ref` (`userid`,`refid`,`tablename`)
) ENGINE=InnoDB AUTO_INCREMENT=1380000000633 DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `storeup`
--

LOCK TABLES `storeup` WRITE;
/*!40000 ALTER TABLE `storeup` DISABLE KEYS */;
INSERT INTO `storeup` VALUES (1380000000797,'2026-08-23 03:17:36',1380000000209,26,'meishijianshang','泡椒牛蛙煲','/api/upload/meishijianshang_meishizhaopian6_v2.jpg'),(1380000000819,'2026-08-23 03:17:36',1380000000465,22,'meishijianshang','厚切金枪鱼刺身','/api/upload/meishijianshang_meishizhaopian2_v2.jpg'),(1380000000632,'2026-08-23 03:17:36',11,22,'meishijianshang','厚切金枪鱼刺身','/api/upload/meishijianshang_meishizhaopian2_v2.jpg');
/*!40000 ALTER TABLE `storeup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `meishijianshang_vote`
--

DROP TABLE IF EXISTS `meishijianshang_vote`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `meishijianshang_vote` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userid` bigint NOT NULL COMMENT '用户id',
  `content_id` bigint NOT NULL COMMENT '美食id',
  `vote_type` int NOT NULL COMMENT '投票类型 1赞 2踩',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_vote_user_content_type` (`userid`,`content_id`,`vote_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美食投票记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `token`
--

DROP TABLE IF EXISTS `token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `token` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userid` bigint NOT NULL COMMENT '用户id',
  `username` varchar(100) NOT NULL COMMENT '用户名',
  `tablename` varchar(100) DEFAULT NULL COMMENT '表名',
  `role` varchar(100) DEFAULT NULL COMMENT '角色',
  `token` varchar(200) NOT NULL COMMENT '密码',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  `expiratedtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_token` (`token`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='token表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `token`
--

LOCK TABLES `token` WRITE;
/*!40000 ALTER TABLE `token` DISABLE KEYS */;
/*!40000 ALTER TABLE `token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role` varchar(100) DEFAULT '管理员' COMMENT '角色',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','$2b$10$1Z.gtuNgbwW1pGUyOxSBPOdSWnJVZ95UYsfUKK2cLi2oBoxGbUHSC','管理员','2026-08-23 03:17:36');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wodehaoyou`
--

DROP TABLE IF EXISTS `wodehaoyou`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wodehaoyou` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yonghuming` varchar(200) DEFAULT NULL COMMENT '用户名',
  `xingming` varchar(200) DEFAULT NULL COMMENT '姓名',
  `tianjiashijian` datetime DEFAULT NULL COMMENT '添加时间',
  `userid` bigint NOT NULL COMMENT '用户id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wodehaoyou_user_friend` (`userid`,`yonghuming`)
) ENGINE=InnoDB AUTO_INCREMENT=1380000000929 DEFAULT CHARSET=utf8mb4 COMMENT='我的好友';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wodehaoyou`
--

LOCK TABLES `wodehaoyou` WRITE;
/*!40000 ALTER TABLE `wodehaoyou` DISABLE KEYS */;
INSERT INTO `wodehaoyou` VALUES (1380000001074,'2026-08-23 03:17:36','用户3','沈亦然','2026-08-23 11:17:36',11),(1380000001102,'2026-08-23 03:17:36','用户4','顾青野','2026-08-23 11:17:36',11),(1380000001103,'2026-08-23 03:17:36','用户5','陈知遥','2026-08-23 11:17:36',11);
/*!40000 ALTER TABLE `wodehaoyou` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `yonghu`
--

DROP TABLE IF EXISTS `yonghu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `yonghu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yonghuming` varchar(200) NOT NULL COMMENT '用户名',
  `mima` varchar(200) NOT NULL COMMENT '密码',
  `xingming` varchar(200) NOT NULL COMMENT '姓名',
  `shouji` varchar(200) DEFAULT NULL COMMENT '手机',
  `youxiang` varchar(200) DEFAULT NULL COMMENT '邮箱',
  `shenfenzheng` varchar(200) NOT NULL COMMENT '身份证',
  `zhaopian` varchar(200) DEFAULT NULL COMMENT '照片',
  PRIMARY KEY (`id`),
  UNIQUE KEY `yonghuming` (`yonghuming`)
) ENGINE=InnoDB AUTO_INCREMENT=1380000000466 DEFAULT CHARSET=utf8mb4 COMMENT='用户';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `yonghu`
--

LOCK TABLES `yonghu` WRITE;
/*!40000 ALTER TABLE `yonghu` DISABLE KEYS */;
INSERT INTO `yonghu` VALUES (11,'2026-08-23 03:17:36','用户1','$2b$10$65AfKWApwyes5wUuQuITE.ytjh8NoLootJMEXj484bjVt69GwkLv6','林晚秋','138****0012','user7@example.com','DEMO-ID-001','/api/upload/yonghu_zhaopian1.jpg'),(13,'2026-08-23 03:17:36','用户3','$2b$10$5bDLiex0RMuKSrrpGv6JjO9DK2I.ZgEqx11RJV1.jn/eG2qbMMRhW','沈亦然','138****0013','user8@example.com','DEMO-ID-002','/api/upload/yonghu_zhaopian3.jpg'),(14,'2026-08-23 03:17:36','用户4','$2b$10$kzhXGI1RzGLJTO8ePmtTqe7VnccrApHpCIVziG4b2uu2RBK0n0rai','顾青野','138****0014','user9@example.com','DEMO-ID-003','/api/upload/yonghu_zhaopian4.jpg'),(15,'2026-08-23 03:17:36','用户5','$2b$10$NGlBxtWc3TKoAW4YhFqxYeG4e0PwhSMves/udvJRRvsbR53QIWJN6','陈知遥','138****0015','user10@example.com','DEMO-ID-004','/api/upload/yonghu_zhaopian5.jpg'),(16,'2026-08-23 03:17:36','用户6','$2b$10$eEIjKIoAnxqERkUF5YjQn.YhnPKFxEcCiyFLadsOKYXsXd97HllqK','江叙白','138****0016','user11@example.com','DEMO-ID-005','/api/upload/yonghu_zhaopian6.jpg'),(1380000000209,'2026-08-23 03:17:36','1','$2b$10$0aFEP8XBY9lqHJicRdejveN.LBK2Y.1Tuaq6Dd9Tq6uKLfhBnTYPK','李清让','138****0017','user12@example.com','DEMO-ID-006','/api/upload/1380000001802.jpg'),(1380000000465,'2026-08-23 03:17:36','2','$2b$10$BINUn178r/gMYptXR9LZ4ui/gNNajsy18MDOkfKnwImR8i/pzVFk6','周砚礼','138****0019','user13@example.com','DEMO-ID-007','/api/upload/1380000002077.jpg');
/*!40000 ALTER TABLE `yonghu` ENABLE KEYS */;
UNLOCK TABLES;
-- ===== 引用完整性：所有数据导入完成后再加外键，避免建表顺序依赖 =====
SET FOREIGN_KEY_CHECKS=1;
ALTER TABLE `discussmeishijianshang`
  ADD CONSTRAINT `fk_discuss_content` FOREIGN KEY (`refid`) REFERENCES `meishijianshang` (`id`) ON DELETE CASCADE;
ALTER TABLE `storeup`
  ADD CONSTRAINT `fk_storeup_content` FOREIGN KEY (`refid`) REFERENCES `meishijianshang` (`id`) ON DELETE CASCADE;
ALTER TABLE `ai_summary`
  ADD CONSTRAINT `fk_ai_summary_content` FOREIGN KEY (`content_id`) REFERENCES `meishijianshang` (`id`) ON DELETE CASCADE;
ALTER TABLE `ai_usage`
  ADD CONSTRAINT `fk_ai_usage_content` FOREIGN KEY (`content_id`) REFERENCES `meishijianshang` (`id`) ON DELETE CASCADE;

/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-08-24 23:54:32
