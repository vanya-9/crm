package com.shift.crm.repository;

import com.shift.crm.entity.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {
    
    @Query("SELECT s FROM Seller s WHERE s.deleted = false")
    List<Seller> findAllActive();

    @Query("SELECT s FROM Seller s WHERE s.id = :id AND s.deleted = false")
    Seller findActiveById(@Param("id") Long id);

    @Query("""
        SELECT t.seller, SUM(t.amount) 
        FROM Transaction t 
        JOIN t.seller s 
        WHERE s.deleted = false 
          AND t.transactionDate BETWEEN :start AND :end
        GROUP BY t.seller
    """)
    List<Object[]> findSellerSumsByPeriod(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}