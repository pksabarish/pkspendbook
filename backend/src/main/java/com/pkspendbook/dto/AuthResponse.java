package com.pkspendbook.dto;

public record AuthResponse(String token, UserProfileDto user) {
}
