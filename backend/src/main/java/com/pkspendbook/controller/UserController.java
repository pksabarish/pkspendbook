package com.pkspendbook.controller;

import com.pkspendbook.dto.LinkWhatsappRequest;
import com.pkspendbook.dto.UserProfileDto;
import com.pkspendbook.entity.PkspendbookUser;
import com.pkspendbook.repository.PkspendbookUserRepository;
import com.pkspendbook.security.PkspendbookUserPrincipal;
import com.pkspendbook.service.TransactionService;
import com.pkspendbook.service.UserMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pkspendbook/users")
public class UserController {

    private final PkspendbookUserRepository userRepository;
    private final UserMapper userMapper;
    private final TransactionService transactionService;

    public UserController(
            PkspendbookUserRepository userRepository,
            UserMapper userMapper,
            TransactionService transactionService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.transactionService = transactionService;
    }

    @GetMapping("/me")
    public UserProfileDto me(@AuthenticationPrincipal PkspendbookUserPrincipal principal) {
        PkspendbookUser user = userRepository
                .findById(principal.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return userMapper.toDto(user);
    }

    @PostMapping("/me/link-whatsapp")
    public UserProfileDto linkWhatsapp(
            @AuthenticationPrincipal PkspendbookUserPrincipal principal,
            @Valid @RequestBody LinkWhatsappRequest request) {
        return transactionService.linkWhatsapp(principal.userId(), request.whatsappNumber());
    }
}
