package com.pkspendbook.dto;

public record UserProfileDto(
        Long id,
        String email,
        String name,
        String pictureUrl,
        String whatsappNumber) {
}
