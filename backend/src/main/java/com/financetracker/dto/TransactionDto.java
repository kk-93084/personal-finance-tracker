package com.financetracker.dto;

import com.financetracker.entity.Transaction;
import com.financetracker.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class TransactionDto {

    private TransactionDto() {
    }

    public record TransactionRequest(
        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Category is required")
        Long categoryId,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Amount can have at most 2 decimal places")
        BigDecimal amount,

        @Size(max = 255, message = "Description must be at most 255 characters")
        String description,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate
    ) {
    }

    public record TransactionResponse(
        Long id,
        TransactionType type,
        Long categoryId,
        String categoryName,
        BigDecimal amount,
        String description,
        LocalDate transactionDate,
        Instant createdAt
    ) {
        public static TransactionResponse from(Transaction tx) {
            return new TransactionResponse(
                tx.getId(),
                tx.getType(),
                tx.getCategory().getId(),
                tx.getCategory().getName(),
                tx.getAmount(),
                tx.getDescription(),
                tx.getTransactionDate(),
                tx.getCreatedAt()
            );
        }
    }
}
