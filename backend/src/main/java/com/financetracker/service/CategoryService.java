package com.financetracker.service;

import com.financetracker.dto.CategoryDto;
import com.financetracker.entity.TransactionType;
import com.financetracker.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories(TransactionType type) {
        var categories = (type == null)
            ? categoryRepository.findAllByOrderByTypeAscNameAsc()
            : categoryRepository.findByTypeOrderByNameAsc(type);
        return categories.stream().map(CategoryDto::from).toList();
    }
}
