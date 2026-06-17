package com.bundle.recommendation.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Entity
@Table(name = "bundles")
public class Bundle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    private Double discountRate = 0.0;

    private String bundleType = "MANUAL";

    private Boolean active = true;

    private Long viewCount = 0L;
    private Long cartCount = 0L;
    private Long purchaseCount = 0L;
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @OneToMany(mappedBy = "bundle", cascade = CascadeType.ALL)
    private List<BundleProduct> bundleProducts;
}
