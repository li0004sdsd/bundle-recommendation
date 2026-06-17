package com.bundle.recommendation.controller;

import com.bundle.recommendation.dto.BundleDTO;
import com.bundle.recommendation.service.BundleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/bundles")
@RequiredArgsConstructor
public class BundleController {

    private final BundleService bundleService;

    @GetMapping
    public ResponseEntity<List<BundleDTO>> findAll() {
        return ResponseEntity.ok(bundleService.findAll());
    }

    @GetMapping("/active")
    public ResponseEntity<List<BundleDTO>> findActive() {
        return ResponseEntity.ok(bundleService.findActive());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BundleDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(bundleService.findById(id));
    }

    @PostMapping
    public ResponseEntity<BundleDTO> create(@RequestBody BundleDTO dto) {
        return ResponseEntity.ok(bundleService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BundleDTO> update(@PathVariable Long id, @RequestBody BundleDTO dto) {
        return ResponseEntity.ok(bundleService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bundleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<Void> recordView(@PathVariable Long id) {
        bundleService.recordView(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/cart")
    public ResponseEntity<Void> recordCart(@PathVariable Long id) {
        bundleService.recordCart(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/purchase")
    public ResponseEntity<Void> recordPurchase(@PathVariable Long id, @RequestParam BigDecimal amount) {
        bundleService.recordPurchase(id, amount);
        return ResponseEntity.ok().build();
    }
}
