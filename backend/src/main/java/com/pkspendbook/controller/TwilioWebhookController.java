package com.pkspendbook.controller;

import com.pkspendbook.service.TwilioWebhookService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/pkspendbook/twilio")
public class TwilioWebhookController {

    private final TwilioWebhookService twilioWebhookService;

    public TwilioWebhookController(TwilioWebhookService twilioWebhookService) {
        this.twilioWebhookService = twilioWebhookService;
    }

    @PostMapping(
            value = "/whatsapp",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_XML_VALUE)
    public String whatsapp(
            @RequestParam MultiValueMap<String, String> form,
            HttpServletRequest request) {
        Map<String, String> params = new LinkedHashMap<>();
        form.forEach((key, values) -> {
            if (!values.isEmpty()) {
                params.put(key, values.get(0));
            }
        });
        String signature = request.getHeader("X-Twilio-Signature");
        String requestUrl = request.getRequestURL().toString();
        return twilioWebhookService.handleIncoming(params, signature, requestUrl);
    }
}
