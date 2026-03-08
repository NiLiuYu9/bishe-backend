-- 用户表添加 ak/sk 字段
ALTER TABLE `sys_user` ADD COLUMN `access_key` VARCHAR(64) COMMENT 'AccessKey' AFTER `avatar`;
ALTER TABLE `sys_user` ADD COLUMN `secret_key` VARCHAR(64) COMMENT 'SecretKey' AFTER `access_key`;

-- 用户API配额表
CREATE TABLE IF NOT EXISTS `user_api_quota` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `api_id` BIGINT NOT NULL COMMENT 'API ID',
    `total_count` INT NOT NULL DEFAULT 0 COMMENT '总购买次数',
    `used_count` INT NOT NULL DEFAULT 0 COMMENT '已使用次数',
    `remaining_count` INT NOT NULL DEFAULT 0 COMMENT '剩余次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_api` (`user_id`, `api_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_api_id` (`api_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户API配额表';
