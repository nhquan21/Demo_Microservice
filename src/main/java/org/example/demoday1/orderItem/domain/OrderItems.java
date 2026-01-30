package org.example.demoday1.orderItem.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.demoday1.order.domain.Order;
import org.example.demoday1.product.domain.Product;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Table(name = "order_items")
@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderItems {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "price_at_purchase")
    private BigDecimal priceAtPurchase;

    @UuidGenerator
    @Column(name = "public_id", nullable = false,updatable = false)
    private UUID publicId;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

}
