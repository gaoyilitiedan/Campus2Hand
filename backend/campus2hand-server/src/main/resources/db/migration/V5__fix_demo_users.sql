-- ============================================================
-- Campus2Hand 数据库迁移 V5
-- 说明: 修复演示账号 BCrypt 密码哈希 + 补全缺失的用户
-- 所有密码均为 Pass1234
-- ============================================================

-- 修复已有用户的密码哈希（BCrypt: Pass1234）
UPDATE `users` SET `password_hash` = '$2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC'
WHERE `student_id` IN ('admin001', '2024010101', '2024010102');

-- 补全缺失的演示用户 2024010103
INSERT IGNORE INTO `users` (`id`, `student_id`, `nickname`, `password_hash`, `email`, `email_verified`, `campus`, `role`, `status`, `reputation_score`)
VALUES (4, '2024010103', '王五同学', '$2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC', 'wangwu@campus.edu', 1, '东校区', 'user', 'active', 4.2);
