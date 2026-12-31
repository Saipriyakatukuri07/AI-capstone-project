package com.bookworm.store.dto;

import com.bookworm.store.entity.BookFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BookDto(Long id, String title, String description, Long authorId, String authorName,
        BookFormat format, String language, BigDecimal price, String coverImageUrl, List<String> categories,
        double rating, LocalDate deliveryDate) {
}