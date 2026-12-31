package com.bookworm.store.dto;

import com.bookworm.store.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record OrderDto(Long id, OrderStatus status, List<OrderItemDto> items, BigDecimal subtotal, BigDecimal tax,
        BigDecimal deliveryCharge, String couponCode, BigDecimal discount, int giftPointsUsed, BigDecimal total,
        LocalDate expectedDelivery, Instant createdAt, Instant cancelledAt, boolean cancellable,
        AddressDto address) {
}