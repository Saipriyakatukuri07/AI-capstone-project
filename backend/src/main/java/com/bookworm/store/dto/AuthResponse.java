package com.bookworm.store.dto;

public record AuthResponse(String token, long expiresInSeconds, UserDto user) {
}