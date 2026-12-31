package com.bookworm.store.dto;

import java.util.List;

public record CartDto(List<CartItemDto> items, PriceSummary summary) {
}