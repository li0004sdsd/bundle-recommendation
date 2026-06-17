package com.bundle.recommendation.service;

import com.bundle.recommendation.dto.BundleAnalyticsDTO;
import com.bundle.recommendation.entity.Bundle;
import com.bundle.recommendation.repository.BundleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final BundleRepository bundleRepository;

    public List<BundleAnalyticsDTO> getBundleAnalytics() {
        return bundleRepository.findAll().stream().map(this::toAnalyticsDTO).collect(Collectors.toList());
    }

    public List<BundleAnalyticsDTO> getTopPerforming(int topN) {
        return bundleRepository.findAll().stream()
                .map(this::toAnalyticsDTO)
                .sorted((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()))
                .limit(topN)
                .collect(Collectors.toList());
    }

    public BundleAnalyticsDTO getBundleAnalyticsById(Long id) {
        Bundle bundle = bundleRepository.findById(id).orElseThrow();
        return toAnalyticsDTO(bundle);
    }

    private BundleAnalyticsDTO toAnalyticsDTO(Bundle bundle) {
        BundleAnalyticsDTO dto = new BundleAnalyticsDTO();
        dto.setBundleId(bundle.getId());
        dto.setBundleName(bundle.getName());
        dto.setViewCount(bundle.getViewCount());
        dto.setCartCount(bundle.getCartCount());
        dto.setPurchaseCount(bundle.getPurchaseCount());
        dto.setTotalRevenue(bundle.getTotalRevenue() != null ? bundle.getTotalRevenue() : BigDecimal.ZERO);
        double viewToCart = bundle.getViewCount() > 0 ? (double) bundle.getCartCount() / bundle.getViewCount() : 0;
        double cartToPurchase = bundle.getCartCount() > 0 ? (double) bundle.getPurchaseCount() / bundle.getCartCount() : 0;
        double conversion = bundle.getViewCount() > 0 ? (double) bundle.getPurchaseCount() / bundle.getViewCount() : 0;
        dto.setViewToCartRate(Math.round(viewToCart * 10000.0) / 10000.0);
        dto.setCartToPurchaseRate(Math.round(cartToPurchase * 10000.0) / 10000.0);
        dto.setConversionRate(Math.round(conversion * 10000.0) / 10000.0);
        return dto;
    }
}
