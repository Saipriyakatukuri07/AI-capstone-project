package com.bookworm.store.service;

import com.bookworm.store.entity.Address;
import com.bookworm.store.entity.Author;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.Cart;
import com.bookworm.store.entity.CartItem;
import com.bookworm.store.entity.Coupon;
import com.bookworm.store.entity.DiscountType;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderItem;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.User;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Small builders shared by the service unit tests. */
final class TestData {

    static final Instant NOW = Instant.parse("2026-07-18T10:00:00Z");
    static final LocalDate TODAY = LocalDate.of(2026, 7, 18);

    private TestData() {
    }

    static Clock clock() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }

    static Book book(long id, String title, String price, int stock, int deliveryDays) {
        Author author = new Author();
        author.setId(1L);
        author.setName("Daniel Reed");
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPrice(new BigDecimal(price));
        book.setStock(stock);
        book.setDeliveryDays(deliveryDays);
        return book;
    }

    static CartItem cartItem(Cart cart, Book book, int quantity) {
        CartItem item = new CartItem(cart, book, quantity);
        cart.getItems().add(item);
        return item;
    }

    static Coupon coupon(String code, DiscountType type, String value, String minOrder) {
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(new BigDecimal(value));
        coupon.setMinOrderAmount(new BigDecimal(minOrder));
        coupon.setActive(true);
        return coupon;
    }

    static User user(long id, int giftPoints) {
        User user = new User();
        user.setId(id);
        user.setEmail("asha@example.com");
        user.setFirstName("Asha");
        user.setLastName("Rao");
        user.setGiftPoints(giftPoints);
        return user;
    }

    static Order order(long id, long userId, OrderStatus status, Instant createdAt, Book book, int quantity,
            String total) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(userId);
        order.setStatus(status);
        order.setCreatedAt(createdAt);
        order.setAddress(new Address());
        order.setSubtotal(new BigDecimal(total));
        order.setTax(BigDecimal.ZERO);
        order.setDeliveryCharge(BigDecimal.ZERO);
        order.setDiscount(BigDecimal.ZERO);
        order.setTotal(new BigDecimal(total));
        order.setExpectedDelivery(TODAY);
        order.getItems().add(new OrderItem(order, book, quantity, book.getPrice(), TODAY));
        return order;
    }
}