-- ============================================================
-- Campus2Hand 数据库迁移 V4
-- 说明: 订单表新增 bid_amount 和 bid_message 列
-- ============================================================

ALTER TABLE `orders`
    ADD COLUMN `bid_amount`  BIGINT       DEFAULT NULL COMMENT '出价金额（分）',
    ADD COLUMN `bid_message` VARCHAR(200) DEFAULT NULL COMMENT '出价留言';