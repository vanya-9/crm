package com.shift.crm.service;

import com.shift.crm.entity.Seller;
import com.shift.crm.entity.Transaction;
import com.shift.crm.enums.PaymentType;
import com.shift.crm.enums.PeriodType;
import com.shift.crm.repository.SellerRepository;
import com.shift.crm.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock private SellerRepository sellerRepository;
    @Mock private TransactionRepository transactionRepository;
    @InjectMocks private AnalyticsService analyticsService;

    private Seller seller1, seller2;
    private Transaction tx1, tx2, tx3;

    @BeforeEach
    void setUp() {
        seller1 = new Seller("Ivan", "ivan@mail.com");
        seller2 = new Seller("Anna", "anna@mail.com");

        LocalDateTime date = LocalDateTime.of(2024, 5, 10, 12, 0);
        tx1 = new Transaction(seller1, new BigDecimal("100"), PaymentType.CARD, date);
        tx2 = new Transaction(seller1, new BigDecimal("200"), PaymentType.CASH, date.plusDays(1));
        tx3 = new Transaction(seller2, new BigDecimal("50"), PaymentType.TRANSFER, date);
    }

    @Test
    void getMostProductiveSeller_returnsSellerWithMaxSum() {
        when(sellerRepository.findSellerSumsByPeriod(any(), any())).thenReturn(List.of(
                new Object[]{seller1, new BigDecimal("300")},
                new Object[]{seller2, new BigDecimal("50")}
        ));

        var result = analyticsService.getMostProductiveSeller(PeriodType.DAY, LocalDateTime.of(2024, 5, 10, 0, 0));
        assertEquals("Ivan", result.name());
    }

    @Test
    void getSellersBelowThreshold_returnsFilteredSellers() {
        when(sellerRepository.findSellerSumsByPeriod(any(), any())).thenReturn(List.of(
                new Object[]{seller1, new BigDecimal("100")},
                new Object[]{seller2, new BigDecimal("50")}
        ));

        var result = analyticsService.getSellersBelowThreshold(new BigDecimal("80"), PeriodType.MONTH, LocalDateTime.of(2024, 5, 1, 0, 0));
        assertEquals(1, result.size());
        assertEquals("Anna", result.get(0).name());
    }

    @Test
    void getBestPeriodForSeller_returnsDateWithMaxTransactions() {
        when(transactionRepository.findBySellerId(any())).thenReturn(List.of(tx1, tx2, tx3));
        var result = analyticsService.getBestPeriodForSeller(1L);
        assertEquals(LocalDateTime.of(2024, 5, 10, 0, 0), result);
    }
}