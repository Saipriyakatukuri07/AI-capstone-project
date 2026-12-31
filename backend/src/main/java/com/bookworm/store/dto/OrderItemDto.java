package com.bookworm.store.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderItemDto(Long bookId, String title, String authorName, String coverImageUrl, int quantity,
        BigDecimal unitPrice, LocalDate deliveryDate) {
}