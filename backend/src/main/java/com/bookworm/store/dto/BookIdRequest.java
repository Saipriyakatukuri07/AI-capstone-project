package com.bookworm.store.dto;

import jakarta.validation.constraints.NotNull;

public record BookIdRequest(@NotNull Long bookId) {
}