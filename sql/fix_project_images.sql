
USE charity_db;

ALTER TABLE `crowd_project` MODIFY COLUMN `cover_image` LONGTEXT;
ALTER TABLE `crowd_project` MODIFY COLUMN `medical_certificate` LONGTEXT;
ALTER TABLE `crowd_project` MODIFY COLUMN `poverty_certificate` LONGTEXT;
ALTER TABLE `crowd_project` MODIFY COLUMN `id_card_front` LONGTEXT;
ALTER TABLE `crowd_project` MODIFY COLUMN `id_card_back` LONGTEXT;

SELECT 'OK' AS status;
