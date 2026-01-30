package org.example.demoday1.orderItem.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.demoday1.order.domain.Order;
import org.example.demoday1.order.persentation.JpaOrderRepository;
import org.example.demoday1.orderItem.application.dto.OrderItemRequest;
import org.example.demoday1.orderItem.application.dto.OrderItemResponse;
import org.example.demoday1.orderItem.domain.OrderItems;
import org.example.demoday1.orderItem.mapper.OrderItemMapper;
import org.example.demoday1.orderItem.repository.JpaOrderItemRepository;
import org.example.demoday1.product.domain.Product;
import org.example.demoday1.product.repository.JpaProductRepository;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderItemService {
    private final JpaOrderItemRepository jpaOrderItemRepository;
    private final OrderItemMapper  orderItemMapper;
    private final JpaProductRepository  jpaProductRepository;
    private final JpaOrderRepository jpaOrderRepository;

    @Transactional
    public Response<OrderItemResponse> createOrderItem(OrderItemRequest orderItemRequest) {
        try {

            Product product = jpaProductRepository.findByPublicId(orderItemRequest.productId())
                    .orElseThrow(() -> new RuntimeException("Product không tồn tại"));

            Order order = jpaOrderRepository.findByPublicId(orderItemRequest.orderId())
                    .orElseThrow(() -> new RuntimeException("Order không tồn tại"));
            OrderItems orderItems = OrderItems.builder()
                    .product(product)
                    .order(order)
                    .quantity(orderItemRequest.quantity())
                    .priceAtPurchase(product.getPrice())
                    .build();

            // Lưu entity
            orderItems = jpaOrderItemRepository.save(orderItems);

            // Map entity → Response DTO
            OrderItemResponse response = orderItemMapper.OrderItemsToOrderItemResponse(orderItems);

            return Response.success(response);

        } catch (Exception ex) {
            return Response.badRequest(ex.getMessage());
        }
    }

}
