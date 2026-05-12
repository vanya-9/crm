package com.shift.crm.entity;

import com.shift.crm.enums.PaymentType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false)
    private PaymentType paymentType;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    public Transaction(){}
    public Transaction(Seller seller, BigDecimal amount, PaymentType paymentType, LocalDateTime transactionDate){
        this.seller = seller;
        this.amount = amount;
        this.paymentType = paymentType;
        this.transactionDate = transactionDate;
    }

    public Long getId() { return id; }
    public Seller getSeller() { return seller; }
    public BigDecimal getAmount() { return amount; }
    public PaymentType getPaymentType() { return paymentType; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
}
