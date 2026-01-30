package org.example.demoday1.order.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.example.demoday1.account.domain.Account;
import org.example.demoday1.account.repository.JpaCustomerRepository;
import org.example.demoday1.infrastructure.exception.UserNotFoundException;
import org.example.demoday1.order.application.dto.BillOrderEvent;
import org.example.demoday1.order.application.dto.OrderRequest;
import org.example.demoday1.order.application.dto.OrderResponse;
import org.example.demoday1.order.domain.Order;
import org.example.demoday1.order.mapper.OrderMapper;
import org.example.demoday1.order.persentation.JpaOrderRepository;
import org.example.demoday1.orderItem.application.OrderItemService;
import org.example.demoday1.orderItem.application.dto.OrderItemRequest;
import org.example.demoday1.product.domain.Product;
import org.example.demoday1.product.repository.JpaProductRepository;
import org.example.demoday1.sharedkernel.service.Response;
import org.example.demoday1.user.domain.User;
import org.example.demoday1.user.repository.JpaUserRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class OrderService {
    private final JpaOrderRepository jpaOrderRepository;
    private final JpaCustomerRepository jpaCustomerRepository;
    private final JpaUserRepository jpaUserRepository;
    private final OrderMapper orderMapper;
    private final OrderItemService orderItemService;
    private final JpaProductRepository jpaProductRepository;
    private final KafkaTemplate<String,String> kafkaTemplate;

    @Transactional
    public Response<OrderResponse> createOrder(OrderRequest order) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            System.out.println("username = " + username);

            User existingUser = jpaUserRepository.findByEmail(username)
                    .orElseThrow(() -> new UserNotFoundException("User không tồn tại"));

            Account existingAccount = jpaCustomerRepository.findByUser(existingUser)
                    .orElseThrow(() -> new RuntimeException("Customer không tồn tại, không thể mua đồ: "+existingUser.getId()));

            if (!existingAccount.getId().equals(order.customerId())) {
                return Response.badRequest("Customer ID không hợp lệ");
            }

            if (existingAccount.getBalance().compareTo(order.totalAmount()) < 0) {
                return Response.badRequest("Balance không đủ để mua");
            }

            existingAccount.setBalance(existingAccount.getBalance().subtract(order.totalAmount()));
            jpaCustomerRepository.save(existingAccount);

            Order newOrder = Order.builder()
                    .account(existingAccount)
                    .totalAmount(order.totalAmount())
                    .transactionDate(LocalDateTime.now())
                    .build();

            Order savedOrder = jpaOrderRepository.saveAndFlush(newOrder);
            List<Product> products = jpaProductRepository.findAll();
            Map<UUID,Product> map = products.stream().collect(Collectors.toMap(Product::getPublicId, p -> p));
            for (OrderItemRequest item : order.items()) {
                Product product = map.get(item.productId());
                orderItemService.createOrderItem(
                        new OrderItemRequest(
                                savedOrder.getPublicId(),
                                product.getPublicId(),
                                item.quantity(),
                                product.getPrice()
                        )
                );
            }

            BillOrderEvent event = BillOrderEvent.builder()
                    .customerId(order.customerId())
                    .orderItems(order.items())
                    .totalAmount(order.totalAmount())
                    .transactionDate(LocalDateTime.now())
                    .build();

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            String json = mapper.writeValueAsString(event);
            kafkaTemplate.send("account-search-topic", json);

            OrderResponse response = orderMapper.OrderToOrderResponse(newOrder);
            return Response.success(response);

        } catch (Exception e) {
            return Response.badRequest(e.getMessage());
        }
    }
}
