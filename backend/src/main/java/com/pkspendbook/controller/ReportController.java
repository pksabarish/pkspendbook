package com.pkspendbook.controller;

import com.pkspendbook.dto.ReportDto;
import com.pkspendbook.security.PkspendbookUserPrincipal;
import com.pkspendbook.service.ReportService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pkspendbook/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public ReportDto monthly(
            @AuthenticationPrincipal PkspendbookUserPrincipal principal,
            @RequestParam int year,
            @RequestParam int month) {
        return reportService.getMonthlyReport(principal.userId(), year, month);
    }
}
