-- 字段类型规范化（幂等，可重复执行）
-- 商品价格 varchar → decimal(10,2)；推荐指数 varchar('5星') → tinyint；
-- addtime timestamp → datetime（避开 2038）；审核状态加取值 CHECK。

-- 1) 推荐指数先把 '5星' 清洗成数字，否则 strict mode 下 MODIFY 会失败
UPDATE meishijianshang
SET tuijianzhishu = CAST(REGEXP_REPLACE(tuijianzhishu, '[^0-9]', '') AS UNSIGNED)
WHERE tuijianzhishu IS NOT NULL;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='meishijianshang' AND COLUMN_NAME='tuijianzhishu') = 'tinyint',
    'SELECT 1',
    'ALTER TABLE meishijianshang MODIFY tuijianzhishu tinyint DEFAULT NULL COMMENT ''推荐指数 1-5''');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='meishijianshang' AND COLUMN_NAME='shangpinjiage') = 'decimal',
    'SELECT 1',
    'ALTER TABLE meishijianshang MODIFY shangpinjiage decimal(10,2) DEFAULT NULL COMMENT ''商品价格''');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2) addtime timestamp → datetime（9 张业务表）
SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='config' AND COLUMN_NAME='addtime') = 'datetime'
     OR (SELECT COUNT(1) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='config' AND COLUMN_NAME='addtime') = 0,
    'SELECT 1', 'ALTER TABLE config MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='defaultuser' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE defaultuser MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='discussmeishijianshang' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE discussmeishijianshang MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='meishijianshang' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE meishijianshang MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='storeup' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE storeup MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='token' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE token MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='users' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE users MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='wodehaoyou' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE wodehaoyou MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT DATA_TYPE FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='yonghu' AND COLUMN_NAME='addtime') = 'datetime',
    'SELECT 1', 'ALTER TABLE yonghu MODIFY addtime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 3) 审核状态取值 CHECK
SET @chk = (SELECT COUNT(1) FROM information_schema.TABLE_CONSTRAINTS
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='meishijianshang'
              AND CONSTRAINT_NAME='chk_audit_status');
SET @ddl = IF(@chk=0,
    'ALTER TABLE meishijianshang ADD CONSTRAINT chk_audit_status CHECK (audit_status IN (''PENDING'',''APPROVED'',''REJECTED''))',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
