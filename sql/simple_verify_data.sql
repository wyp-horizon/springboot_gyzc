USE charity_db;

-- 插入测试用户数据
INSERT IGNORE INTO `sys_user` (`id`, `username`, `password`, `nickname`, `real_name`, `id_card`, `is_verified`, `verify_status`)
VALUES
(1, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', '张三', '110101199001011234', 1, 'approved'),
(2, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', '李四', '110101199102022345', 0, 'pending'),
(3, 'wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', '王五', '110101199203033456', 0, 'pending'),
(4, 'zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '赵六', '110101199304044567', 0, 'rejected');

SELECT '测试数据插入成功！' AS message;
