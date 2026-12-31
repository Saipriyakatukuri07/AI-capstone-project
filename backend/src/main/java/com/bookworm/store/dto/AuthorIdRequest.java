package com.bookworm.store.dto;

import jakarta.validation.constraints.NotNull;

public record AuthorIdRequest(@NotNull Long authorId) {
}