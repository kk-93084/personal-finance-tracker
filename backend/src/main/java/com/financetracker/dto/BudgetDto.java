package com.financetracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class BudgetDto {

    private BudgetDto() {
    }

    public record BudgetRequest(
        @NotNull(message = "Category is required")
        Long categoryId,

        @NotNull(message = "Monthly limit is required")
        @DecimalMin(value = "0.01", message = "Monthly limit must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Monthly limit can have at most 2 decimal places")
        BigDecimal monthlyLimit
    ) {
    }

    public record BudgetResponse(
        Long id,
        Long categoryId,
        String categoryName,
        BigDecimal monthlyLimit,
        BigDecimal spent,
        BigDecimal remaining,
        double percentUsed,
        boolean overBudget
    ) {
    }
}
