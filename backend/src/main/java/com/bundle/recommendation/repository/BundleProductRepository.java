package com.bundle.recommendation.repository;

import com.bundle.recommendation.entity.BundleProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BundleProductRepository extends JpaRepository<BundleProduct, Long> {
    List<BundleProduct> findByBundleId(Long bundleId);
    void deleteByBundleId(Long bundleId);
}
