package com.bundle.recommendation.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BundleDTO {
    private Long id;
    private String name;
    private String description;
    private Double discountRate;
    private String bundleType;
    private Boolean active;
    private Long viewCount;
    private Long cartCount;
    private Long purchaseCount;
    private BigDecimal totalRevenue;
    private BigDecimal originalPrice;
    private BigDecimal bundlePrice;
    private List<BundleProductDTO> products;
}
