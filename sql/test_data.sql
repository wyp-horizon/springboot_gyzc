-- =====================================================
-- 公益众筹与社会救助平台 - 测试数据SQL脚本
-- 数据库版本：MySQL 8.0
-- 创建日期：2024
-- =====================================================

USE charity_db;

-- =====================================================
-- 1. 用户数据
-- =====================================================

INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `avatar`, `phone`, `email`, `real_name`, `id_card`, `is_verified`, `user_type`, `status`, `love_value`, `level`) VALUES
(1, 'zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6z6i', '张三', 'https://via.placeholder.com/100', '13800138001', 'zhangsan@example.com', '张三', '110101199001011234', 1, 1, 1, 1500, 3),
(2, 'lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6z6i', '李四', 'https://via.placeholder.com/100', '13800138002', 'lisi@example.com', '李四', '110101199102022345', 1, 1, 1, 800, 2),
(3, 'wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6z6i', '王五', 'https://via.placeholder.com/100', '13800138003', 'wangwu@example.com', '王五', '110101199203033456', 0, 1, 1, 300, 1),
(4, 'zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6z6i', '赵六', 'https://via.placeholder.com/100', '13800138004', 'zhaoliu@example.com', NULL, NULL, 0, 1, 1, 100, 1);

-- =====================================================
-- 2. 轮播图数据
-- =====================================================

INSERT INTO `sys_banner` (`id`, `title`, `image_url`, `link_url`, `platform`, `position`, `sort`, `status`, `create_time`) VALUES
(1, '汇聚爱心，共创美好', 'https://images.unsplash.com/photo-1532629345422-7515f3d16bb6?w=1200', '/project', 'pc', 'home', 1, 1, NOW()),
(2, '公益路上，你我同行', 'https://images.unsplash.com/photo-1594608661623-aa0bd3a69d98?w=1200', '/project', 'pc', 'home', 2, 1, NOW()),
(3, '用爱温暖每一个人', 'https://images.unsplash.com/photo-1559027615-cd4628902d48?w=1200', '/donation', 'pc', 'home', 3, 1, NOW()),
(4, '旧物捐赠，让爱延续', 'https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=1200', '/donation', 'pc', 'home', 4, 1, NOW());

-- =====================================================
-- 3. 众筹项目数据
-- =====================================================

