package com.campus2hand.order.controller;

import com.campus2hand.common.dto.ApiResponse;
import com.campus2hand.common.dto.PageResponse;
import com.campus2hand.order.dto.CreateOrderRequest;
import com.campus2hand.order.dto.OrderResponse;
import com.campus2hand.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ApiResponse<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.success(orderService.create(request));
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<OrderResponse> getDetail(@PathVariable Long id) {
        return ApiResponse.success(orderService.getDetail(id));
    }

    @GetMapping("/orders/my")
    public ApiResponse<PageResponse<OrderResponse>> getMyOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        return ApiResponse.success(orderService.getMyOrders(page, size, role, status));
    }

    @PostMapping("/orders/{id}/confirm")
    public ApiResponse<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return ApiResponse.success();
    }

    @PostMapping("/orders/{id}/complete")
    public ApiResponse<Void> complete(@PathVariable Long id) {
        orderService.complete(id);
        return ApiResponse.success();
    }

    @PostMapping("/orders/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return ApiResponse.success();
    }

    @GetMapping("/products/{productId}/bids")
    public ApiResponse<List<OrderResponse>> getProductBids(@PathVariable Long productId) {
        return ApiResponse.success(orderService.getProductBids(productId));
    }
}