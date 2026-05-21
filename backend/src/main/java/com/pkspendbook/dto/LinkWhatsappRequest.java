package com.pkspendbook.dto;

import jakarta.validation.constraints.NotBlank;

public record LinkWhatsappRequest(@NotBlank String whatsappNumber) {
}
