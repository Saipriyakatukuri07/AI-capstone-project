package com.bookworm.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "wishlist_items")
public class WishlistItem {

    @EmbeddedId
    private WishlistItemId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", insertable = false, updatable = false)
    private Book book;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    public WishlistItem() {
    }

    public WishlistItem(Long userId, Long bookId, Instant addedAt) {
        this.id = new WishlistItemId(userId, bookId);
        this.addedAt = addedAt;
    }

    public WishlistItemId getId() { return id; }
    public Book getBook() { return book; }
    public Instant getAddedAt() { return addedAt; }
}
