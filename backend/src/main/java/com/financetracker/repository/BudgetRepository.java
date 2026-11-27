package com.financetracker.repository;

import com.financetracker.entity.Budget;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserIdOrderByCategoryNameAsc(Long userId);
    Optional<Budget> findByUserIdAndCategoryId(Long userId, Long categoryId);
    Optional<Budget> findByIdAndUserId(Long id, Long userId);
}
