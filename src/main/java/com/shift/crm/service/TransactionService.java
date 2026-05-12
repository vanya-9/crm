package com.shift.crm.service;

import com.shift.crm.dto.TransactionRequest;
import com.shift.crm.dto.TransactionResponse;
import com.shift.crm.entity.Seller;
import com.shift.crm.entity.Transaction;
import com.shift.crm.exception.ResourceNotFoundException;
import com.shift.crm.repository.SellerRepository;
import com.shift.crm.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final SellerRepository sellerRepository;

    public TransactionService(TransactionRepository transactionRepository, SellerRepository sellerRepository) {
        this.transactionRepository = transactionRepository;
        this.sellerRepository = sellerRepository;
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::toResponse).toList();
    }

    public TransactionResponse getTransactionById(Long id) {
        Transaction t = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
        return toResponse(t);
    }

    public List<TransactionResponse> getTransactionsBySeller(Long sellerId) {
        Seller seller = sellerRepository.findActiveById(sellerId);
        if (seller == null) throw new ResourceNotFoundException("Seller", sellerId);
        return transactionRepository.findBySellerId(sellerId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public TransactionResponse createTransaction(TransactionRequest request) {
        Seller seller = sellerRepository.findActiveById(request.sellerId());
        if (seller == null) throw new ResourceNotFoundException("Seller", request.sellerId());
        Transaction t = new Transaction(seller, request.amount(), request.paymentType(), request.transactionDate());
        return toResponse(transactionRepository.save(t));
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(t.getId(), t.getSeller().getId(), t.getAmount(), t.getPaymentType(), t.getTransactionDate());
    }
}
