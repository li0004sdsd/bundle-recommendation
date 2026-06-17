package com.bundle.recommendation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "bundle_products")
public class BundleProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bundle_id")
    private Bundle bundle;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity = 1;
}
