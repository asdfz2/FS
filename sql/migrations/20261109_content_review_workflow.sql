-- 内容审核工作流迁移（幂等，可重复执行）
--
-- 重要修复：原脚本无条件执行
--   UPDATE meishijianshang SET audit_status='APPROVED', content_version=1, submit_time=addtime;
-- 重复运行会把所有 PENDING / REJECTED 内容抹回 APPROVED、版本归 1，
-- 直接丢失审核状态和历史。现在 ALTER 与初始化 UPDATE 都只在列不存在时执行。

SET @col_exists = (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'meishijianshang'
      AND COLUMN_NAME = 'audit_status'
);

SET @add_columns = IF(@col_exists = 0,
    'ALTER TABLE meishijianshang
       ADD COLUMN audit_status varchar(20) NOT NULL DEFAULT ''APPROVED'' COMMENT ''审核状态'',
       ADD COLUMN audit_reason varchar(500) DEFAULT NULL COMMENT ''驳回原因'',
       ADD COLUMN audit_by varchar(200) DEFAULT NULL COMMENT ''审核人'',
       ADD COLUMN audit_time datetime DEFAULT NULL COMMENT ''审核时间'',
       ADD COLUMN content_version int NOT NULL DEFAULT 1 COMMENT ''内容版本'',
       ADD COLUMN submit_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT ''提交时间'',
       ADD INDEX idx_meishijianshang_audit_status (audit_status)',
    'SELECT 1'
);
PREPARE stmt_add FROM @add_columns;
EXECUTE stmt_add;
DEALLOCATE PREPARE stmt_add;

-- 仅在新加列的那一次，把历史内容的提交时间回填为原始 addtime
SET @init_data = IF(@col_exists = 0,
    'UPDATE meishijianshang SET submit_time = addtime',
    'SELECT 1'
);
PREPARE stmt_init FROM @init_data;
EXECUTE stmt_init;
DEALLOCATE PREPARE stmt_init;

CREATE TABLE IF NOT EXISTS content_audit_log (
  id bigint NOT NULL COMMENT '主键',
  content_id bigint NOT NULL COMMENT '内容 ID',
  content_version int NOT NULL COMMENT '内容版本',
  action varchar(20) NOT NULL COMMENT '审核结果',
  operator varchar(200) NOT NULL COMMENT '操作人',
  reason varchar(500) DEFAULT NULL COMMENT '审核说明',
  created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_audit_content (content_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容审核日志';
