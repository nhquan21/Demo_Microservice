package org.example.demoday1.orderItem.application.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record OrderItemRequest (UUID orderId, UUID productId, Integer quantity, BigDecimal priceAtPurchase){

}
