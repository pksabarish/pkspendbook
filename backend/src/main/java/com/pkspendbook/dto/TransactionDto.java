package com.pkspendbook.dto;

import com.pkspendbook.entity.TransactionSource;
import com.pkspendbook.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionDto(
        Long id,
        String categoryName,
        BigDecimal amount,
        TransactionType type,
        TransactionSource source,
        LocalDate transactionDate,
        String note) {
}
