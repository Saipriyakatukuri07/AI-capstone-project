package com.bookworm.store.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(@NotNull Long bookId, @NotNull @Min(1) @Max(20) Integer quantity) {
}