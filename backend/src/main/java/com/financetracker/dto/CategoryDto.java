package com.financetracker.dto;

import com.financetracker.entity.Category;
import com.financetracker.entity.TransactionType;

public record CategoryDto(Long id, String name, TransactionType type) {
    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getId(), category.getName(), category.getType());
    }
}
