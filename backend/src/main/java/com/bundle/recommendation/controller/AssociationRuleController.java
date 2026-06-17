package com.bundle.recommendation.controller;

import com.bundle.recommendation.dto.AssociationRuleDTO;
import com.bundle.recommendation.service.AssociationRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class AssociationRuleController {

    private final AssociationRuleService associationRuleService;

    @GetMapping
    public ResponseEntity<List<AssociationRuleDTO>> getRules(
            @RequestParam(defaultValue = "0.1") Double minSupport,
            @RequestParam(defaultValue = "0.3") Double minConfidence) {
        return ResponseEntity.ok(associationRuleService.computeRules(minSupport, minConfidence));
    }

    @GetMapping("/top")
    public ResponseEntity<List<AssociationRuleDTO>> getTopRules() {
        return ResponseEntity.ok(associationRuleService.getTopRules());
    }

    @GetMapping("/recommend/{productId}")
    public ResponseEntity<List<Long>> getRecommendations(@PathVariable Long productId,
                                                          @RequestParam(defaultValue = "5") int topN) {
        return ResponseEntity.ok(associationRuleService.getRecommendedProductIds(productId, topN));
    }
}
