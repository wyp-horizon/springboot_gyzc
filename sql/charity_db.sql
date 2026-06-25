-- =====================================================
-- 公益众筹与社会救助平台 - 数据库SQL脚本
-- 数据库版本：MySQL 8.0
-- 创建日期：2024
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS charity_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE charity_db;

-- =====================================================
-- 1. 用户相关表
-- =====================================================

-- 用户表
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
    `is_verified` TINYINT(1) DEFAULT 0 COMMENT '是否实名认证：0-否 1-是',
    `user_type` TINYINT DEFAULT 1 COMMENT '用户类型：1-普通用户 2-救助申请人 3-志愿者 4-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `love_value` INT DEFAULT 0 COMMENT '爱心值',
    `level` INT DEFAULT 1 COMMENT '等级',
    `openid` VARCHAR(100) DEFAULT NULL COMMENT '微信OpenID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 管理员表
CREATE TABLE `sys_admin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
    `is_super` TINYINT(1) DEFAULT 0 COMMENT '是否超级管理员：0-否 1-是',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 角色表
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    `menu_ids` TEXT DEFAULT NULL COMMENT '菜单ID列表，逗号分隔',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    `component` VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    `type` TINYINT DEFAULT 1 COMMENT '菜单类型：1-目录 2-菜单 3-按钮',
    `permission` VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =====================================================
-- 2. 系统配置相关表
-- =====================================================

-- 系统配置表
CREATE TABLE `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT DEFAULT NULL COMMENT '配置值',
    `config_type` VARCHAR(50) DEFAULT 'text' COMMENT '配置类型：text-文本 number-数字 image-图片 boolean-布尔',
    `name` VARCHAR(100) DEFAULT NULL COMMENT '配置名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '配置描述',
    `group_name` VARCHAR(50) DEFAULT 'common' COMMENT '配置分组',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 轮播图表
CREATE TABLE `sys_banner` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '标题',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片地址',
    `link_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    `platform` VARCHAR(20) DEFAULT 'pc' COMMENT '平台：pc-PC端 mini-小程序',
    `position` VARCHAR(50) DEFAULT 'home' COMMENT '位置：home-首页 crowd-众筹页 donate-捐赠页',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 广告表
CREATE TABLE `sys_ad` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '广告ID',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '广告标题',
    `content` TEXT DEFAULT NULL COMMENT '广告内容',
    `image_url` VARCHAR(500) DEFAULT NULL COMMENT '图片地址',
    `link_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    `position` VARCHAR(50) NOT NULL COMMENT '广告位',
    `ad_type` VARCHAR(20) DEFAULT 'image' COMMENT '类型：image-图片 text-文字',
    `platform` VARCHAR(20) DEFAULT 'pc' COMMENT '平台：pc-PC端 mini-小程序 all-全部',
    `click_count` INT DEFAULT 0 COMMENT '点击次数',
    `display_count` INT DEFAULT 0 COMMENT '展示次数',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广告表';

-- 公告/资讯表
CREATE TABLE `sys_notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    `type` VARCHAR(20) DEFAULT 'notice' COMMENT '类型：notice-公告 news-资讯 help-救助新闻',
    `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
    `view_count` INT DEFAULT 0 COMMENT '阅读量',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告/资讯表';

