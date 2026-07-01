package com.campus2hand.notification.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationEventListener {

    @EventListener
    public void handleOrderStatusChange(OrderStatusEvent event) {
        String title = buildNotificationTitle(event);
        String content = buildNotificationContent(event);
        log.info("Notification: userId={}, title={}, content={}", event.getUserId(), title, content);
    }

    private String buildNotificationTitle(OrderStatusEvent event) {
        return switch (event.getNewStatus()) {
            case "confirmed" -> "卖家已确认出价";
            case "completed" -> "订单已完成";
            case "cancelled" -> "订单已取消";
            default -> "订单状态变更";
        };
    }

    private String buildNotificationContent(OrderStatusEvent event) {
        String productInfo = event.getProductName() != null ? event.getProductName() : "商品";
        return switch (event.getNewStatus()) {
            case "confirmed" -> String.format("卖家已确认您的出价，订单 %s 已确认", event.getOrderNo());
            case "completed" -> String.format("订单 %s 已完成，交易成功", event.getOrderNo());
            case "cancelled" -> String.format("订单 %s 已取消", event.getOrderNo());
            default -> String.format("订单 %s 状态变更为：%s", event.getOrderNo(), event.getNewStatus());
        };
    }
}