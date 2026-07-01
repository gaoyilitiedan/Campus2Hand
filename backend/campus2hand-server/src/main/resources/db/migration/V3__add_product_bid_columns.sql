-- ============================================================
-- Campus2Hand 数据库迁移 V3
-- 说明: 商品表新增 bid_count 和 current_bid 列
-- ============================================================

ALTER TABLE `products`
    ADD COLUMN `bid_count`  INT    DEFAULT 0    COMMENT '出价次数',
    ADD COLUMN `current_bid` BIGINT DEFAULT NULL COMMENT '当前最高出价（分）';