-- 系统日志表
CREATE TABLE `sys_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `type` VARCHAR(20) DEFAULT 'operation' COMMENT '类型：login-登录 operation-操作 exception-异常',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '模块',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `request_uri` VARCHAR(500) DEFAULT NULL COMMENT '请求URI',
    `request_method` VARCHAR(20) DEFAULT NULL COMMENT '请求方法',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `response_result` TEXT DEFAULT NULL COMMENT '响应结果',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `cost_time` BIGINT DEFAULT NULL COMMENT '耗时（毫秒）',
    `exception_detail` TEXT DEFAULT NULL COMMENT '异常详情',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- =====================================================
-- 3. 公益众筹相关表
-- =====================================================

-- 众筹项目表
CREATE TABLE `crowd_project` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '项目ID',
    `user_id` BIGINT NOT NULL COMMENT '发起人ID',
    `title` VARCHAR(200) NOT NULL COMMENT '项目标题',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类：disease-疾病 disaster-灾害 poverty-贫困 other-其他',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    `images` TEXT DEFAULT NULL COMMENT '图片列表，JSON数组',
    `description` TEXT DEFAULT NULL COMMENT '项目描述',
    `target_amount` DECIMAL(12, 2) NOT NULL COMMENT '目标金额',
    `current_amount` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '当前金额',
    `donor_count` INT DEFAULT 0 COMMENT '捐款人数',
    `days` INT NOT NULL COMMENT '筹款天数',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `beneficiary_name` VARCHAR(50) DEFAULT NULL COMMENT '受益人姓名',
    `beneficiary_relation` VARCHAR(50) DEFAULT NULL COMMENT '与受益人关系',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    `medical_certificate` VARCHAR(500) DEFAULT NULL COMMENT '医疗证明',
    `poverty_certificate` VARCHAR(500) DEFAULT NULL COMMENT '贫困证明',
    `id_card_front` VARCHAR(500) DEFAULT NULL COMMENT '身份证正面',
    `id_card_back` VARCHAR(500) DEFAULT NULL COMMENT '身份证反面',
    `other_materials` TEXT DEFAULT NULL COMMENT '其他材料，JSON数组',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核 approved-已通过 rejected-已驳回 fundraising-筹款中 ended-已结束',
    `audit_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `is_recommend` TINYINT(1) DEFAULT 0 COMMENT '是否推荐：0-否 1-是',
    `is_urgent` TINYINT(1) DEFAULT 0 COMMENT '是否急需：0-否 1-是',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `share_count` INT DEFAULT 0 COMMENT '分享次数',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='众筹项目表';

-- 捐款记录表
CREATE TABLE `crowd_donation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '捐款ID',
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID（匿名时为空）',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `amount` DECIMAL(12, 2) NOT NULL COMMENT '捐款金额',
    `message` VARCHAR(500) DEFAULT NULL COMMENT '留言',
    `is_anonymous` TINYINT(1) DEFAULT 0 COMMENT '是否匿名：0-否 1-是',
    `donor_name` VARCHAR(50) DEFAULT NULL COMMENT '捐赠人姓名',
    `pay_type` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：wechat-微信 alipay-支付宝',
    `pay_status` VARCHAR(20) DEFAULT 'unpaid' COMMENT '支付状态：unpaid-未支付 paid-已支付 refund-已退款',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `transaction_id` VARCHAR(100) DEFAULT NULL COMMENT '第三方交易号',
    `certificate_no` VARCHAR(50) DEFAULT NULL COMMENT '证书编号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='捐款记录表';

-- 筹款提现申请表
CREATE TABLE `crowd_withdraw` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提现ID',
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `user_id` BIGINT NOT NULL COMMENT '申请人ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '提现单号',
    `amount` DECIMAL(12, 2) NOT NULL COMMENT '提现金额',
    `fee` DECIMAL(12, 2) DEFAULT 0.00 COMMENT '手续费',
    `actual_amount` DECIMAL(12, 2) NOT NULL COMMENT '实际到账金额',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '银行名称',
    `bank_account` VARCHAR(100) DEFAULT NULL COMMENT '银行账号',
    `account_name` VARCHAR(50) DEFAULT NULL COMMENT '账户姓名',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '提现说明',
    `usage_images` TEXT DEFAULT NULL COMMENT '资金使用图片，JSON数组',
    `usage_description` TEXT DEFAULT NULL COMMENT '资金使用说明',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核 approved-已通过 rejected-已驳回 paid-已打款',
    `audit_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `pay_time` DATETIME DEFAULT NULL COMMENT '打款时间',
    `pay_voucher` VARCHAR(500) DEFAULT NULL COMMENT '打款凭证',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='筹款提现申请表';

