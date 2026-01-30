package org.example.demoday1.account.domain;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class CustomerSpecification {


    public static Specification<Account> hasBalance(BigDecimal balance) {
        return (root, query, cb) ->
                cb.equal(root.get("balance"), balance);
    }
    public static Specification<Account> hasBalanceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) ->
                cb.between(root.get("balance"), min, max);
    }
}
