-- =====================================================
-- 公益众筹与社会救助平台 - 实名认证及关联测试数据
-- 数据库版本：MySQL 8.0
-- 创建日期：2024
-- =====================================================

USE charity_db;

-- =====================================================
-- 1. 用户数据（含实名认证信息）
-- =====================================================

-- 插入测试用户数据（如果不存在）
INSERT IGNORE INTO `sys_user` (`id`, `username`, `password`, `nickname`, `avatar`, `phone`, `email`, `real_name`, `id_card`, `is_verified`, `id_card_front`, `id_card_back`, `verify_status`, `verify_opinion`, `verify_time`, `user_type`, `status`, `love_value`, `level`, `create_time`, `update_time`) VALUES
(1, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', NULL, '13800138001', 'zhangsan@example.com', '张三', '110101199001011234', 1, 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=400', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=400', 'approved', NULL, DATE_SUB(NOW(), INTERVAL 10 DAY), 1, 1, 100, 2, DATE_SUB(NOW(), INTERVAL 30 DAY), NOW()),
(2, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', NULL, '13800138002', 'lisi@example.com', '李四', '110101199102022345', 0, 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=400', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=400', 'pending', NULL, NULL, 1, 1, 50, 1, DATE_SUB(NOW(), INTERVAL 20 DAY), NOW()),
(3, 'wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', NULL, '13800138003', 'wangwu@example.com', '王五', '110101199203033456', 0, 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=400', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=400', 'pending', NULL, NULL, 1, 1, 30, 1, DATE_SUB(NOW(), INTERVAL 15 DAY), NOW()),
(4, 'zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', NULL, '13800138004', 'zhaoliu@example.com', '赵六', '110101199304044567', 0, 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=400', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=400', 'rejected', '身份证照片模糊，请重新上传', DATE_SUB(NOW(), INTERVAL 5 DAY), 1, 1, 20, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),
(5, 'sunqi', 'e10adc3949ba59abbe56e057f20f883e', '孙七', NULL, '13800138005', 'sunqi@example.com', '孙七', '110101199405055678', 1, 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=400', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=400', 'approved', NULL, DATE_SUB(NOW(), INTERVAL 15 DAY), 1, 1, 200, 3, DATE_SUB(NOW(), INTERVAL 40 DAY), NOW());

-- =====================================================
-- 2. 众筹项目数据（关联测试用户）
-- =====================================================

INSERT IGNORE INTO `crowd_project` (`id`, `user_id`, `title`, `category`, `cover_image`, `images`, `description`, `target_amount`, `current_amount`, `donor_count`, `days`, `end_time`, `beneficiary_name`, `beneficiary_relation`, `province`, `city`, `district`, `address`, `medical_certificate`, `poverty_certificate`, `id_card_front`, `id_card_back`, `other_materials`, `status`, `audit_opinion`, `is_recommend`, `is_urgent`, `view_count`, `share_count`, `like_count`, `create_time`, `update_time`) VALUES
(1, 1, '白血病患儿治疗', 'disease', 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=600', '["https://images.unsplash.com/photo-1559757175-5700dde675bc?w=600"]', '小明今年5岁，患有急性淋巴细胞白血病，需要进行骨髓移植手术。手术费用需要50万元，家庭经济困难，希望得到社会帮助。', 500000.00, 250000.00, 150, 60, DATE_ADD(NOW(), INTERVAL 60 DAY), '小明', '父子', '北京市', '北京市', '朝阳区', '朝阳区xxx街道xxx号', 'https://via.placeholder.com/400', 'https://via.placeholder.com/400', 'https://via.placeholder.com/400', 'https://via.placeholder.com/400', '["https://via.placeholder.com/400"]', 'fundraising', NULL, 1, 1, 5000, 200, 150, DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),
(2, 5, '山区留守儿童助学', 'poverty', 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600', '["https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600"]', '为贵州省某山区小学的留守儿童提供学习用品和营养餐，预计需要10万元。', 100000.00, 45000.00, 80, 45, DATE_ADD(NOW(), INTERVAL 45 DAY), '山区儿童', '志愿者', '贵州省', '黔东南州', '从江县', '从江县xxx乡xxx村', NULL, NULL, NULL, NULL, NULL, 'fundraising', NULL, 1, 0, 3000, 100, 80, DATE_SUB(NOW(), INTERVAL 15 DAY), NOW()),
(3, 2, '残疾人康复治疗', 'disease', 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600', '["https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600"]', '为村里的残疾人购买康复器材，帮助他们进行康复训练。需要轮椅、拐杖等器材，预计需要5万元。', 50000.00, 0.00, 0, 30, DATE_ADD(NOW(), INTERVAL 30 DAY), '残疾人', '志愿者', '河北省', '石家庄市', '正定县', '正定县xxx乡xxx村', NULL, NULL, NULL, NULL, NULL, 'pending', NULL, 0, 0, 0, 0, 0, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(4, 3, '水灾家庭重建', 'disaster', 'https://images.unsplash.com/photo-1547683905079-89075618a608?w=600', '["https://images.unsplash.com/photo-1547683905079-89075618a608?w=600"]', '洪水冲毁了家园，需要重建房屋和购买基本生活用品，预计需要20万元。', 200000.00, 0.00, 0, 60, DATE_ADD(NOW(), INTERVAL 60 DAY), '受灾家庭', '本人', '湖南省', '岳阳市', '华容县', '华容县xxx乡xxx村', NULL, NULL, NULL, NULL, NULL, 'pending', NULL, 0, 1, 0, 0, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW());

-- =====================================================
-- 3. 捐款记录数据（关联用户和项目）
-- =====================================================

INSERT IGNORE INTO `crowd_donation` (`id`, `project_id`, `user_id`, `order_no`, `amount`, `message`, `is_anonymous`, `donor_name`, `pay_type`, `pay_status`, `pay_time`, `create_time`) VALUES
(1, 1, 5, 'CD202401010001', 1000.00, '希望孩子早日康复', 0, '孙七', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY)),
(2, 1, 2, 'CD202401020002', 500.00, '加油！', 0, '李四', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY)),
(3, 1, 3, 'CD202401030003', 200.00, '', 1, '匿名用户', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
(4, 2, 1, 'CD202401040004', 300.00, '为孩子们出一份力', 0, '张三', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 14 DAY)),
(5, 2, 3, 'CD202401050005', 100.00, '希望孩子们能好好学习', 0, '王五', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 13 DAY), DATE_SUB(NOW(), INTERVAL 13 DAY)),
(6, 1, 4, 'CD202401060006', 500.00, '一点心意', 0, '赵六', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY));

-- =====================================================
-- 4. 旧物捐赠数据（关联测试用户）
-- =====================================================

INSERT IGNORE INTO `donate_item` (`id`, `user_id`, `title`, `category`, `images`, `description`, `quantity`, `condition`, `donate_type`, `province`, `city`, `district`, `address`, `receiver_name`, `receiver_phone`, `status`, `audit_opinion`, `is_public`, `view_count`, `create_time`, `update_time`) VALUES
(1, 2, '儿童冬季棉衣20件', 'clothes', '["https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=400"]', '家里孩子穿不下的棉衣，成色很好，希望能送给需要的孩子', 20, 'good', 'express', '北京市', '北京市', '海淀区', '海淀区xxx街道xxx号', '李四', '13800138002', 'pending', NULL, 1, 0, NOW(), NOW()),
(2, 1, '小学生课外读物100本', 'books', '["https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400"]', '家里的课外读物，希望能送给山区的孩子们', 100, 'new', 'self', '北京市', '北京市', '朝阳区', '朝阳区xxx街道xxx号', '张三', '13800138001', 'approved', '审核通过', 1, 100, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(3, 5, '学习文具套装50套', 'stationery', '["https://images.unsplash.com/photo-1513159446162-54eb8bdaa79b?w=400"]', '全新的文具套装，包括书包、铅笔、橡皮等', 50, 'new', 'pickup', '上海市', '上海市', '浦东新区', '浦东新区xxx街道xxx号', '孙七', '13800138005', 'collecting', NULL, 1, 200, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY));

-- =====================================================
-- 5. 旧物需求数据
-- =====================================================

INSERT IGNORE INTO `donate_need` (`id`, `title`, `category`, `cover_image`, `description`, `items`, `total_quantity`, `received_quantity`, `season`, `target_people`, `province`, `city`, `district`, `address`, `school_name`, `contact_name`, `contact_phone`, `status`, `is_recommend`, `end_time`, `view_count`, `create_time`, `update_time`) VALUES
(1, '山区小学冬季衣物', 'clothes', 'https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=600', '贵州省某山区小学需要冬季衣物，适合6-12岁儿童', '[{"name":"儿童棉衣","quantity":50},{"name":"儿童裤子","quantity":50},{"name":"儿童鞋子","quantity":50}]', 150, 30, 'winter', 'child', '贵州省', '黔东南州', '从江县', '从江县xxx乡xxx村', '从江县xxx小学', '王老师', '13900139001', 'active', 1, DATE_ADD(NOW(), INTERVAL 90 DAY), 1500, DATE_SUB(NOW(), INTERVAL 20 DAY), NOW()),
(2, '希望小学图书', 'books', 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600', '云南省某希望小学需要课外读物和教材', '[{"name":"课外读物","quantity":200},{"name":"教材","quantity":100}]', 300, 80, 'spring', 'student', '云南省', '昭通市', '镇雄县', '镇雄县xxx乡xxx村', '镇雄县xxx希望小学', '李老师', '13900139002', 'active', 1, DATE_ADD(NOW(), INTERVAL 60 DAY), 800, DATE_SUB(NOW(), INTERVAL 15 DAY), NOW());

-- =====================================================
-- 测试数据插入完成
-- =====================================================

SELECT '实名认证及关联测试数据插入成功！' AS message;
