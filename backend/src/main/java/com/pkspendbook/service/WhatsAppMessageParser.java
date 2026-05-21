package com.pkspendbook.service;

import com.pkspendbook.entity.TransactionType;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class WhatsAppMessageParser {

    private static final Pattern MESSAGE_PATTERN =
            Pattern.compile("^\\s*(.+?)\\s*-\\s*(\\d+(?:\\.\\d{1,2})?)\\s*$", Pattern.CASE_INSENSITIVE);

    public ParsedMessage parse(String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Empty message. Use format: Food - 150");
        }
        Matcher matcher = MESSAGE_PATTERN.matcher(body.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid format. Use: Category - amount (e.g. Food - 150)");
        }
        String categoryName = matcher.group(1).trim();
        BigDecimal amount = new BigDecimal(matcher.group(2));
        TransactionType type = categoryName.equalsIgnoreCase("investment")
                        || categoryName.equalsIgnoreCase("investments")
                ? TransactionType.INVESTMENT
                : TransactionType.EXPENSE;
        if (type == TransactionType.INVESTMENT) {
            categoryName = "Investment";
        }
        return new ParsedMessage(categoryName, amount, type);
    }

    public record ParsedMessage(String categoryName, BigDecimal amount, TransactionType type) {}
}
