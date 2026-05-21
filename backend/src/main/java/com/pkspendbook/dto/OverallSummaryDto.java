package com.pkspendbook.dto;

import java.math.BigDecimal;

public record OverallSummaryDto(
        BigDecimal todayExpense,
        BigDecimal monthExpense,
        BigDecimal monthInvestment,
        BigDecimal monthTotalExpense,
        int transactionCountThisMonth) {
}
