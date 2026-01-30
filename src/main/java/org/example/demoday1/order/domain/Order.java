package org.example.demoday1.order.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.demoday1.account.domain.Account;
import org.example.demoday1.orderItem.domain.OrderItems;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Table(name = "orders")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_date")
    private LocalDateTime transactionDate;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @ManyToOne
    @JoinColumn(name = "customer_id",referencedColumnName = "id")
    private Account account;

    @UuidGenerator
    @Column(name = "public_id", nullable = false,updatable = false)
    private UUID publicId;

    @OneToMany(mappedBy = "order",fetch = FetchType.LAZY)
    private List<OrderItems>  orderItems;

}
