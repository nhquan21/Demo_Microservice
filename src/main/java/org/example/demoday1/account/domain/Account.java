package org.example.demoday1.account.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.demoday1.order.domain.Order;
import org.example.demoday1.user.domain.User;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "customers")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Số dư không được null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Số dư phải >= 0")
    @Column(nullable = false)
    private BigDecimal balance;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @NotNull(message = "User không được null")
    private User user;

    @OneToMany(mappedBy = "account")
    private List<Order> order;
}
