package com.bundle.recommendation.repository;

import com.bundle.recommendation.entity.Bundle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BundleRepository extends JpaRepository<Bundle, Long> {
    List<Bundle> findByActiveTrue();
    List<Bundle> findByBundleType(String bundleType);
}
