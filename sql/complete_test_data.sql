-- =====================================================
-- 公益众筹与社会救助平台 - 完整测试数据SQL脚本
-- 数据库版本：MySQL 8.0
-- 创建日期：2024
-- =====================================================

USE charity_db;

-- =====================================================
-- 1. 广告数据
-- =====================================================

INSERT INTO `sys_ad` (`id`, `title`, `image_url`, `link_url`, `content`, `platform`, `position`, `ad_type`, `sort`, `status`, `start_time`, `end_time`, `create_time`, `update_time`) VALUES
(1, '汇聚爱心，共创美好', 'https://images.unsplash.com/photo-1532629345422-7515f3d16bb6?w=800', '/project', '点击参与公益活动，帮助更多需要帮助的人', 'pc', 'home_top', 'image', 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), NOW(), NOW()),
(2, '公益路上，你我同行', 'https://images.unsplash.com/photo-1594608661623-aa0bd3a69d98?w=800', '/donation', '旧物捐赠，让爱延续', 'pc', 'home_middle', 'image', 2, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), NOW(), NOW()),
(3, '爱心捐款温暖人心', 'https://images.unsplash.com/photo-1559027615-cd4628902d48?w=800', '/project', '每一分捐款都是一份希望', 'pc', 'home_bottom', 'image', 3, 0, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), NOW(), NOW()),
(4, '平台公告', NULL, '/notice', '最新平台公告，及时了解平台动态', 'all', 'sidebar', 'text', 4, 1, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), NOW(), NOW());

-- =====================================================
-- 2. 待审核众筹项目数据
-- =====================================================

