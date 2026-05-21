package com.pkspendbook.service;

import com.pkspendbook.config.PkspendbookProperties;
import com.pkspendbook.entity.PkspendbookUser;
import com.pkspendbook.repository.PkspendbookUserRepository;
import com.twilio.security.RequestValidator;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TwilioWebhookService {

    private final PkspendbookProperties properties;
    private final PkspendbookUserRepository userRepository;
    private final WhatsAppMessageParser messageParser;
    private final TransactionService transactionService;

    public TwilioWebhookService(
            PkspendbookProperties properties,
            PkspendbookUserRepository userRepository,
            WhatsAppMessageParser messageParser,
            TransactionService transactionService) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.messageParser = messageParser;
        this.transactionService = transactionService;
    }

    public String handleIncoming(
            Map<String, String> params, String signature, String requestUrl) {
        validateSignature(params, signature, requestUrl);

        String from = params.get("From");
        String body = params.get("Body");
        String messageSid = params.get("MessageSid");

        String normalizedFrom = TransactionService.normalizeWhatsapp(from);
        PkspendbookUser user = userRepository
                .findByWhatsappNumber(normalizedFrom)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "WhatsApp not linked. Sign in to pkspendbook and link your number."));

        try {
            WhatsAppMessageParser.ParsedMessage parsed = messageParser.parse(body);
            transactionService.createFromWhatsApp(user, parsed, messageSid, body);
            return twimlReply("pkspendbook: Saved " + parsed.categoryName() + " ₹" + parsed.amount());
        } catch (IllegalArgumentException ex) {
            return twimlReply("pkspendbook: " + ex.getMessage());
        }
    }

    private void validateSignature(Map<String, String> params, String signature, String requestUrl) {
        String authToken = properties.getTwilio().getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            return;
        }
        if (signature == null || signature.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing Twilio signature");
        }
        RequestValidator validator = new RequestValidator(authToken);
        if (!validator.validate(requestUrl, params, signature)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid Twilio signature");
        }
    }

    private String twimlReply(String message) {
        String escaped = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Response><Message>%s</Message></Response>
                """
                .formatted(escaped);
    }
}
