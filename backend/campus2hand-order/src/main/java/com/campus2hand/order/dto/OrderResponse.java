package com.campus2hand.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String orderNo;
    private Long buyerId;
    private Long sellerId;
    private String buyerNickname;
    private String sellerNickname;
    private Long productId;
    private String productTitle;
    private String productCoverImage;
    private Long amount;
    private Long bidAmount;
    private String bidMessage;
    private String status;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}