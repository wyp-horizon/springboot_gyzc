-- =====================================================
-- 添加项目延期申请表
-- =====================================================

USE charity_db;

-- 项目延期申请表
CREATE TABLE IF NOT EXISTS `crowd_project_extension` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '延期申请ID',
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `user_id` BIGINT NOT NULL COMMENT '申请人ID',
    `extension_days` INT NOT NULL COMMENT '延期天数',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '延期原因',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核 approved-已通过 rejected-已驳回',
    `audit_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目延期申请表';

-- 添加用户表的身份证照片字段（如果还没有的话）
ALTER TABLE `sys_user` 
ADD COLUMN IF NOT EXISTS `id_card_front` VARCHAR(500) DEFAULT NULL COMMENT '身份证正面照片' AFTER `id_card`,
ADD COLUMN IF NOT EXISTS `id_card_back` VARCHAR(500) DEFAULT NULL COMMENT '身份证反面照片' AFTER `id_card_front`,
ADD COLUMN IF NOT EXISTS `verify_status` VARCHAR(20) DEFAULT NULL COMMENT '审核状态：pending-待审核 approved-已通过 rejected-已驳回' AFTER `id_card_back`,
ADD COLUMN IF NOT EXISTS `verify_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见' AFTER `verify_status`,
ADD COLUMN IF NOT EXISTS `verify_time` DATETIME DEFAULT NULL COMMENT '审核时间' AFTER `verify_opinion`,
ADD COLUMN IF NOT EXISTS `verify_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID' AFTER `verify_time`;
