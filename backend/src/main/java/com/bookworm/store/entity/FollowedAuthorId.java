package com.bookworm.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public record FollowedAuthorId(
        @Column(name = "user_id") Long userId,
        @Column(name = "author_id") Long authorId) implements Serializable {
}
