-- API类型表
CREATE TABLE IF NOT EXISTS `api_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(50) NOT NULL COMMENT '类型名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '类型描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态 active/inactive',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API类型表';

-- API信息表
CREATE TABLE IF NOT EXISTS `api_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `type_id` BIGINT NOT NULL COMMENT '类型ID',
    `user_id` BIGINT NOT NULL COMMENT '开发者ID',
    `name` VARCHAR(100) NOT NULL COMMENT 'API名称',
    `description` VARCHAR(1000) DEFAULT NULL COMMENT 'API描述',
    `method` VARCHAR(10) NOT NULL DEFAULT 'GET' COMMENT '请求方法 GET/POST/PUT/DELETE',
    `endpoint` VARCHAR(255) NOT NULL COMMENT '接口地址',
    `request_params` JSON DEFAULT NULL COMMENT '请求参数JSON',
    `response_params` JSON DEFAULT NULL COMMENT '响应参数JSON',
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格',
    `price_unit` VARCHAR(20) NOT NULL DEFAULT 'per_call' COMMENT '价格单位 per_call/per_month/per_year',
    `call_limit` INT NOT NULL DEFAULT 0 COMMENT '调用限制 0表示无限制',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态 pending/approved/rejected/offline',
    `doc_url` VARCHAR(255) DEFAULT NULL COMMENT '文档地址',
    `rating` DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分 0-5',
    `invoke_count` BIGINT DEFAULT 0 COMMENT '总调用次数',
    `success_count` BIGINT DEFAULT 0 COMMENT '成功次数',
    `fail_count` BIGINT DEFAULT 0 COMMENT '失败次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_type_id` (`type_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API信息表';

-- API测试记录表
CREATE TABLE IF NOT EXISTS `api_test_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `api_id` BIGINT NOT NULL COMMENT 'API ID',
    `api_name` VARCHAR(100) DEFAULT NULL COMMENT 'API名称',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `params` JSON DEFAULT NULL COMMENT '请求参数JSON',
    `result` JSON DEFAULT NULL COMMENT '响应结果JSON',
    `success` TINYINT DEFAULT 0 COMMENT '是否成功 0-失败 1-成功',
    `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    `response_time` INT DEFAULT NULL COMMENT '响应时间(毫秒)',
    `status_code` INT DEFAULT NULL COMMENT 'HTTP状态码',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_api_id` (`api_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API测试记录表';
