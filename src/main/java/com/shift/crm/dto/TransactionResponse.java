package com.shift.crm.dto;

import com.shift.crm.enums.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, Long sellerId, BigDecimal amount, PaymentType paymentType, LocalDateTime transactionDate) {}