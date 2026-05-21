package com.pkspendbook.service;

import com.pkspendbook.dto.CreateTransactionRequest;
import com.pkspendbook.dto.TransactionDto;
import com.pkspendbook.dto.UserProfileDto;
import com.pkspendbook.entity.PkspendbookCategory;
import com.pkspendbook.entity.PkspendbookTransaction;
import com.pkspendbook.entity.PkspendbookUser;
import com.pkspendbook.entity.TransactionSource;
import com.pkspendbook.entity.TransactionType;
import com.pkspendbook.repository.PkspendbookCategoryRepository;
import com.pkspendbook.repository.PkspendbookTransactionRepository;
import com.pkspendbook.repository.PkspendbookUserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {

    private final PkspendbookTransactionRepository transactionRepository;
    private final PkspendbookCategoryRepository categoryRepository;
    private final PkspendbookUserRepository userRepository;
    private final UserMapper userMapper;

    public TransactionService(
            PkspendbookTransactionRepository transactionRepository,
            PkspendbookCategoryRepository categoryRepository,
            PkspendbookUserRepository userRepository,
            UserMapper userMapper) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public List<TransactionDto> listForUser(Long userId) {
        return transactionRepository.findByUserIdOrderByTransactionDateDescIdDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public TransactionDto create(Long userId, CreateTransactionRequest request) {
        PkspendbookUser user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        TransactionType type = request.type() != null ? request.type() : TransactionType.EXPENSE;
        PkspendbookCategory category = resolveCategory(request.categoryName(), type);
        PkspendbookTransaction tx = new PkspendbookTransaction();
        tx.setUser(user);
        tx.setCategory(category);
        tx.setAmount(request.amount());
        tx.setType(type);
        tx.setSource(TransactionSource.WEB);
        tx.setTransactionDate(request.transactionDate() != null ? request.transactionDate() : LocalDate.now());
        tx.setNote(request.note());
        return toDto(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionDto createFromWhatsApp(
            PkspendbookUser user,
            WhatsAppMessageParser.ParsedMessage parsed,
            String messageSid,
            String rawBody) {
        if (messageSid != null && transactionRepository.existsByTwilioMessageSid(messageSid)) {
            return transactionRepository
                    .findByTwilioMessageSid(messageSid)
                    .map(this::toDto)
                    .orElseThrow();
        }
        PkspendbookCategory category = resolveCategory(parsed.categoryName(), parsed.type());
        PkspendbookTransaction tx = new PkspendbookTransaction();
        tx.setUser(user);
        tx.setCategory(category);
        tx.setAmount(parsed.amount());
        tx.setType(parsed.type());
        tx.setSource(TransactionSource.WHATSAPP);
        tx.setTransactionDate(LocalDate.now());
        tx.setNote(rawBody);
        tx.setTwilioMessageSid(messageSid);
        return toDto(transactionRepository.save(tx));
    }

    @Transactional
    public UserProfileDto linkWhatsapp(Long userId, String whatsappNumber) {
        String normalized = normalizeWhatsapp(whatsappNumber);
        userRepository
                .findByWhatsappNumber(normalized)
                .filter(existing -> !existing.getId().equals(userId))
                .ifPresent(u -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "WhatsApp number already linked to another pkspendbook user");
                });
        PkspendbookUser user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setWhatsappNumber(normalized);
        return userMapper.toDto(userRepository.save(user));
    }

    public static String normalizeWhatsapp(String number) {
        String trimmed = number.trim();
        if (!trimmed.startsWith("whatsapp:")) {
            if (trimmed.startsWith("+")) {
                return "whatsapp:" + trimmed;
            }
            return "whatsapp:+" + trimmed.replaceAll("\\D", "");
        }
        return trimmed;
    }

    private PkspendbookCategory resolveCategory(String name, TransactionType type) {
        return categoryRepository
                .findByNameIgnoreCaseAndType(name, type)
                .or(() -> categoryRepository.findByNameIgnoreCase(name))
                .orElseGet(() -> {
                    PkspendbookCategory c = new PkspendbookCategory();
                    c.setName(capitalize(name));
                    c.setType(type);
                    return categoryRepository.save(c);
                });
    }

    private String capitalize(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1).toLowerCase();
    }

    private TransactionDto toDto(PkspendbookTransaction tx) {
        return new TransactionDto(
                tx.getId(),
                tx.getCategory().getName(),
                tx.getAmount(),
                tx.getType(),
                tx.getSource(),
                tx.getTransactionDate(),
                tx.getNote());
    }
}
