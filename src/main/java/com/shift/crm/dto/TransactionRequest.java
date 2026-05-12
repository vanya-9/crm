package com.shift.crm.dto;

import com.shift.crm.enums.PaymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionRequest(
    @NotNull Long sellerId,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotNull PaymentType paymentType,
    @NotNull LocalDateTime transactionDate

){}