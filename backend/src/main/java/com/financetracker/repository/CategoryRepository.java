package com.financetracker.repository;

import com.financetracker.entity.Category;
import com.financetracker.entity.TransactionType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByTypeAscNameAsc();
    List<Category> findByTypeOrderByNameAsc(TransactionType type);
    boolean existsByNameIgnoreCaseAndType(String name, TransactionType type);
}
