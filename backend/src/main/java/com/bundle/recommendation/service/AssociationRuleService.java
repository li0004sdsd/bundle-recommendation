package com.bundle.recommendation.service;

import com.bundle.recommendation.dto.AssociationRuleDTO;
import com.bundle.recommendation.entity.OrderItem;
import com.bundle.recommendation.entity.Product;
import com.bundle.recommendation.repository.OrderItemRepository;
import com.bundle.recommendation.repository.OrderRepository;
import com.bundle.recommendation.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssociationRuleService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public List<AssociationRuleDTO> computeRules(Double minSupport, Double minConfidence) {
        List<OrderItem> allItems = orderItemRepository.findAllCompletedOrderItems();
        Map<Long, Set<Long>> orderProductMap = new HashMap<>();
        for (OrderItem item : allItems) {
            orderProductMap.computeIfAbsent(item.getOrder().getId(), k -> new HashSet<>())
                    .add(item.getProduct().getId());
        }
        int totalOrders = orderProductMap.size();
        if (totalOrders == 0) return Collections.emptyList();

        Map<Long, Integer> itemCount = new HashMap<>();
        Map<String, Integer> pairCount = new HashMap<>();
        for (Set<Long> products : orderProductMap.values()) {
            List<Long> productList = new ArrayList<>(products);
            for (Long pid : productList) {
                itemCount.merge(pid, 1, Integer::sum);
            }
            for (int i = 0; i < productList.size(); i++) {
                for (int j = i + 1; j < productList.size(); j++) {
                    Long a = Math.min(productList.get(i), productList.get(j));
                    Long b = Math.max(productList.get(i), productList.get(j));
                    String key = a + "_" + b;
                    pairCount.merge(key, 1, Integer::sum);
                }
            }
        }

        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<AssociationRuleDTO> rules = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : pairCount.entrySet()) {
            String[] parts = entry.getKey().split("_");
            Long aId = Long.parseLong(parts[0]);
            Long bId = Long.parseLong(parts[1]);
            int coCount = entry.getValue();
            double support = (double) coCount / totalOrders;
            if (support < minSupport) continue;

            double confAB = itemCount.getOrDefault(aId, 0) > 0 ? (double) coCount / itemCount.get(aId) : 0;
            double confBA = itemCount.getOrDefault(bId, 0) > 0 ? (double) coCount / itemCount.get(bId) : 0;

            if (confAB >= minConfidence) {
                AssociationRuleDTO dto = new AssociationRuleDTO();
                dto.setProductAId(aId);
                dto.setProductAName(productMap.containsKey(aId) ? productMap.get(aId).getName() : "Unknown");
                dto.setProductBId(bId);
                dto.setProductBName(productMap.containsKey(bId) ? productMap.get(bId).getName() : "Unknown");
                dto.setSupport(Math.round(support * 10000.0) / 10000.0);
                dto.setConfidence(Math.round(confAB * 10000.0) / 10000.0);
                double supportB = itemCount.getOrDefault(bId, 0) / (double) totalOrders;
                dto.setLift(supportB > 0 ? Math.round(confAB / supportB * 100.0) / 100.0 : 0);
                dto.setCoOccurrenceCount(coCount);
                rules.add(dto);
            }
            if (!aId.equals(bId) && confBA >= minConfidence) {
                AssociationRuleDTO dto = new AssociationRuleDTO();
                dto.setProductAId(bId);
                dto.setProductAName(productMap.containsKey(bId) ? productMap.get(bId).getName() : "Unknown");
                dto.setProductBId(aId);
                dto.setProductBName(productMap.containsKey(aId) ? productMap.get(aId).getName() : "Unknown");
                dto.setSupport(Math.round(support * 10000.0) / 10000.0);
                dto.setConfidence(Math.round(confBA * 10000.0) / 10000.0);
                double supportB = itemCount.getOrDefault(aId, 0) / (double) totalOrders;
                dto.setLift(supportB > 0 ? Math.round(confBA / supportB * 100.0) / 100.0 : 0);
                dto.setCoOccurrenceCount(coCount);
                rules.add(dto);
            }
        }
        rules.sort((a, b) -> Double.compare(b.getLift(), a.getLift()));
        return rules;
    }

    public List<AssociationRuleDTO> getTopRules() {
        return computeRules(0.1, 0.3);
    }

    public List<Long> getRecommendedProductIds(Long productId, int topN) {
        List<AssociationRuleDTO> rules = computeRules(0.05, 0.1);
        return rules.stream()
                .filter(r -> r.getProductAId().equals(productId))
                .sorted((a, b) -> Double.compare(b.getConfidence(), a.getConfidence()))
                .limit(topN)
                .map(AssociationRuleDTO::getProductBId)
                .collect(Collectors.toList());
    }
}
