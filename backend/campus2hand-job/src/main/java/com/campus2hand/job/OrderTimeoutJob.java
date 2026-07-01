package com.campus2hand.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus2hand.order.entity.Order;
import com.campus2hand.order.mapper.OrderMapper;
import com.campus2hand.product.entity.Product;
import com.campus2hand.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class OrderTimeoutJob {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void cancelStaleOrders() {
        LocalDateTime staleThreshold = LocalDateTime.now().minusDays(7);
        List<Order> staleOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, "pending")
                        .lt(Order::getCreatedAt, staleThreshold)
        );
        for (Order order : staleOrders) {
            order.setStatus("cancelled");
            order.setCancelledAt(LocalDateTime.now());
            orderMapper.updateById(order);

            Product product = productMapper.selectById(order.getProductId());
            if (product != null) {
                int bc = product.getBidCount() != null ? Math.max(0, product.getBidCount() - 1) : 0;
                product.setBidCount(bc);
                if (bc == 0) {
                    product.setCurrentBid(null);
                }
                productMapper.updateById(product);
            }

            log.info("Stale order auto-cancelled: orderNo={}", order.getOrderNo());
        }
    }
}