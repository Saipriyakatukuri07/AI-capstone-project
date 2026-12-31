package com.bookworm.store.dto;

import java.math.BigDecimal;

public record PriceSummary(int itemCount, BigDecimal subtotal, BigDecimal tax, BigDecimal deliveryCharge,
        String couponCode, BigDecimal discount, BigDecimal total) {
}