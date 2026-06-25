-- 检查旧物捐赠表数据
SELECT 
    id,
    title,
    category,
    `condition`,
    quantity,
    status,
    create_time
FROM donate_item;

-- 如果有历史数据，可以更新一下（可选）
UPDATE donate_item SET category = 'clothes', `condition` = '九成新' WHERE category IS NULL LIMIT 5;