-- 项目进度更新表
CREATE TABLE `crowd_progress` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '进度ID',
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `user_id` BIGINT NOT NULL COMMENT '发布人ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT DEFAULT NULL COMMENT '内容',
    `images` TEXT DEFAULT NULL COMMENT '图片列表，JSON数组',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目进度更新表';

-- =====================================================
-- 4. 社会救助相关表
-- =====================================================

-- 救助申请表
CREATE TABLE `help_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `user_id` BIGINT NOT NULL COMMENT '申请人ID',
    `type` VARCHAR(50) NOT NULL COMMENT '救助类型：poor-贫困家庭 child-留守儿童 elderly-孤寡老人 disabled-残疾人 other-其他',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `name` VARCHAR(50) NOT NULL COMMENT '受助人姓名',
    `gender` VARCHAR(10) DEFAULT NULL COMMENT '性别',
    `age` INT DEFAULT NULL COMMENT '年龄',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    `family_situation` TEXT DEFAULT NULL COMMENT '家庭情况',
    `help_reason` TEXT DEFAULT NULL COMMENT '救助原因',
    `help_content` TEXT DEFAULT NULL COMMENT '救助需求',
    `images` TEXT DEFAULT NULL COMMENT '图片列表，JSON数组',
    `materials` TEXT DEFAULT NULL COMMENT '证明材料，JSON数组',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核 verifying-核实中 approved-已通过 rejected-已驳回 helping-帮扶中 completed-已完成',
    `audit_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `volunteer_id` BIGINT DEFAULT NULL COMMENT '志愿者ID',
    `help_amount` DECIMAL(12, 2) DEFAULT NULL COMMENT '救助金额',
    `help_materials` TEXT DEFAULT NULL COMMENT '救助物资，JSON数组',
    `help_time` DATETIME DEFAULT NULL COMMENT '救助时间',
    `help_description` TEXT DEFAULT NULL COMMENT '救助说明',
    `feedback_images` TEXT DEFAULT NULL COMMENT '反馈图片，JSON数组',
    `feedback_content` TEXT DEFAULT NULL COMMENT '反馈内容',
    `is_public` TINYINT(1) DEFAULT 0 COMMENT '是否公示：0-否 1-是',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='救助申请表';

-- =====================================================
-- 5. 旧物捐赠相关表
-- =====================================================

-- 旧物捐赠表
CREATE TABLE `donate_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '捐赠ID',
    `user_id` BIGINT NOT NULL COMMENT '捐赠人ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类：clothes-衣物 books-书籍 stationery-文具 daily-生活用品 toys-玩具 other-其他',
    `images` TEXT DEFAULT NULL COMMENT '图片列表，JSON数组',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `quantity` INT DEFAULT 1 COMMENT '数量',
    `condition` VARCHAR(50) DEFAULT NULL COMMENT '成色：new-全新 good-良好 normal-一般',
    `donate_type` VARCHAR(20) DEFAULT 'express' COMMENT '捐赠方式：express-快递上门 pickup-上门网点 self-自行邮寄',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收件人',
    `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `express_company` VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
    `express_no` VARCHAR(100) DEFAULT NULL COMMENT '快递单号',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核 approved-已通过 collecting-收集中 sorting-分拣中 delivering-运送中 received-已 received-已 received-已 completed-已完成',
    `audit_opinion` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `need_id` BIGINT DEFAULT NULL COMMENT '匹配的需求ID',
    `sorting_time` DATETIME DEFAULT NULL COMMENT '分拣时间',
    `sorting_user_id` BIGINT DEFAULT NULL COMMENT '分拣人ID',
    `deliver_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收货时间',
    `receive_images` TEXT DEFAULT NULL COMMENT '收货图片，JSON数组',
    `certificate_no` VARCHAR(50) DEFAULT NULL COMMENT '证书编号',
    `is_public` TINYINT(1) DEFAULT 0 COMMENT '是否公示：0-否 1-是',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旧物捐赠表';

-- 旧物需求表
CREATE TABLE `donate_need` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '需求ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类：clothes-衣物 books-书籍 stationery-文具 daily-生活用品 toys-玩具 other-其他',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `items` TEXT DEFAULT NULL COMMENT '需求物品列表，JSON数组',
    `total_quantity` INT DEFAULT 0 COMMENT '总需求量',
    `received_quantity` INT DEFAULT 0 COMMENT '已收到数量',
    `season` VARCHAR(20) DEFAULT NULL COMMENT '季节：spring-春 summer-夏 autumn-秋 winter-冬',
    `target_people` VARCHAR(50) DEFAULT NULL COMMENT '目标人群：child-儿童 student-学生 elderly-老人 disabled-残疾人 other-其他',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
    `address` VARCHAR(500) DEFAULT NULL COMMENT '详细地址',
    `school_name` VARCHAR(100) DEFAULT NULL COMMENT '学校/机构名称',
    `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态：active-进行中 completed-已完成 closed-已关闭',
    `is_recommend` TINYINT(1) DEFAULT 0 COMMENT '是否推荐：0-否 1-是',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旧物需求表';

