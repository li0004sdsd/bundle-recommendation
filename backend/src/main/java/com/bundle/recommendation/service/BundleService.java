package com.bundle.recommendation.service;

import com.bundle.recommendation.dto.BundleDTO;
import com.bundle.recommendation.dto.BundleProductDTO;
import com.bundle.recommendation.entity.Bundle;
import com.bundle.recommendation.entity.BundleProduct;
import com.bundle.recommendation.entity.Product;
import com.bundle.recommendation.repository.BundleProductRepository;
import com.bundle.recommendation.repository.BundleRepository;
import com.bundle.recommendation.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BundleService {

    private final BundleRepository bundleRepository;
    private final BundleProductRepository bundleProductRepository;
    private final ProductRepository productRepository;

    public List<BundleDTO> findAll() {
        return bundleRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<BundleDTO> findActive() {
        return bundleRepository.findByActiveTrue().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public BundleDTO findById(Long id) {
        return bundleRepository.findById(id).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public BundleDTO create(BundleDTO dto) {
        Bundle bundle = new Bundle();
        bundle.setName(dto.getName());
        bundle.setDescription(dto.getDescription());
        bundle.setDiscountRate(dto.getDiscountRate() != null ? dto.getDiscountRate() : 0.0);
        bundle.setBundleType(dto.getBundleType() != null ? dto.getBundleType() : "MANUAL");
        bundle.setActive(true);
        Bundle saved = bundleRepository.save(bundle);
        if (dto.getProducts() != null) {
            for (BundleProductDTO bpDTO : dto.getProducts()) {
                BundleProduct bp = new BundleProduct();
                bp.setBundle(saved);
                Product product = productRepository.findById(bpDTO.getProductId()).orElseThrow();
                bp.setProduct(product);
                bp.setQuantity(bpDTO.getQuantity() != null ? bpDTO.getQuantity() : 1);
                bundleProductRepository.save(bp);
            }
        }
        return toDTO(bundleRepository.findById(saved.getId()).orElseThrow());
    }

    @Transactional
    public BundleDTO update(Long id, BundleDTO dto) {
        Bundle bundle = bundleRepository.findById(id).orElseThrow();
        bundle.setName(dto.getName());
        bundle.setDescription(dto.getDescription());
        bundle.setDiscountRate(dto.getDiscountRate());
        bundle.setActive(dto.getActive());
        bundleProductRepository.deleteByBundleId(id);
        if (dto.getProducts() != null) {
            for (BundleProductDTO bpDTO : dto.getProducts()) {
                BundleProduct bp = new BundleProduct();
                bp.setBundle(bundle);
                Product product = productRepository.findById(bpDTO.getProductId()).orElseThrow();
                bp.setProduct(product);
                bp.setQuantity(bpDTO.getQuantity() != null ? bpDTO.getQuantity() : 1);
                bundleProductRepository.save(bp);
            }
        }
        return toDTO(bundleRepository.save(bundle));
    }

    public void delete(Long id) {
        bundleRepository.deleteById(id);
    }

    @Transactional
    public void recordView(Long id) {
        Bundle bundle = bundleRepository.findById(id).orElseThrow();
        bundle.setViewCount(bundle.getViewCount() + 1);
        bundleRepository.save(bundle);
    }

    @Transactional
    public void recordCart(Long id) {
        Bundle bundle = bundleRepository.findById(id).orElseThrow();
        bundle.setCartCount(bundle.getCartCount() + 1);
        bundleRepository.save(bundle);
    }

    @Transactional
    public void recordPurchase(Long id, BigDecimal amount) {
        Bundle bundle = bundleRepository.findById(id).orElseThrow();
        bundle.setPurchaseCount(bundle.getPurchaseCount() + 1);
        bundle.setTotalRevenue(bundle.getTotalRevenue().add(amount));
        bundleRepository.save(bundle);
    }

    public BundleDTO toDTO(Bundle bundle) {
        BundleDTO dto = new BundleDTO();
        dto.setId(bundle.getId());
        dto.setName(bundle.getName());
        dto.setDescription(bundle.getDescription());
        dto.setDiscountRate(bundle.getDiscountRate());
        dto.setBundleType(bundle.getBundleType());
        dto.setActive(bundle.getActive());
        dto.setViewCount(bundle.getViewCount());
        dto.setCartCount(bundle.getCartCount());
        dto.setPurchaseCount(bundle.getPurchaseCount());
        dto.setTotalRevenue(bundle.getTotalRevenue());
        List<BundleProduct> bps = bundleProductRepository.findByBundleId(bundle.getId());
        List<BundleProductDTO> bpDTOs = bps.stream().map(bp -> {
            BundleProductDTO bpDTO = new BundleProductDTO();
            bpDTO.setId(bp.getId());
            bpDTO.setProductId(bp.getProduct().getId());
            bpDTO.setProductName(bp.getProduct().getName());
            bpDTO.setProductPrice(bp.getProduct().getPrice());
            bpDTO.setQuantity(bp.getQuantity());
            return bpDTO;
        }).collect(Collectors.toList());
        dto.setProducts(bpDTOs);
        BigDecimal originalPrice = bpDTOs.stream()
                .map(bp -> bp.getProductPrice().multiply(BigDecimal.valueOf(bp.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setOriginalPrice(originalPrice);
        dto.setBundlePrice(originalPrice.multiply(BigDecimal.valueOf(1 - bundle.getDiscountRate())));
        return dto;
    }
}
