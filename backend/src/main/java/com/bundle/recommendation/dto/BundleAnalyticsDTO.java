package com.bundle.recommendation.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BundleAnalyticsDTO {
    private Long bundleId;
    private String bundleName;
    private Long viewCount;
    private Long cartCount;
    private Long purchaseCount;
    private BigDecimal totalRevenue;
    private Double viewToCartRate;
    private Double cartToPurchaseRate;
    private Double conversionRate;
}
