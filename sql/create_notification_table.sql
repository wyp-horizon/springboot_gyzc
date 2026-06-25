-- 创建消息通知表
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    type VARCHAR(50) NOT NULL COMMENT '通知类型: project_audit, project_update, system, donation_complete',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    related_id BIGINT COMMENT '关联业务ID(项目ID等)',
    related_type VARCHAR(50) COMMENT '关联业务类型',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- 插入一些测试数据
INSERT INTO notification (user_id, type, title, content, related_id, is_read) VALUES
(1, 'system', '欢迎加入公益平台', '感谢您注册公益平台，祝您在这里帮助更多需要帮助的人！', NULL, 0),
(1, 'project_audit', '项目审核通知', '您发起的项目【白血病儿童救助】已通过审核，正式上线！', 1, 0),
(1, 'donation_complete', '捐款感谢', '感谢您为【贫困山区助学】项目捐款100元，您的爱心将帮助更多孩子！', 2, 1);
