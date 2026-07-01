package com.campus2hand.order.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus2hand.auth.entity.User;
import com.campus2hand.auth.mapper.UserMapper;
import com.campus2hand.auth.security.CurrentUserHolder;
import com.campus2hand.common.constant.ErrorCode;
import com.campus2hand.common.dto.PageResponse;
import com.campus2hand.common.exception.BusinessException;
import com.campus2hand.order.dto.CreateOrderRequest;
import com.campus2hand.order.dto.OrderResponse;
import com.campus2hand.order.entity.Order;
import com.campus2hand.order.mapper.OrderMapper;
import com.campus2hand.product.entity.Product;
import com.campus2hand.product.entity.ProductImage;
import com.campus2hand.product.mapper.ProductImageMapper;
import com.campus2hand.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final UserMapper userMapper;

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        Long buyerId = CurrentUserHolder.getUserId();
        Product product = productMapper.selectById(request.getProductId());
        if (product == null || product.getDeleted()) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "商品不存在");
        }
        if (!"on_sale".equals(product.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE, "商品已下架或已售出");
        }
        if (product.getUserId().equals(buyerId)) {
            throw new BusinessException(ErrorCode.CANNOT_BUY_OWN, "不能购买自己的商品");
        }

        Long bidAmount = request.getBidAmount() != null ? request.getBidAmount() : product.getPrice();

        // Validate bid amount
        if (request.getBidAmount() != null) {
            if (bidAmount <= 0) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "出价金额必须大于0");
            }
            if (product.getCurrentBid() != null && bidAmount <= product.getCurrentBid()) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "出价金额必须高于当前最高出价");
            }
        }

        product.setBidCount(product.getBidCount() != null ? product.getBidCount() + 1 : 1);
        if (product.getCurrentBid() == null || bidAmount > product.getCurrentBid()) {
            product.setCurrentBid(bidAmount);
        }
        productMapper.updateById(product);

        Order order = new Order();
        order.setOrderNo(IdUtil.fastSimpleUUID().toUpperCase());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setProductId(product.getId());
        order.setAmount(product.getPrice());
        order.setBidAmount(bidAmount);
        order.setBidMessage(request.getBidMessage());
        order.setStatus("pending");
        order.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        orderMapper.insert(order);

        log.info("Bid order created: orderNo={}, buyerId={}, bidAmount={}", order.getOrderNo(), buyerId, bidAmount);
        return buildResponse(order);
    }

    public OrderResponse getDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        Long userId = CurrentUserHolder.getUserId();
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "无权查看该订单");
        }
        return buildResponse(order);
    }

    public PageResponse<OrderResponse> getMyOrders(int page, int size, String role, String status) {
        Long userId = CurrentUserHolder.getUserId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if ("buyer".equals(role)) {
            wrapper.eq(Order::getBuyerId, userId);
        } else if ("seller".equals(role)) {
            wrapper.eq(Order::getSellerId, userId);
        } else {
            wrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId));
        }
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreatedAt);

        Page<Order> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        List<OrderResponse> records = result.getRecords().stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
        return PageResponse.of(records, result.getTotal(), page, size);
    }

    @Transactional
    public void confirm(Long orderId) {
        Long sellerId = CurrentUserHolder.getUserId();
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        if (!order.getSellerId().equals(sellerId)) throw new BusinessException(ErrorCode.NO_PERMISSION, "无权操作");
        if (!"pending".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "只能确认待处理订单");
        }
        order.setStatus("confirmed");
        orderMapper.updateById(order);
        log.info("Order confirmed: orderNo={}", order.getOrderNo());
    }

    @Transactional
    public void complete(Long orderId) {
        Long userId = CurrentUserHolder.getUserId();
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "无权操作");
        }
        if (!"confirmed".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "只能完成已确认订单");
        }
        order.setStatus("completed");
        order.setCompletedAt(LocalDateTime.now());

        Product product = productMapper.selectById(order.getProductId());
        if (product != null && "on_sale".equals(product.getStatus())) {
            product.setStatus("sold");
            productMapper.updateById(product);
        }

        orderMapper.updateById(order);
        log.info("Order completed: orderNo={}", order.getOrderNo());
    }

    @Transactional
    public void cancel(Long orderId) {
        Long userId = CurrentUserHolder.getUserId();
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        boolean isBuyer = order.getBuyerId().equals(userId);
        boolean isSeller = order.getSellerId().equals(userId);
        if (!isBuyer && !isSeller) throw new BusinessException(ErrorCode.NO_PERMISSION, "无权操作");
        if (!"pending".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL, "只能取消待确认订单");
        }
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

        log.info("Order cancelled: orderNo={}, by={}", order.getOrderNo(), isBuyer ? "buyer" : "seller");
    }

    public List<OrderResponse> getProductBids(Long productId) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getProductId, productId)
                        .orderByDesc(Order::getBidAmount)
        );
        return orders.stream().map(this::buildResponse).collect(Collectors.toList());
    }

    private OrderResponse buildResponse(Order order) {
        Product product = productMapper.selectById(order.getProductId());
        User buyer = userMapper.selectById(order.getBuyerId());
        User seller = userMapper.selectById(order.getSellerId());
        String coverImage = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, order.getProductId())
                        .orderByAsc(ProductImage::getSortOrder)
                        .last("LIMIT 1")
        ).stream().findFirst().map(ProductImage::getUrl).orElse(null);

        return OrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .buyerId(order.getBuyerId())
                .sellerId(order.getSellerId())
                .buyerNickname(buyer != null ? buyer.getNickname() : null)
                .sellerNickname(seller != null ? seller.getNickname() : null)
                .productId(order.getProductId())
                .productTitle(product != null ? product.getTitle() : "已删除")
                .productCoverImage(coverImage)
                .amount(order.getAmount())
                .bidAmount(order.getBidAmount())
                .bidMessage(order.getBidMessage())
                .status(order.getStatus())
                .completedAt(order.getCompletedAt())
                .cancelledAt(order.getCancelledAt())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}