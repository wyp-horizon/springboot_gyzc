-- 修改众筹项目表中存储图片和材料的字段为 LONGTEXT 类型以支持存储 base64 图片
USE charity_db;

-- 修改众筹项目表中的相关字段
ALTER TABLE crowd_project 
MODIFY COLUMN cover_image LONGTEXT COMMENT '封面图',
MODIFY COLUMN images LONGTEXT COMMENT '图片列表，JSON数组',
MODIFY COLUMN medical_certificate LONGTEXT COMMENT '医疗证明',
MODIFY COLUMN poverty_certificate LONGTEXT COMMENT '贫困证明',
MODIFY COLUMN id_card_front LONGTEXT COMMENT '身份证正面',
MODIFY COLUMN id_card_back LONGTEXT COMMENT '身份证反面',
MODIFY COLUMN other_materials LONGTEXT COMMENT '其他材料，JSON数组';

-- 同时也修改其他可能存储图片的表字段，以防万一
ALTER TABLE help_apply 
MODIFY COLUMN images LONGTEXT COMMENT '图片列表，JSON数组',
MODIFY COLUMN materials LONGTEXT COMMENT '证明材料，JSON数组',
MODIFY COLUMN help_materials LONGTEXT COMMENT '救助物资，JSON数组',
MODIFY COLUMN feedback_images LONGTEXT COMMENT '反馈图片，JSON数组';

ALTER TABLE donate_item 
MODIFY COLUMN images LONGTEXT COMMENT '图片列表，JSON数组',
MODIFY COLUMN receive_images LONGTEXT COMMENT '收货图片，JSON数组';

ALTER TABLE crowd_withdraw 
MODIFY COLUMN pay_voucher LONGTEXT COMMENT '打款凭证',
MODIFY COLUMN usage_images LONGTEXT COMMENT '资金使用图片，JSON数组';

ALTER TABLE crowd_progress 
MODIFY COLUMN images LONGTEXT COMMENT '图片列表，JSON数组';

ALTER TABLE donate_need 
MODIFY COLUMN cover_image LONGTEXT COMMENT '封面图',
MODIFY COLUMN items LONGTEXT COMMENT '需求物品列表，JSON数组';

ALTER TABLE sys_banner 
MODIFY COLUMN image_url LONGTEXT COMMENT '图片地址',
MODIFY COLUMN link_url LONGTEXT COMMENT '跳转链接';

ALTER TABLE sys_ad 
MODIFY COLUMN image_url LONGTEXT COMMENT '图片地址',
MODIFY COLUMN link_url LONGTEXT COMMENT '跳转链接';

ALTER TABLE sys_notice 
MODIFY COLUMN cover_image LONGTEXT COMMENT '封面图';

SELECT '数据库字段更新完成！所有图片相关字段已修改为 LONGTEXT 类型。' AS message;
