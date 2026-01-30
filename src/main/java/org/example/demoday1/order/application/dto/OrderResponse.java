package org.example.demoday1.order.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse (Long customerId, BigDecimal totalAmount, LocalDateTime transactionDate){
}
