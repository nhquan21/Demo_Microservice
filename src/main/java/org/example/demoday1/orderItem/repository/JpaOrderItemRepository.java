package org.example.demoday1.orderItem.repository;

import org.example.demoday1.orderItem.domain.OrderItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaOrderItemRepository extends JpaRepository<OrderItems,Long> {
}
