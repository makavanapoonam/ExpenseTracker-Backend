package com.example.expensetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseDto {
    private Long id;
    private BigDecimal amount;
    private String currency;
    private String description;
    private Instant incurredAt;
    private Long userId;
    private Long categoryId;
    private Long budgetId;
}
