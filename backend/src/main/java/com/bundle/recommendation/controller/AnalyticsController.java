package com.bundle.recommendation.controller;

import com.bundle.recommendation.dto.BundleAnalyticsDTO;
import com.bundle.recommendation.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/bundles")
    public ResponseEntity<List<BundleAnalyticsDTO>> getBundleAnalytics() {
        return ResponseEntity.ok(analyticsService.getBundleAnalytics());
    }

    @GetMapping("/bundles/top")
    public ResponseEntity<List<BundleAnalyticsDTO>> getTopPerforming(
            @RequestParam(defaultValue = "5") int topN) {
        return ResponseEntity.ok(analyticsService.getTopPerforming(topN));
    }

    @GetMapping("/bundles/{id}")
    public ResponseEntity<BundleAnalyticsDTO> getBundleAnalyticsById(@PathVariable Long id) {
        return ResponseEntity.ok(analyticsService.getBundleAnalyticsById(id));
    }
}
