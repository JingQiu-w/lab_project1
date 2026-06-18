-- ============================================
-- 设备使用记录表 (equipment_usage_log)
-- 用于追踪设备的每次使用情况
-- ============================================

CREATE TABLE IF NOT EXISTS `equipment_usage_log` (
    `log_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `equipment_id` BIGINT NOT NULL COMMENT '设备ID',
    `equipment_name` VARCHAR(100) DEFAULT NULL COMMENT '设备名称',
    `equipment_code` VARCHAR(50) DEFAULT NULL COMMENT '设备编号',
    `user_id` BIGINT NOT NULL COMMENT '使用者ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '使用者姓名',
    `user_role` VARCHAR(20) DEFAULT NULL COMMENT '使用者角色',
    `usage_purpose` VARCHAR(200) DEFAULT NULL COMMENT '使用目的',
    `lab_name` VARCHAR(100) DEFAULT NULL COMMENT '使用地点/实验室',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始使用时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束使用时间',
    `duration_minutes` INT DEFAULT NULL COMMENT '使用时长（分钟）',
    `usage_status` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '使用状态：NORMAL-正常, ISSUE-有问题, DAMAGE-损坏',
    `usage_notes` VARCHAR(500) DEFAULT NULL COMMENT '使用备注/问题描述',
    `return_condition` INT DEFAULT 1 COMMENT '归还时设备状态：1-完好, 2-轻微磨损, 3-有问题, 4-损坏',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`log_id`),
    INDEX `idx_equipment_id` (`equipment_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_start_time` (`start_time`),
    INDEX `idx_usage_status` (`usage_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备使用记录表';

-- ============================================
-- 示例数据插入（可选）
-- ============================================

-- 插入一些测试数据
-- INSERT INTO `equipment_usage_log` 
-- (`equipment_id`, `equipment_name`, `equipment_code`, `user_id`, `user_name`, `user_role`, 
--  `usage_purpose`, `lab_name`, `start_time`, `end_time`, `duration_minutes`, 
--  `usage_status`, `usage_notes`, `return_condition`)
-- VALUES
-- (1, '光学显微镜', 'EQ-001', 2, '张三', 'STUDENT', '细胞观察实验', '生物实验室A101', 
--  '2024-01-15 09:00:00', '2024-01-15 11:30:00', 150, 'NORMAL', '设备运行正常', 1),
-- (2, '电子天平', 'EQ-002', 3, '李四', 'TEACHER', '化学实验教学', '化学实验室B202', 
--  '2024-01-16 14:00:00', '2024-01-16 16:00:00', 120, 'NORMAL', NULL, 1);