INSERT INTO `crowd_project` (`id`, `user_id`, `title`, `category`, `cover_image`, `description`, `target_amount`, `current_amount`, `donor_count`, `days`, `end_time`, `beneficiary_name`, `beneficiary_relation`, `province`, `city`, `district`, `address`, `status`, `is_recommend`, `is_urgent`, `view_count`, `share_count`, `like_count`, `create_time`, `update_time`) VALUES
(1, 1, '白血病患儿小美的治疗费用', 'disease', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=600', '小美今年8岁，不幸患上白血病，需要大量治疗费用。目前已经进行了第一阶段的化疗，后续还需要进行骨髓移植手术，手术费用加上后期的康复治疗需要50万元。小美的父母都是普通工人，家里已经花光了所有积蓄，还欠了很多外债。希望社会各界的爱心人士能够伸出援手，帮助小美度过难关，让她能够重新回到校园，和其他小朋友一样快乐成长。', 500000.00, 325000.00, 1256, 60, DATE_ADD(NOW(), INTERVAL 60 DAY), '小美', '父女', '北京市', '北京市', '朝阳区', '朝阳区xxx街道xxx号', 'fundraising', 1, 1, 8562, 1256, 325, NOW(), NOW()),
(2, 2, '贫困山区学校建设', 'poverty', 'https://images.unsplash.com/photo-1509062522246-3755977927d7?w=600', '为山区孩子建设一所新学校，让他们有书读，有良好的学习环境。该学校位于贵州省黔东南州，目前有200多名学生在破旧的教室里上课。我们计划建设一栋三层教学楼，配备现代化的教学设备，预计需要200万元。希望大家能够伸出援手，为孩子们的未来贡献一份力量。', 200000.00, 180000.00, 892, 90, DATE_ADD(NOW(), INTERVAL 90 DAY), '山区学生', '项目发起人', '贵州省', '黔东南州', '凯里市', '凯里市xxx镇xxx村', 'fundraising', 1, 0, 6523, 892, 256, NOW(), NOW()),
(3, 1, '孤寡老人生活帮扶', 'poverty', 'https://images.unsplash.com/photo-1516307365426-bea591f05011?w=600', '帮助村里的孤寡老人，让他们安度晚年，感受到社会的温暖。这个村子有30多位孤寡老人，他们大多没有子女照顾，生活十分困难。我们计划为每位老人提供生活物资和定期的医疗检查，预计需要10万元。希望大家能够献出爱心，让老人们感受到社会的温暖。', 100000.00, 75000.00, 567, 45, DATE_ADD(NOW(), INTERVAL 45 DAY), '孤寡老人', '志愿者', '河南省', '周口市', '太康县', '太康县xxx乡xxx村', 'fundraising', 0, 0, 4236, 567, 189, NOW(), NOW()),
(4, 3, '残疾儿童康复训练', 'disease', 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600', '为残疾儿童提供康复训练，帮助他们恢复健康，快乐成长。这批孩子共有20名，他们大多患有脑瘫、自闭症等疾病，需要长期的康复训练。康复训练费用昂贵，很多家庭难以承担。我们计划为这些孩子提供一年的康复训练，预计需要15万元。希望大家能够伸出援手，帮助这些孩子。', 150000.00, 95000.00, 423, 60, DATE_ADD(NOW(), INTERVAL 60 DAY), '残疾儿童', '康复中心', '江苏省', '南京市', '玄武区', '玄武区xxx路xxx号', 'fundraising', 0, 1, 3892, 423, 156, NOW(), NOW()),
(5, 2, '先天性心脏病患儿手术', 'disease', 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=600', '小明患有先天性心脏病，需要手术治疗，恳请大家帮助。小明今年5岁，出生时就被诊断出患有先天性心脏病，医生说需要尽快手术，否则会有生命危险。手术费用加上后期的康复治疗需要30万元。小明的父母都是农民工，家里经济条件十分困难，希望大家能够伸出援手，救救这个可怜的孩子。', 300000.00, 210000.00, 789, 30, DATE_ADD(NOW(), INTERVAL 30 DAY), '小明', '父子', '四川省', '成都市', '武侯区', '武侯区xxx街道xxx号', 'fundraising', 1, 1, 7523, 789, 289, NOW(), NOW()),
(6, 4, '灾区重建家园', 'disaster', 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=600', '帮助受灾群众重建家园，让他们早日恢复正常生活。这场洪水冲毁了50多户村民的房屋，他们现在只能住在临时安置点。我们计划帮助这些村民重建家园，预计需要50万元。希望大家能够伸出援手，帮助灾区人民度过难关。', 500000.00, 420000.00, 1567, 120, DATE_ADD(NOW(), INTERVAL 120 DAY), '受灾群众', '村干部', '湖南省', '岳阳市', '平江县', '平江县xxx镇xxx村', 'fundraising', 1, 0, 9236, 1567, 423, NOW(), NOW());

-- =====================================================
-- 4. 捐款记录数据
-- =====================================================

INSERT INTO `crowd_donation` (`id`, `project_id`, `user_id`, `order_no`, `amount`, `message`, `is_anonymous`, `donor_name`, `pay_type`, `pay_status`, `pay_time`, `create_time`) VALUES
(1, 1, 2, 'CD202403160001', 100.00, '祝小美早日康复！', 0, '李四', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 10 MINUTE), DATE_SUB(NOW(), INTERVAL 10 MINUTE)),
(2, 1, 3, 'CD202403160002', 200.00, '爱心捐款', 0, '王五', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 30 MINUTE), DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(3, 1, NULL, 'CD202403160003', 50.00, '加油！', 1, '爱心人士', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(4, 1, 4, 'CD202403160004', 500.00, '尽绵薄之力，希望能帮到你', 0, '赵六', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(5, 2, 1, 'CD202403160005', 100.00, '为山区孩子贡献一份力量', 0, '张三', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(6, 2, 2, 'CD202403160006', 300.00, '希望孩子们早日有新教室', 0, '李四', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(7, 3, 3, 'CD202403160007', 50.00, '祝老人们身体健康', 0, '王五', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(8, 4, 1, 'CD202403160008', 200.00, '希望孩子们早日康复', 0, '张三', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 6 HOUR));

-- =====================================================
-- 5. 公告/资讯数据
-- =====================================================

INSERT INTO `sys_notice` (`id`, `title`, `content`, `cover_image`, `type`, `is_top`, `view_count`, `status`, `publish_time`, `create_time`) VALUES
(1, '平台正式上线公告', '经过团队的不懈努力，公益众筹与社会救助平台正式上线了！我们将致力于为需要帮助的人们提供一个透明、高效的公益平台。', 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=600', 'notice', 1, 15236, 1, NOW(), NOW()),
(2, '平台筹款突破1000万', '截至今日，平台累计筹款已突破1000万元，感谢所有爱心人士的支持和信任！我们将继续努力，为更多需要帮助的人提供服务。', 'https://images.unsplash.com/photo-1529101091764-c3526daf38fe?w=600', 'news', 1, 8562, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, '爱心故事：白血病患儿小美的治疗之路', '这是一个关于白血病患儿小美的真实故事，讲述了她如何与病魔抗争，以及社会各界爱心人士如何帮助她度过难关。', 'https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=600', 'help', 0, 6235, 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
(4, '平台用户使用指南', '为了帮助新用户更好地使用平台，我们特地编写了这份使用指南，包括如何注册、如何发起众筹、如何捐款等内容。', 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=600', 'notice', 0, 4523, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY));

-- =====================================================
-- 6. 旧物需求数据
-- =====================================================

INSERT INTO `donate_need` (`id`, `title`, `category`, `cover_image`, `description`, `items`, `total_quantity`, `received_quantity`, `season`, `target_people`, `province`, `city`, `district`, `address`, `school_name`, `contact_name`, `contact_phone`, `status`, `is_recommend`, `view_count`, `create_time`) VALUES
(1, '贵州黔东南山区小学冬季衣物', 'clothes', 'https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=600', '山区天气寒冷，孩子们急需冬季保暖衣物，包括棉衣、羽绒服、毛衣、保暖裤等。', '["棉衣", "羽绒服", "毛衣", "保暖裤"]', 200, 150, 'winter', 'child', '贵州省', '黔东南州', '凯里市', '凯里市xxx镇xxx村', '凯里市xxx小学', '王校长', '13900139001', 'active', 1, 5236, NOW()),
(2, '云南昭通留守儿童课外读物', 'books', 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600', '希望能给孩子们带来丰富的课外读物，包括童话故事、科普读物、漫画书等，开阔他们的视野。', '["童话故事", "科普读物", "漫画书", "作文选"]', 500, 300, NULL, 'child', '云南省', '昭通市', '镇雄县', '镇雄县xxx乡xxx村', '镇雄县xxx小学', '李老师', '13900139002', 'active', 0, 3892, NOW()),
(3, '四川凉山贫困学生文具', 'stationery', 'https://images.unsplash.com/photo-1513159446162-54eb8bdaa79b?w=600', '孩子们需要基本的学习文具，包括书包、铅笔、橡皮、笔记本、尺子等。', '["书包", "铅笔", "橡皮", "笔记本", "尺子"]', 300, 280, NULL, 'student', '四川省', '凉山州', '昭觉县', '昭觉县xxx乡xxx村', '昭觉县xxx小学', '张老师', '13900139003', 'active', 0, 2563, NOW()),
(4, '福利院老人生活用品', 'daily', 'https://images.unsplash.com/photo-1516307365426-bea591f05011?w=600', '福利院的老人们需要一些生活用品，包括毛巾、牙刷、牙膏、肥皂、洗衣粉等。', '["毛巾", "牙刷", "牙膏", "肥皂", "洗衣粉"]', 150, 50, NULL, 'elderly', '广东省', '广州市', '天河区', '天河区xxx路xxx号', '广州市xxx福利院', '刘院长', '13900139004', 'active', 1, 4236, NOW());

-- =====================================================
-- 测试数据插入完成
-- =====================================================
