package com.financetracker.controller;

import com.financetracker.dto.TransactionDto.TransactionRequest;
import com.financetracker.dto.TransactionDto.TransactionResponse;
import com.financetracker.entity.TransactionType;
import com.financetracker.service.TransactionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponse> list(
        @RequestParam(required = false) String month,
        @RequestParam(required = false) TransactionType type,
        @RequestParam(required = false) Long categoryId
    ) {
        return transactionService.list(month, type, categoryId);
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.create(request));
    }

    @PutMapping("/{id}")
    public TransactionResponse update(
        @PathVariable Long id,
        @Valid @RequestBody TransactionRequest request
    ) {
        return transactionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
