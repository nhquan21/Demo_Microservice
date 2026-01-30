package org.example.demoday1.order.mapper;

import org.example.demoday1.order.application.dto.OrderResponse;
import org.example.demoday1.order.domain.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse OrderToOrderResponse(Order order);
}
