package com.financetracker.dto;

import com.financetracker.dto.BudgetDto.BudgetResponse;
import com.financetracker.entity.TransactionType;
import java.math.BigDecimal;
import java.util.List;

public final class SummaryDto {

    private SummaryDto() {
    }

    public record CategoryBreakdown(
        Long categoryId,
        String categoryName,
        TransactionType type,
        BigDecimal totalAmount
    ) {
    }

    public record MonthlySummaryResponse(
        String month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netBalance,
        List<CategoryBreakdown> categoryBreakdown,
        List<BudgetResponse> budgets
    ) {
    }
}
