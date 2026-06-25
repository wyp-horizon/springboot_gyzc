
-- 修改众筹项目表的图片字段为 LONGTEXT 类型以支持存储 base64 编码的图片
-- 执行日期：2026-04-22

USE charity_db;

-- 修改众筹项目表的图片字段
ALTER TABLE `crowd_project` 
MODIFY COLUMN `cover_image` LONGTEXT COMMENT '封面图',
MODIFY COLUMN `medical_certificate` LONGTEXT COMMENT '医疗证明',
MODIFY COLUMN `poverty_certificate` LONGTEXT COMMENT '贫困证明',
MODIFY COLUMN `id_card_front` LONGTEXT COMMENT '身份证正面',
MODIFY COLUMN `id_card_back` LONGTEXT COMMENT '身份证反面';

-- 输出修改成功的提示
SELECT '项目表图片字段修改成功！' AS message;
