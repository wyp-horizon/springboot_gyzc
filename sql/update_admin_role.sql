-- 更新管理员表，添加角色类型字段
ALTER TABLE sys_admin ADD COLUMN role_type INT DEFAULT 2 COMMENT '角色类型：1-超级管理员，2-管理员，3-审核员';

-- 更新现有的超级管理员为roleType=1
UPDATE sys_admin SET role_type = 1 WHERE is_super = 1 OR username = 'admin';

-- 更新其他管理员为roleType=2
UPDATE sys_admin SET role_type = 2 WHERE role_type IS NULL OR role_type = 0;

-- 重置admin用户密码为admin123（BCrypt加密）
-- 注意：如果数据库中已存在admin用户，你可以选择执行下面的更新
-- UPDATE sys_admin SET password = '$2a$10$D9zQmBd6rJtHq0fG6yWf7eCz6uQ8rT8uQ8rT8uQ8rT8uQ8rT8uQ8u' WHERE username = 'admin';
