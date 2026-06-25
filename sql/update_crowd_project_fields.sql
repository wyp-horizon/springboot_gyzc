-- 修改众筹项目表字段长度，支持 base64 图片
USE charity_db;

-- 将 cover_image 字段改为 TEXT 类型以支持更长的 base64 数据
ALTER TABLE `crowd_project` 
MODIFY COLUMN `cover_image` TEXT DEFAULT NULL COMMENT '封面图';

-- 同时修改其他可能需要长文本的字段
ALTER TABLE `crowd_project` 
MODIFY COLUMN `medical_certificate` TEXT DEFAULT NULL COMMENT '医疗证明';

ALTER TABLE `crowd_project` 
MODIFY COLUMN `poverty_certificate` TEXT DEFAULT NULL COMMENT '贫困证明';

ALTER TABLE `crowd_project` 
MODIFY COLUMN `id_card_front` TEXT DEFAULT NULL COMMENT '身份证正面';

ALTER TABLE `crowd_project` 
MODIFY COLUMN `id_card_back` TEXT DEFAULT NULL COMMENT '身份证反面';
