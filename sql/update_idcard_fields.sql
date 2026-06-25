-- 修改身份证字段为 LONGTEXT 类型以支持存储 base64 图片
USE charity_db;

ALTER TABLE sys_user 
MODIFY COLUMN id_card_front LONGTEXT COMMENT '身份证正面照片',
MODIFY COLUMN id_card_back LONGTEXT COMMENT '身份证反面照片';

-- 同时也修改 avatar 字段以防万一
ALTER TABLE sys_user 
MODIFY COLUMN avatar LONGTEXT COMMENT '用户头像';

SELECT '数据库字段更新完成！' AS message;
