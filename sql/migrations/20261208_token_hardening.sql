-- Token 安全加固迁移（幂等，可重复执行）
-- 背景：旧 token 由 java.util.Random 生成且明文入库，无唯一约束，
--       退出登录也不注销，存在可预测、可伪造、可重放风险。
--
-- 执行后所有旧 token 作废，用户需要重新登录（这是有意为之）。

-- 1) 旧 token 全部作废（重复执行无副作用）
DELETE FROM `token`;

-- 2) 加唯一约束，防止并发登录产生重复 token 导致 selectOne 抛 TooManyResultsException
SET @idx_exists = (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'token'
      AND INDEX_NAME = 'uk_token'
);
SET @ddl = IF(@idx_exists = 0,
    'ALTER TABLE `token` ADD UNIQUE KEY `uk_token` (`token`)',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
