package com.bookworm.store.service;

import static com.bookworm.store.service.TestData.book;
import static com.bookworm.store.service.TestData.cartItem;
import static com.bookworm.store.service.TestData.coupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bookworm.store.config.AppProperties;
import com.bookworm.store.dto.PriceSummary;
import com.bookworm.store.entity.Cart;
import com.bookworm.store.entity.CartItem;
import com.bookworm.store.entity.Coupon;
import com.bookworm.store.entity.DiscountType;
import com.bookworm.store.exception.BusinessRuleException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingServiceTest {

    private final PricingService pricing = pricing("0.12", "0.00");

    private static PricingService pricing(String taxRate, String delivery) {
        return new PricingService(new AppProperties(new BigDecimal(taxRate), new BigDecimal(delivery)),
                TestData.clock());
    }

    private static List<CartItem> wireframeCart() {
        Cart cart = new Cart();
        cartItem(cart, book(1, "Joy of Minimalism", "149.00", 10, 3), 1);
        cartItem(cart, book(2, "The Path to Success", "359.00", 10, 3), 1);
        return cart.getItems();
    }

    @Test
    void flatCouponExample_508PlusTaxMinus100Is468_96() {
        PriceSummary s = pricing.summarize(wireframeCart(), coupon("SAVE100", DiscountType.FLAT, "100.00", "300.00"));

        assertThat(s.itemCount()).isEqualTo(2);
        assertThat(s.subtotal()).isEqualByComparingTo("508.00");
        assertThat(s.tax()).isEqualByComparingTo("60.96");
        assertThat(s.deliveryCharge()).isEqualByComparingTo("0.00");
        assertThat(s.couponCode()).isEqualTo("SAVE100");
        assertThat(s.discount()).isEqualByComparingTo("100.00");
        assertThat(s.total()).isEqualByComparingTo("468.96");
        assertThat(s.total().scale()).isEqualTo(2);
    }

    @Test
    void percentCouponDiscountIsAppliedToSubtotalAndTaxIsComputedBeforeDiscount() {
        PriceSummary s = pricing.summarize(wireframeCart(), coupon("BOOK10", DiscountType.PERCENT, "10.00", "0.00"));

        assertThat(s.discount()).isEqualByComparingTo("50.80");
        assertThat(s.tax()).isEqualByComparingTo("60.96");
        assertThat(s.total()).isEqualByComparingTo("518.16");
    }

    @Test
    void percentDiscountRoundsHalfUp() {
        Cart cart = new Cart();
        cartItem(cart, book(1, "Odd price", "99.99", 10, 3), 1);

        PriceSummary s = pricing.summarize(cart.getItems(), coupon("BOOK10", DiscountType.PERCENT, "10.00", "0"));

        assertThat(s.discount()).isEqualByComparingTo("10.00");
    }

    @Test
    void couponBelowMinimumOrderIsIgnored() {
        Cart cart = new Cart();
        cartItem(cart, book(1, "Joy of Minimalism", "149.00", 10, 3), 1);

        PriceSummary s = pricing.summarize(cart.getItems(), coupon("SAVE100", DiscountType.FLAT, "100.00", "300.00"));

        assertThat(s.couponCode()).isNull();
        assertThat(s.discount()).isEqualByComparingTo("0.00");
        assertThat(s.total()).isEqualByComparingTo("166.88");
    }

    @Test
    void expiredOrInactiveCouponIsIgnored() {
        Coupon expired = coupon("OLD", DiscountType.FLAT, "100.00", "0");
        expired.setExpiresOn(LocalDate.of(2026, 7, 17));
        Coupon inactive = coupon("OFF", DiscountType.FLAT, "100.00", "0");
        inactive.setActive(false);

        assertThat(pricing.summarize(wireframeCart(), expired).discount()).isEqualByComparingTo("0.00");
        assertThat(pricing.summarize(wireframeCart(), inactive).couponCode()).isNull();
    }

    @Test
    void couponExpiringTodayIsStillValid() {
        Coupon today = coupon("TODAY", DiscountType.FLAT, "100.00", "0");
        today.setExpiresOn(TestData.TODAY);

        assertThat(pricing.summarize(wireframeCart(), today).discount()).isEqualByComparingTo("100.00");
    }

    @Test
    void totalIsNeverNegative() {
        Cart cart = new Cart();
        cartItem(cart, book(1, "Cheap", "50.00", 10, 3), 1);

        PriceSummary s = pricing("0.00", "0.00")
                .summarize(cart.getItems(), coupon("HUGE", DiscountType.FLAT, "500.00", "0"));

        assertThat(s.discount()).isEqualByComparingTo("50.00");
        assertThat(s.total()).isEqualByComparingTo("0.00");
        assertThat(s.total().signum()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void deliveryChargeIsAddedAndEmptyCartTotalsZero() {
        PriceSummary s = pricing("0.12", "40.00").summarize(List.of(), null);

        assertThat(s.itemCount()).isZero();
        assertThat(s.subtotal()).isEqualByComparingTo("0.00");
        assertThat(s.deliveryCharge()).isEqualByComparingTo("40.00");
        assertThat(s.total()).isEqualByComparingTo("40.00");
    }

    @Test
    void requireApplicableExplainsWhyACouponIsRejected() {
        Coupon c = coupon("SAVE100", DiscountType.FLAT, "100.00", "300.00");

        assertThatThrownBy(() -> pricing.requireApplicable(c, new BigDecimal("149.00")))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("minimum order of 300.00");
        pricing.requireApplicable(c, new BigDecimal("300.00"));
    }
}