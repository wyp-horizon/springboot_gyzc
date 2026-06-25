-- 更新历史旧物捐赠数据的分类和成色
-- 给没有分类的设置默认分类
UPDATE donate_item SET category = 'clothes' WHERE category IS NULL;

-- 给没有成色的设置默认成色
UPDATE donate_item SET `condition` = 'good' WHERE `condition` IS NULL;

-- 查看更新后的数据
SELECT id, title, category, `condition`, quantity, status FROM donate_item;
