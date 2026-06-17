package com.bundle.recommendation.repository;

import com.bundle.recommendation.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id IN (SELECT o.id FROM Order o WHERE o.status = 'COMPLETED')")
    List<OrderItem> findAllCompletedOrderItems();
}
