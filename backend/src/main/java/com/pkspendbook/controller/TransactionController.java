package com.pkspendbook.controller;

import com.pkspendbook.dto.CreateTransactionRequest;
import com.pkspendbook.dto.TransactionDto;
import com.pkspendbook.security.PkspendbookUserPrincipal;
import com.pkspendbook.service.TransactionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pkspendbook/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionDto> list(@AuthenticationPrincipal PkspendbookUserPrincipal principal) {
        return transactionService.listForUser(principal.userId());
    }

    @PostMapping
    public TransactionDto create(
            @AuthenticationPrincipal PkspendbookUserPrincipal principal,
            @Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.create(principal.userId(), request);
    }
}
