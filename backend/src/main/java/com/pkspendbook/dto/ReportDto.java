package com.pkspendbook.dto;

import java.util.List;

public record ReportDto(
        List<ChartPointDto> dailySpending,
        List<ChartPointDto> monthlyByCategory,
        List<ChartPointDto> investments,
        OverallSummaryDto summary) {
}
