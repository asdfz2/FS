-- P1 防重表与唯一键（投票记录表 + 收藏唯一键）。
-- 注意：storeup 已有重复数据时 ADD UNIQUE INDEX 会失败，先按 (userid, refid, tablename)
-- 保留最小 id 清理重复行，再执行本文件。
CREATE TABLE IF NOT EXISTS `meishijianshang_vote` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userid` bigint NOT NULL COMMENT '用户id',
  `content_id` bigint NOT NULL COMMENT '美食id',
  `vote_type` int NOT NULL COMMENT '投票类型 1赞 2踩',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_vote_user_content_type` (`userid`,`content_id`,`vote_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='美食投票记录表';

ALTER TABLE `storeup`
  ADD UNIQUE KEY `uk_storeup_user_ref` (`userid`,`refid`,`tablename`);
