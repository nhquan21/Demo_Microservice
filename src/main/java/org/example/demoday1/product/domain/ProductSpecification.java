package org.example.demoday1.product.domain;

import org.example.demoday1.account.domain.Account;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {
    public static Specification<Product> hasBalance(BigDecimal balance) {
        return (root, query, cb) ->
                cb.equal(root.get("balance"), balance);
    }
    public static Specification<Product> hasBalanceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) ->
                cb.between(root.get("balance"), min, max);
    }
}
