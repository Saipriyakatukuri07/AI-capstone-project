package com.bookworm.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gift_point_transactions")
public class GiftPointTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(nullable = false)
    private int points;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private GiftPointType type;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public GiftPointTransaction() {
    }

    public GiftPointTransaction(Long userId, Long orderId, int points, GiftPointType type, Instant createdAt) {
        this.userId = userId;
        this.orderId = orderId;
        this.points = points;
        this.type = type;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getOrderId() { return orderId; }
    public int getPoints() { return points; }
    public GiftPointType getType() { return type; }
    public Instant getCreatedAt() { return createdAt; }
}
