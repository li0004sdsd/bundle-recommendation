package com.bundle.recommendation.service;

import com.bundle.recommendation.dto.OrderDTO;
import com.bundle.recommendation.entity.Order;
import com.bundle.recommendation.entity.OrderItem;
import com.bundle.recommendation.entity.Product;
import com.bundle.recommendation.entity.User;
import com.bundle.recommendation.repository.OrderItemRepository;
import com.bundle.recommendation.repository.OrderRepository;
import com.bundle.recommendation.repository.ProductRepository;
import com.bundle.recommendation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public List<OrderDTO> findAll() {
        return orderRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO create(OrderDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        Order order = new Order();
        order.setOrderNo("ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + new Random().nextInt(1000));
        order.setUser(user);
        order.setStatus("COMPLETED");
        BigDecimal total = BigDecimal.ZERO;
        Order saved = orderRepository.save(order);
        for (Long productId : dto.getProductIds()) {
            Product product = productRepository.findById(productId).orElseThrow();
            OrderItem item = new OrderItem();
            item.setOrder(saved);
            item.setProduct(product);
            item.setQuantity(1);
            item.setPrice(product.getPrice());
            total = total.add(product.getPrice());
            orderItemRepository.save(item);
        }
        saved.setTotalAmount(total);
        orderRepository.save(saved);
        return toDTO(saved);
    }

    private OrderDTO toDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        dto.setProductIds(items.stream().map(i -> i.getProduct().getId()).collect(Collectors.toList()));
        return dto;
    }
}
