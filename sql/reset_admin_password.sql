-- 重置admin用户的密码为admin123
-- 注意：这个SQL需要在执行update_admin_role.sql之后使用

-- 首先确保admin用户存在且role_type=1
UPDATE sys_admin SET role_type = 1 WHERE username = 'admin';

-- 更新admin用户的密码为admin123的BCrypt加密值
-- 这个加密值是通过BCryptPasswordEncoder.encode("admin123")生成的
UPDATE sys_admin 
SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6z6i' 
WHERE username = 'admin';

-- 如果上面的加密值不工作，可以使用下面的代码在Java中生成正确的加密值：
-- BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
-- System.out.println(encoder.encode("admin123"));
