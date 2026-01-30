package org.example.demoday1.order.application.dto;

import org.example.demoday1.orderItem.application.dto.OrderItemRequest;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequest (Long customerId, BigDecimal totalAmount, List<OrderItemRequest> items) {
}
