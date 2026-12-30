package com.bookworm.store.service;

import com.bookworm.store.config.AppProperties;
import com.bookworm.store.dto.PriceSummary;
import com.bookworm.store.entity.CartItem;
import com.bookworm.store.entity.Coupon;
import com.bookworm.store.entity.DiscountType;
import com.bookworm.store.exception.BusinessRuleException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import org.springframework.stereotype.Service;

/** Cart totals: subtotal, coupon discount, tax (on the pre-discount subtotal), delivery and total. */
@Service
public class PricingService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final AppProperties properties;
    private final Clock clock;

    public PricingService(AppProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public PriceSummary summarize(Collection<CartItem> items, Coupon coupon) {
        int itemCount = items.stream().mapToInt(CartItem::getQuantity).sum();
        BigDecimal subtotal = subtotal(items);
        boolean applies = coupon != null && isApplicable(coupon, subtotal);
        BigDecimal discount = applies ? discount(coupon, subtotal) : money(BigDecimal.ZERO);
        BigDecimal tax = money(subtotal.multiply(properties.taxRate()));
        BigDecimal delivery = money(properties.deliveryCharge());
        BigDecimal total = money(subtotal.add(tax).add(delivery).subtract(discount).max(BigDecimal.ZERO));
        return new PriceSummary(itemCount, subtotal, tax, delivery, applies ? coupon.getCode() : null, discount, total);
    }

    public BigDecimal subtotal(Collection<CartItem> items) {
        return money(items.stream()
                .map(i -> i.getBook().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /** True when the coupon is active, not expired and the subtotal reaches its minimum order amount. */
    public boolean isApplicable(Coupon coupon, BigDecimal subtotal) {
        return rejection(coupon, subtotal) == null;
    }

    public void requireApplicable(Coupon coupon, BigDecimal subtotal) {
        String reason = rejection(coupon, subtotal);
        if (reason != null) {
            throw new BusinessRuleException(reason);
        }
    }

    private String rejection(Coupon coupon, BigDecimal subtotal) {
        if (!coupon.isActive()) {
            return "Coupon is not active";
        }
        LocalDate today = LocalDate.now(clock);
        if (coupon.getExpiresOn() != null && today.isAfter(coupon.getExpiresOn())) {
            return "Coupon has expired";
        }
        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            return "Coupon requires a minimum order of " + money(coupon.getMinOrderAmount());
        }
        return null;
    }

    private BigDecimal discount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal raw = coupon.getDiscountType() == DiscountType.FLAT
                ? coupon.getDiscountValue()
                : subtotal.multiply(coupon.getDiscountValue()).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return money(raw.min(subtotal));
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}