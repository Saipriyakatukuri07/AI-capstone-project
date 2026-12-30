package com.bookworm.store.dto;

import com.bookworm.store.entity.GiftPointType;
import java.time.Instant;

public record GiftPointTransactionDto(Long id, int points, GiftPointType type, Long orderId, Instant createdAt) {
}