INSERT INTO `crowd_project` (`id`, `user_id`, `title`, `category`, `cover_image`, `images`, `description`, `target_amount`, `current_amount`, `donor_count`, `days`, `end_time`, `beneficiary_name`, `beneficiary_relation`, `province`, `city`, `district`, `address`, `medical_certificate`, `poverty_certificate`, `id_card_front`, `id_card_back`, `other_materials`, `status`, `audit_opinion`, `is_recommend`, `is_urgent`, `view_count`, `share_count`, `like_count`, `create_time`, `update_time`) VALUES
(7, 3, '先天性心脏病患儿手术费', 'disease', 'https://images.unsplash.com/photo-1559757175-5700dde675bc?w=600', '["https://images.unsplash.com/photo-1559757175-5700dde675bc?w=600", "https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=600"]', '小刚今年3岁，患有先天性心脏病，需要尽快手术。手术费用需要25万元，家庭经济困难，希望得到社会帮助。', 250000.00, 0.00, 0, 45, DATE_ADD(NOW(), INTERVAL 45 DAY), '小刚', '父子', '山东省', '济南市', '历下区', '历下区xxx街道xxx号', 'https://via.placeholder.com/400', 'https://via.placeholder.com/400', 'https://via.placeholder.com/400', 'https://via.placeholder.com/400', '["https://via.placeholder.com/400"]', 'pending', NULL, 0, 1, 0, 0, 0, NOW(), NOW()),
(8, 4, '乡村图书馆建设', 'poverty', 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600', '["https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=600"]', '为乡村小学建设一座图书馆，让孩子们有书读。需要购买图书和书架，预计需要8万元。', 80000.00, 0.00, 0, 60, DATE_ADD(NOW(), INTERVAL 60 DAY), '乡村学生', '志愿者', '云南省', '昭通市', '镇雄县', '镇雄县xxx乡xxx村', NULL, NULL, NULL, NULL, NULL, 'pending', NULL, 0, 0, 0, 0, 0, NOW(), NOW()),
(9, 1, '残疾人康复器材', 'disease', 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600', '["https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=600"]', '为村里的残疾人购买康复器材，帮助他们进行康复训练。需要轮椅、拐杖等器材，预计需要5万元。', 50000.00, 0.00, 0, 30, DATE_ADD(NOW(), INTERVAL 30 DAY), '残疾人', '志愿者', '河北省', '石家庄市', '正定县', '正定县xxx乡xxx村', NULL, NULL, NULL, NULL, NULL, 'rejected', '资料不完整，请补充更多证明材料', 0, 0, 0, 0, 0, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

-- =====================================================
-- 3. 旧物捐赠数据
-- =====================================================

INSERT INTO `donate_item` (`id`, `user_id`, `title`, `category`, `images`, `description`, `quantity`, `condition`, `donate_type`, `province`, `city`, `district`, `address`, `receiver_name`, `receiver_phone`, `status`, `audit_opinion`, `is_public`, `view_count`, `create_time`, `update_time`) VALUES
(1, 3, '儿童冬季棉衣10件', 'clothes', '["https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=400"]', '家里孩子穿不下的棉衣，成色很好，希望能送给需要的孩子', 10, 'good', 'express', '北京市', '北京市', '朝阳区', '朝阳区xxx街道xxx号', '张三', '13800138003', 'pending', NULL, 1, 0, NOW(), NOW()),
(2, 1, '小学生课外读物50本', 'books', '["https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400"]', '家里的课外读物，希望能送给山区的孩子们', 50, 'new', 'self', '北京市', '北京市', '海淀区', '海淀区xxx街道xxx号', '李四', '13800138001', 'approved', '审核通过', 1, 50, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 2, '学习文具套装20套', 'stationery', '["https://images.unsplash.com/photo-1513159446162-54eb8bdaa79b?w=400"]', '全新的文具套装，包括书包、铅笔、橡皮等', 20, 'new', 'pickup', '上海市', '上海市', '浦东新区', '浦东新区xxx街道xxx号', '王五', '13800138002', 'collecting', NULL, 1, 120, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 4, '成人衣物一批', 'clothes', '["https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=400"]', '家里大人的旧衣服，成色良好', 30, 'normal', 'express', '广东省', '广州市', '天河区', '天河区xxx路xxx号', '赵六', '13800138004', 'sorting', NULL, 0, 80, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 1, '儿童玩具一批', 'other', '["https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=400"]', '孩子们的旧玩具，还很新', 15, 'good', 'self', '北京市', '北京市', '西城区', '西城区xxx街道xxx号', '张三', '13800138001', 'delivering', NULL, 1, 200, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(6, 2, '生活用品套装', 'daily', '["https://images.unsplash.com/photo-1556912173-3bb406ef7e77?w=400"]', '毛巾、牙刷、牙膏等生活用品', 20, 'new', 'pickup', '上海市', '上海市', '静安区', '静安区xxx路xxx号', '李四', '13800138002', 'received', NULL, 1, 350, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY));

-- =====================================================
-- 4. 更多捐款记录数据
-- =====================================================

INSERT INTO `crowd_donation` (`id`, `project_id`, `user_id`, `order_no`, `amount`, `message`, `is_anonymous`, `donor_name`, `pay_type`, `pay_status`, `pay_time`, `create_time`) VALUES
(9, 2, 3, 'CD202403170009', 50.00, '为孩子们加油', 0, '王五', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 7 HOUR), DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(10, 3, 2, 'CD202403170010', 100.00, '祝老人们身体健康', 0, '李四', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 8 HOUR), DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(11, 5, 4, 'CD202403170011', 200.00, '希望小明早日康复', 0, '赵六', 'wechat', 'paid', DATE_SUB(NOW(), INTERVAL 9 HOUR), DATE_SUB(NOW(), INTERVAL 9 HOUR)),
(12, 6, 1, 'CD202403170012', 300.00, '为灾区人民出一份力', 0, '张三', 'alipay', 'paid', DATE_SUB(NOW(), INTERVAL 10 HOUR), DATE_SUB(NOW(), INTERVAL 10 HOUR));

-- =====================================================
-- 完整测试数据插入完成
-- =====================================================

SELECT '完整测试数据插入成功！' AS message;
