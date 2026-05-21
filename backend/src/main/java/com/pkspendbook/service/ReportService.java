package com.pkspendbook.service;

import com.pkspendbook.dto.ChartPointDto;
import com.pkspendbook.dto.OverallSummaryDto;
import com.pkspendbook.dto.ReportDto;
import com.pkspendbook.entity.TransactionType;
import com.pkspendbook.repository.PkspendbookTransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final PkspendbookTransactionRepository transactionRepository;

    public ReportService(PkspendbookTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public ReportDto getMonthlyReport(Long userId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();
        LocalDate today = LocalDate.now();

        List<ChartPointDto> daily = transactionRepository
                .sumByDay(userId, TransactionType.EXPENSE, from, to)
                .stream()
                .map(row -> new ChartPointDto(row[0].toString(), (BigDecimal) row[1]))
                .toList();

        List<ChartPointDto> byCategory = transactionRepository
                .sumByCategory(userId, TransactionType.EXPENSE, from, to)
                .stream()
                .map(row -> new ChartPointDto((String) row[0], (BigDecimal) row[1]))
                .toList();

        List<ChartPointDto> investments = transactionRepository
                .sumByCategory(userId, TransactionType.INVESTMENT, from, to)
                .stream()
                .map(row -> new ChartPointDto((String) row[0], (BigDecimal) row[1]))
                .toList();

        BigDecimal monthExpense =
                transactionRepository.sumAmountByUserAndTypeBetween(userId, TransactionType.EXPENSE, from, to);
        BigDecimal monthInvestment =
                transactionRepository.sumAmountByUserAndTypeBetween(userId, TransactionType.INVESTMENT, from, to);
        BigDecimal todayExpense = transactionRepository.sumAmountByUserAndTypeBetween(
                userId, TransactionType.EXPENSE, today, today);

        OverallSummaryDto summary = new OverallSummaryDto(
                todayExpense,
                monthExpense,
                monthInvestment,
                monthExpense,
                daily.size());

        return new ReportDto(daily, byCategory, investments, summary);
    }
}
