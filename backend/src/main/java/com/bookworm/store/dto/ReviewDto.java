package com.bookworm.store.dto;

import java.time.Instant;

public record ReviewDto(Long id, Long bookId, String reviewer, int rating, String comment, Instant createdAt) {
}