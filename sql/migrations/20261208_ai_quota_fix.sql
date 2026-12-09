-- AI 配额竞态修复（幂等，可重复执行）
-- 背景：原来用 COUNT 判断节流/日限额后再 INSERT，三步非原子，
-- 并发请求可全部通过检查；同一用户同一内容在 10 分钟窗口内可被重复扣额。
-- 修复：加 10 分钟时间桶 + 唯一键，让「同一人同一内容每 10 分钟一次」由 DB 原子保证；
--       Service 层 precheckGenerate 加 synchronized，单机下「检查+扣额」整体原子。

SET @col_exists = (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ai_usage'
      AND COLUMN_NAME = 'window_bucket'
);

SET @add_col = IF(@col_exists = 0,
    'ALTER TABLE ai_usage ADD COLUMN window_bucket bigint NOT NULL DEFAULT 0 COMMENT ''10分钟时间桶（配额唯一键）''',
    'SELECT 1'
);
PREPARE stmt_col FROM @add_col;
EXECUTE stmt_col;
DEALLOCATE PREPARE stmt_col;

-- 回填历史记录的时间桶
UPDATE ai_usage SET window_bucket = FLOOR(UNIX_TIMESTAMP(created_at) / 600) WHERE window_bucket = 0;

-- 清理回填后同一窗口内的重复记录，否则唯一索引加不上（重复执行无副作用）
DELETE a1 FROM ai_usage a1
JOIN ai_usage a2
  ON a1.user_id = a2.user_id
 AND a1.content_id = a2.content_id
 AND a1.window_bucket = a2.window_bucket
 AND a1.id > a2.id;

SET @idx_exists = (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ai_usage'
      AND INDEX_NAME = 'uk_user_content_bucket'
);
SET @add_idx = IF(@idx_exists = 0,
    'ALTER TABLE ai_usage ADD UNIQUE KEY uk_user_content_bucket (user_id, content_id, window_bucket)',
    'SELECT 1'
);
PREPARE stmt_idx FROM @add_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;
