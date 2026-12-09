-- AI 摘要缓存过期判定加固（幂等，可重复执行）
-- 原逻辑只比评论数：内容重新提交（版本递增）或被打回 PENDING/REJECTED 时，
-- 旧摘要仍被判为"新鲜"并对匿名展示。加内容版本列后由 Service 双维度判定。

SET @col_exists = (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ai_summary'
      AND COLUMN_NAME = 'content_version'
);

SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE ai_summary ADD COLUMN content_version int DEFAULT NULL COMMENT ''生成时内容版本，用于判定摘要过期''',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
