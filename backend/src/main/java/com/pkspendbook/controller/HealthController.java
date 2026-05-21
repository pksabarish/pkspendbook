package com.pkspendbook.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/pkspendbook/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "app", "pkspendbook");
    }
}
