package com.shift.crm.repository;

import com.shift.crm.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySellerIdAndTransactionDateBetween(Long sellerId, LocalDateTime start, LocalDateTime end);
    List<Transaction> findBySellerId(Long sellerId);
}