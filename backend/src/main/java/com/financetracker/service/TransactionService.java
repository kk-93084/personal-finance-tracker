package com.financetracker.service;

import com.financetracker.dto.TransactionDto.TransactionRequest;
import com.financetracker.dto.TransactionDto.TransactionResponse;
import com.financetracker.entity.Category;
import com.financetracker.entity.Transaction;
import com.financetracker.entity.TransactionType;
import com.financetracker.entity.User;
import com.financetracker.exception.ApiException;
import com.financetracker.repository.CategoryRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.UserRepository;
import com.financetracker.security.SecurityUtils;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TransactionService(
        TransactionRepository transactionRepository,
        CategoryRepository categoryRepository,
        UserRepository userRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> list(String month, TransactionType type, Long categoryId) {
        Long userId = SecurityUtils.currentUserId();
        YearMonth ym = MonthUtils.parseOptional(month);
        LocalDate start = (ym != null) ? ym.atDay(1) : null;
        LocalDate end = (ym != null) ? ym.atEndOfMonth() : null;

        return transactionRepository.findFiltered(userId, start, end, type, categoryId)
            .stream()
            .map(TransactionResponse::from)
            .toList();
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Long userId = SecurityUtils.currentUserId();
        User user = userRepository.getReferenceById(userId);
        Category category = resolveAndValidateCategory(request.categoryId(), request.type());

        Transaction saved = transactionRepository.save(new Transaction(
            user,
            category,
            request.type(),
            request.amount(),
            normalizeDescription(request.description()),
            request.transactionDate()
        ));
        return TransactionResponse.from(saved);
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Long userId = SecurityUtils.currentUserId();
        Transaction tx = transactionRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));

        Category category = resolveAndValidateCategory(request.categoryId(), request.type());
        tx.setCategory(category);
        tx.setType(request.type());
        tx.setAmount(request.amount());
        tx.setDescription(normalizeDescription(request.description()));
        tx.setTransactionDate(request.transactionDate());

        return TransactionResponse.from(transactionRepository.save(tx));
    }

    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.currentUserId();
        Transaction tx = transactionRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));
        transactionRepository.delete(tx);
    }

    private Category resolveAndValidateCategory(Long categoryId, TransactionType type) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
        if (category.getType() != type) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Category '" + category.getName() + "' belongs to " + category.getType() + " transactions"
            );
        }
        return category;
    }

    private static String normalizeDescription(String description) {
        if (description == null) {
            return "";
        }
        return description.trim();
    }
}
