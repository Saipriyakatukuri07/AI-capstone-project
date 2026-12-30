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
@Table(name = "followed_authors")
public class FollowedAuthor {

    @EmbeddedId
    private FollowedAuthorId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", insertable = false, updatable = false)
    private Author author;

    @Column(name = "followed_at", nullable = false)
    private Instant followedAt;

    public FollowedAuthor() {
    }

    public FollowedAuthor(Long userId, Long authorId, Instant followedAt) {
        this.id = new FollowedAuthorId(userId, authorId);
        this.followedAt = followedAt;
    }

    public FollowedAuthorId getId() { return id; }
    public Author getAuthor() { return author; }
    public Instant getFollowedAt() { return followedAt; }
}
