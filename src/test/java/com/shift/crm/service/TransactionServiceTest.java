package com.shift.crm.service;

import com.shift.crm.dto.TransactionRequest;
import com.shift.crm.dto.TransactionResponse;
import com.shift.crm.entity.Seller;
import com.shift.crm.entity.Transaction;
import com.shift.crm.enums.PaymentType;
import com.shift.crm.exception.ResourceNotFoundException;
import com.shift.crm.repository.SellerRepository;
import com.shift.crm.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private SellerRepository sellerRepository;
    @InjectMocks private TransactionService transactionService;

    private Seller seller;
    private Transaction transaction;
    private TransactionRequest request;

    @BeforeEach
    void setUp() {
        seller = new Seller("Test Seller", "test@example.com");
        transaction = new Transaction(seller, new BigDecimal("100.50"), PaymentType.CARD, LocalDateTime.now());
        request = new TransactionRequest(1L, new BigDecimal("200.00"), PaymentType.CASH, LocalDateTime.of(2024, 5, 10, 12, 0));
    }

    @Test
    void getAllTransactions_returnsAll() {
        when(transactionRepository.findAll()).thenReturn(List.of(transaction));
        List<TransactionResponse> result = transactionService.getAllTransactions();
        assertEquals(1, result.size());
        assertEquals(new BigDecimal("100.50"), result.get(0).amount());
    }

    @Test
    void getTransactionById_found_returnsResponse() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));
        TransactionResponse result = transactionService.getTransactionById(1L);
        assertEquals(new BigDecimal("100.50"), result.amount());
    }

    @Test
    void getTransactionById_notFound_throwsException() {
        when(transactionRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> transactionService.getTransactionById(999L));
    }

    @Test
    void getTransactionsBySeller_found_returnsList() {
        when(sellerRepository.findActiveById(1L)).thenReturn(seller);
        when(transactionRepository.findBySellerId(1L)).thenReturn(List.of(transaction));
        List<TransactionResponse> result = transactionService.getTransactionsBySeller(1L);
        assertEquals(1, result.size());
    }

    @Test
    void getTransactionsBySeller_sellerNotFound_throwsException() {
        when(sellerRepository.findActiveById(anyLong())).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> transactionService.getTransactionsBySeller(999L));
    }

    @Test
    void createTransaction_sellerExists_savesAndReturns() {
        when(sellerRepository.findActiveById(anyLong())).thenReturn(seller);
        
        Transaction savedTx = new Transaction(seller, request.amount(), request.paymentType(), request.transactionDate());
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);
        
        TransactionResponse result = transactionService.createTransaction(request);
        
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        Transaction captured = captor.getValue();
        assertEquals(request.amount(), captured.getAmount());
        assertEquals(request.paymentType(), captured.getPaymentType());
        
        assertEquals(request.amount(), result.amount());
        assertEquals(request.paymentType(), result.paymentType());
    }

    @Test
    void createTransaction_sellerNotFound_throwsException() {
        when(sellerRepository.findActiveById(anyLong())).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> transactionService.createTransaction(request));
    }
}