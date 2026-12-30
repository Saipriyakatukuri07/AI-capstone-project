package com.bookworm.store.dto;

import com.bookworm.store.entity.Role;
import java.time.Instant;

public record UserDto(Long id, String email, String firstName, String lastName, String phone, Role role,
        int giftPoints, Instant createdAt) {
}