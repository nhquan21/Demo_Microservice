package org.example.demoday1.orderItem.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse (UUID publicId, Integer orderId, Integer productId, Integer quantity, BigDecimal priceAtPurchase){
}
