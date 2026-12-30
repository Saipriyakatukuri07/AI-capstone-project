package com.bookworm.store.dto;

import com.bookworm.store.entity.PaymentMethod;
import com.bookworm.store.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentDto(Long id, Long orderId, PaymentMethod method, PaymentStatus status, BigDecimal amount,
        String cardLast4, String transactionRef, Instant createdAt) {
}