-- =====================================================
-- 6. 互动功能相关表
-- =====================================================

-- 评论表
CREATE TABLE `sys_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：crowd-众筹 donate-捐赠 help-救助',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID',
    `reply_user_id` BIGINT DEFAULT NULL COMMENT '回复用户ID',
    `content` TEXT NOT NULL COMMENT '内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核 approved-已通过 rejected-已驳回',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_type_target` (`type`, `target_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 收藏表
CREATE TABLE `sys_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：crowd-众筹 donate-捐赠 need-需求 help-救助 notice-资讯',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_type_target` (`user_id`, `type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 点赞表
CREATE TABLE `sys_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：crowd-众筹 comment-评论',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_type_target` (`user_id`, `type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

-- =====================================================
-- 7. AI客服相关表
-- =====================================================

-- AI客服会话表
CREATE TABLE `ai_session` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `session_id` VARCHAR(100) NOT NULL COMMENT '会话标识',
    `platform` VARCHAR(20) DEFAULT 'pc' COMMENT '平台：pc-PC端 mini-小程序',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '会话标题',
    `last_message` TEXT DEFAULT NULL COMMENT '最后一条消息',
    `message_count` INT DEFAULT 0 COMMENT '消息数量',
    `is_manual` TINYINT(1) DEFAULT 0 COMMENT '是否人工客服：0-AI 1-人工',
    `manual_user_id` BIGINT DEFAULT NULL COMMENT '人工客服ID',
    `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态：active-进行中 closed-已结束',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服会话表';

-- AI客服消息表
CREATE TABLE `ai_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色：user-用户 assistant-助手',
    `type` VARCHAR(20) DEFAULT 'text' COMMENT '类型：text-文本 image-图片 voice-语音',
    `content` TEXT NOT NULL COMMENT '内容',
    `media_url` VARCHAR(500) DEFAULT NULL COMMENT '媒体地址',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读：0-否 1-是',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服消息表';

-- AI客服知识库表
CREATE TABLE `ai_knowledge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '知识库ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `question` VARCHAR(500) NOT NULL COMMENT '问题',
    `similar_questions` TEXT DEFAULT NULL COMMENT '相似问题，JSON数组',
    `answer` TEXT NOT NULL COMMENT '答案',
    `keywords` VARCHAR(500) DEFAULT NULL COMMENT '关键词，逗号分隔',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `view_count` INT DEFAULT 0 COMMENT '使用次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服知识库表';

-- AI客服知识库分类表
CREATE TABLE `ai_knowledge_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服知识库分类表';

-- AI客服评价表
CREATE TABLE `ai_feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `message_id` BIGINT DEFAULT NULL COMMENT '消息ID',
    `rating` TINYINT NOT NULL COMMENT '评分：1-不满意 2-一般 3-满意 4-非常满意',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI客服评价表';

-- =====================================================
-- 8. 初始化数据
-- =====================================================

-- 插入管理员账号（用户名：admin，密码：admin123）
INSERT INTO `sys_admin` (`id`, `username`, `password`, `nickname`, `phone`, `role_id`, `is_super`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6z6i', '超级管理员', '13800138000', NULL, 1, 1);

-- 插入角色数据
INSERT INTO `sys_role` (`id`, `name`, `code`, `description`, `status`) VALUES
(1, '超级管理员', 'super_admin', '拥有所有权限', 1),
(2, '运营管理员', 'operation_admin', '负责平台运营管理', 1),
(3, '审核员', 'auditor', '负责项目审核', 1),
(4, '人工客服', 'customer_service', '负责处理用户咨询', 1);

-- 插入系统配置数据
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `name`, `description`, `group_name`, `sort`) VALUES
('platform_name', '公益众筹与社会救助平台', 'text', '平台名称', '平台显示的名称', 'basic', 1),
('platform_logo', '', 'image', '平台LOGO', '平台LOGO图片', 'basic', 2),
('platform_icp', '', 'text', '备案号', '网站备案号', 'basic', 3),
('customer_service_phone', '400-123-4567', 'text', '客服电话', '平台客服电话', 'basic', 4),
('withdraw_fee_rate', '0.01', 'number', '提现手续费率', '提现手续费比例，如0.01表示1%', 'finance', 1),
('min_withdraw_amount', '100', 'number', '最低提现金额', '最低提现金额（元）', 'finance', 2),
('max_withdraw_amount', '100000', 'number', '最高提现金额', '最高提现金额（元）', 'finance', 3),
('ai_welcome_message', '您好！欢迎使用公益平台AI客服，请问有什么可以帮助您的？', 'text', 'AI欢迎语', 'AI客服的欢迎语', 'ai', 1),
('ai_avatar', '', 'image', 'AI客服头像', 'AI客服的头像', 'ai', 2);

-- 插入AI客服知识库分类
INSERT INTO `ai_knowledge_category` (`id`, `parent_id`, `name`, `sort`, `status`) VALUES
(1, 0, '众筹相关', 1, 1),
(2, 0, '捐赠相关', 2, 1),
(3, 0, '救助相关', 3, 1),
(4, 0, '账号相关', 4, 1),
(5, 0, '其他问题', 5, 1);

-- 插入AI客服知识库示例数据
INSERT INTO `ai_knowledge` (`category_id`, `question`, `similar_questions`, `answer`, `keywords`, `sort`, `status`) VALUES
(1, '如何发起众筹？', '["怎么发起筹款", "如何发起求助"]', '发起众筹的步骤如下：1. 注册并登录平台账号；2. 完成实名认证；3. 点击"发起众筹"按钮；4. 填写项目信息并上传相关证明材料；5. 提交审核。', '发起众筹,发起筹款,发起求助', 1, 1),
(1, '众筹审核需要多久？', '["审核时间多长", "什么时候通过"]', '一般情况下，我们会在1-3个工作日内完成审核，特殊情况可能需要更长时间。审核结果会通过短信和站内信通知您。', '审核,审核时间,审核多久', 2, 1),
(2, '如何捐赠旧物？', '["怎么捐旧物", "旧物捐赠流程"]', '捐赠旧物的步骤如下：1. 注册并登录平台账号；2. 完成实名认证；3. 点击"我要捐赠"；4. 填写旧物信息并上传照片；5. 选择捐赠方式并提交。', '旧物捐赠,捐赠旧物,捐旧物', 1, 1),
(2, '捐赠的旧物会送到哪里？', '["旧物去向", "捐的东西给谁"]', '您捐赠的旧物会根据需求匹配到贫困山区的学校、福利院或需要帮助的家庭。我们会在平台上公示捐赠去向，您也可以通过捐赠记录查看物流信息。', '旧物去向,捐赠去向,送到哪里', 2, 1),
(4, '如何修改密码？', '["忘记密码怎么办", "修改登录密码"]', '修改密码的方法：1. 在登录页面点击"忘记密码"；2. 输入绑定的手机号获取验证码；3. 输入新密码并确认；4. 完成密码重置。', '修改密码,忘记密码,重置密码', 1, 1);

-- =====================================================
-- 数据库初始化完成
-- =====================================================
