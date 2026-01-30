package org.example.demoday1.orderItem.mapper;

import org.example.demoday1.orderItem.application.dto.OrderItemResponse;
import org.example.demoday1.orderItem.domain.OrderItems;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    OrderItemResponse OrderItemsToOrderItemResponse(OrderItems orderItems);
}
