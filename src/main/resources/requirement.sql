CREATE TABLE `requirement` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `title` VARCHAR(100) NOT NULL,
  `description` VARCHAR(2000),
  `request_params` TEXT,
  `response_params` TEXT,
  `budget` DECIMAL(10,2) NOT NULL,
  `deadline` DATETIME,
  `status` VARCHAR(20) DEFAULT 'open',
  `create_time` DATETIME,
  `update_time` DATETIME,
  `deleted` TINYINT DEFAULT 0
);

CREATE TABLE `requirement_applicant` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `requirement_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `description` VARCHAR(500),
  `status` VARCHAR(20) DEFAULT 'pending',
  `apply_time` DATETIME
);