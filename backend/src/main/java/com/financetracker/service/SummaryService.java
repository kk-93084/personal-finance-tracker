package com.financetracker.service;

import com.financetracker.dto.BudgetDto.BudgetResponse;
import com.financetracker.dto.SummaryDto.CategoryBreakdown;
import com.financetracker.dto.SummaryDto.MonthlySummaryResponse;
import com.financetracker.entity.TransactionType;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.TransactionRepository.CategorySpendProjection;
import com.financetracker.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SummaryService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public SummaryService(TransactionRepository transactionRepository, BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public MonthlySummaryResponse monthlySummary(String month) {
        Long userId = SecurityUtils.currentUserId();
        YearMonth ym = MonthUtils.parseOrDefault(month);

        List<CategorySpendProjection> rows = transactionRepository.summarizeByCategory(
            userId,
            ym.atDay(1),
            ym.atEndOfMonth()
        );

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        Map<Long, BigDecimal> expenseByCategory = new HashMap<>();

        for (CategorySpendProjection row : rows) {
            if (row.getType() == TransactionType.INCOME) {
                totalIncome = totalIncome.add(row.getTotalAmount());
            } else {
                totalExpense = totalExpense.add(row.getTotalAmount());
                expenseByCategory.put(row.getCategoryId(), row.getTotalAmount());
            }
        }

        List<CategoryBreakdown> breakdown = rows.stream()
            .map(row -> new CategoryBreakdown(
                row.getCategoryId(),
                row.getCategoryName(),
                row.getType(),
                row.getTotalAmount()
            ))
            .toList();

        List<BudgetResponse> budgets = budgetRepository.findByUserIdOrderByCategoryNameAsc(userId).stream()
            .map(b -> BudgetService.toBudgetResponse(
                b,
                expenseByCategory.getOrDefault(b.getCategory().getId(), BigDecimal.ZERO)
            ))
            .toList();

        return new MonthlySummaryResponse(
            ym.toString(),
            totalIncome,
            totalExpense,
            totalIncome.subtract(totalExpense),
            breakdown,
            budgets
        );
    }
}
