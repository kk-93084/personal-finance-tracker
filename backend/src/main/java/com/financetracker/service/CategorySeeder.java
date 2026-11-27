package com.financetracker.service;

import com.financetracker.entity.Category;
import com.financetracker.entity.TransactionType;
import com.financetracker.repository.CategoryRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CategorySeeder implements CommandLineRunner {

    private static final List<Category> DEFAULT_CATEGORIES = List.of(
        new Category("Food", TransactionType.EXPENSE),
        new Category("Transport", TransactionType.EXPENSE),
        new Category("Rent", TransactionType.EXPENSE),
        new Category("Utilities", TransactionType.EXPENSE),
        new Category("Shopping", TransactionType.EXPENSE),
        new Category("Entertainment", TransactionType.EXPENSE),
        new Category("Healthcare", TransactionType.EXPENSE),
        new Category("Other Expense", TransactionType.EXPENSE),
        new Category("Salary", TransactionType.INCOME),
        new Category("Freelance", TransactionType.INCOME),
        new Category("Investments", TransactionType.INCOME),
        new Category("Other Income", TransactionType.INCOME)
    );

    private final CategoryRepository categoryRepository;

    public CategorySeeder(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        for (Category category : DEFAULT_CATEGORIES) {
            if (!categoryRepository.existsByNameIgnoreCaseAndType(category.getName(), category.getType())) {
                categoryRepository.save(new Category(category.getName(), category.getType()));
            }
        }
    }
}
