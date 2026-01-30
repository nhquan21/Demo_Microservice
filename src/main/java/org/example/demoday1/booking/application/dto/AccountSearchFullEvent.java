package org.example.demoday1.booking.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountSearchFullEvent {
    private String searchedAccountNumber;
    private BigDecimal minBalance;
    private BigDecimal maxBalance;
    private long totalResults;
    private LocalDateTime timestamp;
    private String username;
    private List<DisplayCardAccount> accounts;
}