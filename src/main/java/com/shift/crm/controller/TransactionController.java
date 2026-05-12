package com.shift.crm.controller;

import com.shift.crm.dto.TransactionRequest;
import com.shift.crm.dto.TransactionResponse;
import com.shift.crm.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponse> getAll() { return transactionService.getAllTransactions(); }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable Long id) { return transactionService.getTransactionById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody TransactionRequest req) { return transactionService.createTransaction(req); }

    @GetMapping("/seller/{sellerId}")
    public List<TransactionResponse> getBySeller(@PathVariable Long sellerId) { return transactionService.getTransactionsBySeller(sellerId); }
}