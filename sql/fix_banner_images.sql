-- 修复轮播图图片URL问题
-- 将unsplash的图片替换为其他可靠的图片源

UPDATE banner 
SET image_url = 'https://picsum.photos/seed/123/1200/600' 
WHERE image_url LIKE '%images.unsplash.com%';

-- 或者使用一些特定的公益相关图片
UPDATE banner 
SET image_url = CASE 
  WHEN id = 1 THEN 'https://picsum.photos/seed/charity1/1200/600'
  WHEN id = 2 THEN 'https://picsum.photos/seed/charity2/1200/600'
  WHEN id = 3 THEN 'https://picsum.photos/seed/charity3/1200/600'
  WHEN id = 4 THEN 'https://picsum.photos/seed/charity4/1200/600'
  ELSE CONCAT('https://picsum.photos/seed/', id, '/1200/600')
END
WHERE image_url IS NOT NULL;

-- 查看更新结果
SELECT id, title, image_url, platform, status FROM banner;
