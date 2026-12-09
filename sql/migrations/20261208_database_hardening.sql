-- 数据库加固迁移（幂等，可重复执行）
-- 1) 统一 utf8mb4（原 9 张业务表是 utf8mb3，存不了 emoji/生僻字）
-- 2) 高频查询字段补索引（评论 refid/userid、收藏 userid/refid）
-- 3) 补外键约束（原来零外键，删内容会留孤儿数据）

-- ---------- 1) 清理孤儿引用，否则外键加不上 ----------
DELETE d FROM discussmeishijianshang d
LEFT JOIN meishijianshang m ON d.refid = m.id
WHERE m.id IS NULL;

DELETE s FROM storeup s
LEFT JOIN meishijianshang m ON s.refid = m.id
WHERE s.refid IS NOT NULL AND m.id IS NULL;

-- ---------- 2) 统一 utf8mb4 ----------
ALTER TABLE `config` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `defaultuser` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `discussmeishijianshang` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `meishijianshang` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `storeup` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `token` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `users` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `wodehaoyou` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE `yonghu` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- ---------- 3) 高频字段索引 ----------
SET @idx = (SELECT COUNT(1) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='discussmeishijianshang' AND INDEX_NAME='idx_refid');
SET @ddl = IF(@idx=0, 'CREATE INDEX idx_refid ON discussmeishijianshang(refid)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(1) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='discussmeishijianshang' AND INDEX_NAME='idx_userid');
SET @ddl = IF(@idx=0, 'CREATE INDEX idx_userid ON discussmeishijianshang(userid)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(1) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='storeup' AND INDEX_NAME='idx_userid');
SET @ddl = IF(@idx=0, 'CREATE INDEX idx_userid ON storeup(userid)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(1) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='storeup' AND INDEX_NAME='idx_refid');
SET @ddl = IF(@idx=0, 'CREATE INDEX idx_refid ON storeup(refid)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------- 4) 外键约束 ----------
SET @fk = (SELECT COUNT(1) FROM information_schema.TABLE_CONSTRAINTS
           WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='discussmeishijianshang'
             AND CONSTRAINT_NAME='fk_discuss_content' AND CONSTRAINT_TYPE='FOREIGN KEY');
SET @ddl = IF(@fk=0,
    'ALTER TABLE discussmeishijianshang ADD CONSTRAINT fk_discuss_content FOREIGN KEY (refid) REFERENCES meishijianshang(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk = (SELECT COUNT(1) FROM information_schema.TABLE_CONSTRAINTS
           WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='storeup'
             AND CONSTRAINT_NAME='fk_storeup_content' AND CONSTRAINT_TYPE='FOREIGN KEY');
SET @ddl = IF(@fk=0,
    'ALTER TABLE storeup ADD CONSTRAINT fk_storeup_content FOREIGN KEY (refid) REFERENCES meishijianshang(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk = (SELECT COUNT(1) FROM information_schema.TABLE_CONSTRAINTS
           WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='ai_summary'
             AND CONSTRAINT_NAME='fk_ai_summary_content' AND CONSTRAINT_TYPE='FOREIGN KEY');
SET @ddl = IF(@fk=0,
    'ALTER TABLE ai_summary ADD CONSTRAINT fk_ai_summary_content FOREIGN KEY (content_id) REFERENCES meishijianshang(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk = (SELECT COUNT(1) FROM information_schema.TABLE_CONSTRAINTS
           WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='ai_usage'
             AND CONSTRAINT_NAME='fk_ai_usage_content' AND CONSTRAINT_TYPE='FOREIGN KEY');
SET @ddl = IF(@fk=0,
    'ALTER TABLE ai_usage ADD CONSTRAINT fk_ai_usage_content FOREIGN KEY (content_id) REFERENCES meishijianshang(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
