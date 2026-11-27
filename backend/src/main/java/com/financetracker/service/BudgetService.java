package com.financetracker.service;

import com.financetracker.dto.BudgetDto.BudgetRequest;
import com.financetracker.dto.BudgetDto.BudgetResponse;
import com.financetracker.entity.Budget;
import com.financetracker.entity.Category;
import com.financetracker.entity.TransactionType;
import com.financetracker.entity.User;
import com.financetracker.exception.ApiException;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.CategoryRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.TransactionRepository.CategorySpendProjection;
import com.financetracker.repository.UserRepository;
import com.financetracker.security.SecurityUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public BudgetService(
        BudgetRepository budgetRepository,
        CategoryRepository categoryRepository,
        TransactionRepository transactionRepository,
        UserRepository userRepository
    ) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> list(String month) {
        Long userId = SecurityUtils.currentUserId();
        YearMonth ym = MonthUtils.parseOrDefault(month);
        Map<Long, BigDecimal> spentByCategory = expenseTotalsByCategory(userId, ym);

        return budgetRepository.findByUserIdOrderByCategoryNameAsc(userId).stream()
            .map(b -> toBudgetResponse(b, spentByCategory.getOrDefault(b.getCategory().getId(), BigDecimal.ZERO)))
            .toList();
    }

    @Transactional
    public BudgetResponse upsert(BudgetRequest request, String month) {
        Long userId = SecurityUtils.currentUserId();
        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));

        if (category.getType() != TransactionType.EXPENSE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Budgets can only be set for expense categories");
        }

        Budget budget = budgetRepository.findByUserIdAndCategoryId(userId, category.getId())
            .orElseGet(() -> new Budget(userRepository.getReferenceById(userId), category, request.monthlyLimit()));
        budget.setMonthlyLimit(request.monthlyLimit());
        Budget saved = budgetRepository.save(budget);

        YearMonth ym = MonthUtils.parseOrDefault(month);
        Map<Long, BigDecimal> spentByCategory = expenseTotalsByCategory(userId, ym);
        return toBudgetResponse(saved, spentByCategory.getOrDefault(category.getId(), BigDecimal.ZERO));
    }

    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.currentUserId();
        Budget budget = budgetRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Budget not found"));
        budgetRepository.delete(budget);
    }

    Map<Long, BigDecimal> expenseTotalsByCategory(Long userId, YearMonth ym) {
        return transactionRepository.summarizeByCategory(userId, ym.atDay(1), ym.atEndOfMonth())
            .stream()
            .filter(row -> row.getType() == TransactionType.EXPENSE)
            .collect(Collectors.toMap(
                CategorySpendProjection::getCategoryId,
                CategorySpendProjection::getTotalAmount
            ));
    }

    static BudgetResponse toBudgetResponse(Budget budget, BigDecimal spent) {
        BigDecimal limit = budget.getMonthlyLimit();
        BigDecimal remaining = limit.subtract(spent);
        double percentUsed = limit.compareTo(BigDecimal.ZERO) > 0
            ? spent.multiply(BigDecimal.valueOf(100))
                .divide(limit, 1, RoundingMode.HALF_UP)
                .doubleValue()
            : 0.0;

        return new BudgetResponse(
            budget.getId(),
            budget.getCategory().getId(),
            budget.getCategory().getName(),
            limit,
            spent,
            remaining,
            percentUsed,
            spent.compareTo(limit) > 0
        );
    }
}
