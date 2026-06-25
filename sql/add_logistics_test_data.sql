USE charity_db;

INSERT IGNORE INTO donate_item (id, user_id, title, category, description, quantity, `condition`, donate_type, province, city, district, address, receiver_name, receiver_phone, express_company, express_no, status, is_public, create_time, update_time) VALUES
(10, 1, '冬季儿童棉衣10件', 'clothes', '孩子们穿不下的棉衣，成色很好', 10, 'good', 'express', '北京市', '北京市', '朝阳区', '朝阳区xxx街道xxx号', '张三', '13800138001', 'shunfeng', 'SF1234567890123', 'delivering', 1, NOW(), NOW()),
(11, 2, '小学生课外读物50本', 'books', '家里的课外读物，希望能送给山区的孩子们', 50, 'new', 'self', '上海市', '上海市', '浦东新区', '浦东新区xxx街道xxx号', '李四', '13800138002', 'yuantong', 'YT0987654321098', 'sorting', 1, NOW(), NOW()),
(12, 3, '学习文具套装20套', 'stationery', '全新的文具套装，包括书包、铅笔、橡皮等', 20, 'new', 'pickup', '广东省', '广州市', '天河区', '天河区xxx路xxx号', '王五', '13800138003', 'zhongtong', 'ZT1122334455667', 'approved', 1, NOW(), NOW());

SELECT '物流测试数据添加成功！' AS message;
