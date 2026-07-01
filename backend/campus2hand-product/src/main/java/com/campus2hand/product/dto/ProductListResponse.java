package com.campus2hand.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductListResponse {
    private Long id;
    private String title;
    private Long price;
    private Long originalPrice;
    private String category;
    private String condition;
    private String campus;
    private String status;
    private Integer bidCount;
    private Long currentBid;
    private Integer viewCount;
    private Integer favoriteCount;
    private String coverImage;
    private String sellerNickname;
    private Double sellerReputationScore;
    private LocalDateTime createdAt;
}