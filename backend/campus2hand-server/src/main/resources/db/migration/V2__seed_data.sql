-- ============================================================
-- Campus2Hand 种子数据 V2
-- 说明: 敏感词库 + 演示账号 + 测试商品
-- 所有密码 BCrypt: Pass1234 (hash: $2a$10$4jcIzE6...)
-- ============================================================

INSERT INTO `sensitive_words` (`word`) VALUES
('枪支'), ('弹药'), ('毒品'), ('色情'), ('赌博'),
('假币'), ('发票'), ('代办'), ('代考'), ('替考'),
('作弊'), ('窃听'), ('偷拍'), ('迷药'), ('管制刀具');

-- 演示账号 (密码 Pass1234, BCrypt: $2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC)
INSERT INTO `users` (`id`, `student_id`, `nickname`, `password_hash`, `email`, `email_verified`, `campus`, `role`, `status`, `reputation_score`)
VALUES
(1, 'admin001',  '系统管理员', '$2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC', 'admin@campus2hand.com',      1, '主校区',   'admin', 'active', 5.0),
(2, '2024010101', '张三同学',   '$2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC', 'zhangsan@campus.edu', 1, '本部校区', 'user',  'active', 4.8),
(3, '2024010102', '李四同学',   '$2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC', 'lisi@campus.edu',      1, '东校区',   'user',  'active', 4.5),
(4, '2024010103', '王五同学',   '$2a$10$4jcIzE6gWpGZiC7mRgEDX.l2Qvmn18iPmqxkyAVgr8fMmkmwhtNAC', 'wangwu@campus.edu',    1, '东校区',   'user',  'active', 4.2);

-- 测试商品
INSERT INTO `products` (`id`, `user_id`, `title`, `description`, `price`, `category`, `item_condition`, `campus`, `status`, `created_at`, `updated_at`)
VALUES
(1, 2, '微积分（上册）',         '九成新，只有前两章有少量笔记，其余全新。高等教育出版社。',    2500,  'textbook',  'like_new',      '主校区', 'on_sale', NOW(), NOW()),
(2, 2, '大学英语四级词汇书',     '全新未使用，买多了出一本。',                                  1500,  'textbook',  'brand_new',     '主校区', 'on_sale', NOW(), NOW()),
(3, 3, 'iPad Air 5 64G',        '去年买的，一直带壳贴膜使用，无划痕无维修。配件齐全。',          320000, 'digital',   'like_new',      '东校区', 'on_sale', NOW(), NOW()),
(4, 3, '台灯 LED 护眼',         '宿舍用不到了，可调节亮度和色温，非常适合在宿舍使用。',          3500,  'lifestyle', 'slightly_used', '东校区', 'on_sale', NOW(), NOW()),
(5, 2, '篮球 Spalding',         '只用了一个学期，手感很好，表面几乎没有磨损，非常适合训练使用。', 6000,  'sports',    'slightly_used', '主校区', 'on_sale', NOW(), NOW());

-- 测试商品图片
INSERT INTO `product_images` (`id`, `product_id`, `url`, `sort_order`)
VALUES
(1, 1, 'https://picsum.photos/seed/p1/400/400', 0),
(2, 2, 'https://picsum.photos/seed/p2/400/400', 0),
(3, 3, 'https://picsum.photos/seed/p3/400/400', 0),
(4, 4, 'https://picsum.photos/seed/p4/400/400', 0),
(5, 5, 'https://picsum.photos/seed/p5/400/400', 0);