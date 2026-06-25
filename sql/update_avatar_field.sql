-- 修改用户表和管理员表的 avatar 字段类型
-- 从 VARCHAR(500) 改为 TEXT 类型，以支持存储 base64 编码的图片

USE charity_db;

-- 修改用户表的 avatar 字段
ALTER TABLE `sys_user` MODIFY COLUMN `avatar` TEXT DEFAULT NULL COMMENT '头像';

-- 修改管理员表的 avatar 字段
ALTER TABLE `sys_admin` MODIFY COLUMN `avatar` TEXT DEFAULT NULL COMMENT '头像';

-- 输出成功信息
SELECT '数据库字段修改成功！' AS message;
