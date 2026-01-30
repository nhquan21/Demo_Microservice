package org.example.demoday1.order.application.dto;

import lombok.*;
import org.example.demoday1.orderItem.application.dto.OrderItemRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BillOrderEvent {
    private Long customerId;
    private List<OrderItemRequest> orderItems;
    private LocalDateTime transactionDate;
    private BigDecimal totalAmount;
}

