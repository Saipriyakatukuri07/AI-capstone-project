package com.bookworm.store.dto;

import java.math.BigDecimal;

public record CartItemDto(BookDto book, int quantity, BigDecimal lineTotal) {
}