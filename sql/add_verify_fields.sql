-- =====================================================
-- 公益众筹与社会救助平台 - 添加实名认证审核字段
-- 数据库版本：MySQL 8.0
-- 创建日期：2024
-- =====================================================

USE charity_db;

-- 为用户表添加实名认证审核相关字段
ALTER TABLE `sys_user` 
ADD COLUMN IF NOT EXISTS `id_card_front` VARCHAR(500) DEFAULT NULL COMMENT '身份证正面照片' AFTER `is_verified`,
ADD COLUMN IF NOT EXISTS `id_card_back` VARCHAR(500) DEFAULT NULL COMMENT '身份证反面照片' AFTER `id_card_front`,
ADD COLUMN IF NOT EXISTS `verify_status` VARCHAR(20) DEFAULT 'unsubmitted' COMMENT '认证状态：unsubmitted-未提交 pending-待审核 approved-已通过 rejected-已拒绝' AFTER `id_card_back`,
ADD COLUMN IF NOT EXISTS `verify_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见' AFTER `verify_status`,
ADD COLUMN IF NOT EXISTS `verify_time` DATETIME DEFAULT NULL COMMENT '审核时间' AFTER `verify_opinion`,
ADD COLUMN IF NOT EXISTS `verify_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID' AFTER `verify_time`;

-- 添加索引
ALTER TABLE `sys_user` ADD INDEX IF NOT EXISTS `idx_verify_status` (`verify_status`);

SELECT '实名认证审核字段添加成功！' AS message;
