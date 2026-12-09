-- 清理重复/自引用好友记录，并加唯一约束（幂等，可重复执行）
DELETE duplicate
FROM wodehaoyou duplicate
JOIN wodehaoyou original
  ON duplicate.userid = original.userid
 AND duplicate.yonghuming = original.yonghuming
 AND duplicate.id > original.id;

DELETE friend
FROM wodehaoyou friend
JOIN yonghu user_account
  ON friend.userid = user_account.id
WHERE friend.yonghuming = user_account.yonghuming;

SET @idx_exists = (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'wodehaoyou'
      AND INDEX_NAME = 'uk_wodehaoyou_user_friend'
);
SET @ddl = IF(@idx_exists = 0,
    'ALTER TABLE wodehaoyou ADD UNIQUE KEY uk_wodehaoyou_user_friend (userid, yonghuming)',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
