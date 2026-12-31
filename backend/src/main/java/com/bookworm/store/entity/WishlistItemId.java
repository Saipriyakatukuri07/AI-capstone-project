package com.bookworm.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public record WishlistItemId(
        @Column(name = "user_id") Long userId,
        @Column(name = "book_id") Long bookId) implements Serializable {
}
