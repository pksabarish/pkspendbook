package com.pkspendbook.dto;

import com.pkspendbook.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionRequest(
        @NotBlank String categoryName,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        TransactionType type,
        LocalDate transactionDate,
        String note) {
}
