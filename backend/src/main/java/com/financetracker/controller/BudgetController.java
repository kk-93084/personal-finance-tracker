package com.financetracker.controller;

import com.financetracker.dto.BudgetDto.BudgetRequest;
import com.financetracker.dto.BudgetDto.BudgetResponse;
import com.financetracker.service.BudgetService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetResponse> list(@RequestParam(required = false) String month) {
        return budgetService.list(month);
    }

    @PutMapping
    public BudgetResponse upsert(
        @Valid @RequestBody BudgetRequest request,
        @RequestParam(required = false) String month
    ) {
        return budgetService.upsert(request, month);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        budgetService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
