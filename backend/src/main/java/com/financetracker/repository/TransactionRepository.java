package com.financetracker.repository;

import com.financetracker.entity.Transaction;
import com.financetracker.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    interface CategorySpendProjection {
        Long getCategoryId();
        String getCategoryName();
        TransactionType getType();
        BigDecimal getTotalAmount();
    }

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    @Query("""
        SELECT t FROM Transaction t
        JOIN FETCH t.category
        WHERE t.user.id = :userId
          AND (:startDate IS NULL OR t.transactionDate >= :startDate)
          AND (:endDate IS NULL OR t.transactionDate <= :endDate)
          AND (:type IS NULL OR t.type = :type)
          AND (:categoryId IS NULL OR t.category.id = :categoryId)
        ORDER BY t.transactionDate DESC, t.id DESC
        """)
    List<Transaction> findFiltered(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("type") TransactionType type,
        @Param("categoryId") Long categoryId
    );

    @Query("""
        SELECT t.category.id AS categoryId,
               t.category.name AS categoryName,
               t.type AS type,
               SUM(t.amount) AS totalAmount
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.transactionDate BETWEEN :startDate AND :endDate
        GROUP BY t.category.id, t.category.name, t.type
        ORDER BY SUM(t.amount) DESC
        """)
    List<CategorySpendProjection> summarizeByCategory(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
