package org.example.demoday1.account.application.dto;

import org.example.demoday1.user.domain.User;

import java.math.BigDecimal;

public record CreatedAccountDTO (
        BigDecimal balance
) {
}
