package com.shruti.orderplatform.repository;

import com.shruti.orderplatform.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // JpaRepository gives us save, findById, findAll, delete for free
}