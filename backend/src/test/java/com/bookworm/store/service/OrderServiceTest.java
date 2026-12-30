package com.bookworm.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bookworm.store.config.AppProperties;
import com.bookworm.store.dto.CheckoutRequest;
import com.bookworm.store.dto.OrderDto;
import com.bookworm.store.entity.Address;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.Cart;
import com.bookworm.store.entity.DiscountType;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.mapper.UserMapper;
import com.bookworm.store.repository.AddressRepository;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.CartRepository;
import com.bookworm.store.repository.CouponRepository;
import com.bookworm.store.repository.OrderRepository;
import com.bookworm.store.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orders;
    @Mock
    CartRepository carts;
    @Mock
    AddressRepository addresses;
    @Mock
    BookRepository books;
    @Mock
    CouponRepository coupons;
    @Mock
    UserRepository users;
    @Mock
    GiftPointService giftPoints;
    @Mock
    OrderCancellationService cancellation;

    OrderService service;
    Book joy;
    Book path;
    Cart cart;

    @BeforeEach
    void setUp() {
        PricingService pricing = new PricingService(
                new AppProperties(new BigDecimal("0.12"), new BigDecimal("0.00")), TestData.clock());
        service = new OrderService(orders, carts, addresses, books, coupons, users, pricing, giftPoints, cancellation,
                new OrderMapper(new UserMapper()), TestData.clock());
        joy = TestData.book(1, "Joy of Minimalism", "149.00", 10, 3);
        path = TestData.book(2, "The Path to Success", "359.00", 10, 5);
        cart = new Cart();
        cart.setUserId(7L);
        cart.setCouponCode("SAVE100");
        TestData.cartItem(cart, joy, 1);
        TestData.cartItem(cart, path, 1);
    }

    private void stubHappyPath() {
        when(carts.findByUserId(7L)).thenReturn(Optional.of(cart));
        when(addresses.findByIdAndUserId(3L, 7L)).thenReturn(Optional.of(new Address()));
        when(books.findAllByIdForUpdate(List.of(1L, 2L))).thenReturn(List.of(joy, path));
        when(coupons.findByCodeIgnoreCase("SAVE100"))
                .thenReturn(Optional.of(TestData.coupon("SAVE100", DiscountType.FLAT, "100.00", "300.00")));
        when(orders.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void checkoutSnapshotsPricesSetsDeliveryDatesDecrementsStockAndEmptiesCart() {
        stubHappyPath();
        User user = TestData.user(7, 50);
        when(users.findByIdForUpdate(7L)).thenReturn(Optional.of(user));
        when(cancellation.isCancellable(any())).thenReturn(true);

        OrderDto order = service.checkout(7L, new CheckoutRequest(3L, 20));

        assertThat(order.status()).isEqualTo(OrderStatus.PLACED);
        assertThat(order.cancellable()).isTrue();
        assertThat(order.subtotal()).isEqualByComparingTo("508.00");
        assertThat(order.tax()).isEqualByComparingTo("60.96");
        assertThat(order.discount()).isEqualByComparingTo("100.00");
        assertThat(order.couponCode()).isEqualTo("SAVE100");
        assertThat(order.giftPointsUsed()).isEqualTo(20);
        assertThat(order.total()).isEqualByComparingTo("448.96");
        assertThat(order.items()).extracting(i -> i.deliveryDate())
                .containsExactly(TestData.TODAY.plusDays(3), TestData.TODAY.plusDays(5));
        assertThat(order.items()).extracting(i -> i.unitPrice())
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("149.00"), new BigDecimal("359.00"));
        assertThat(order.expectedDelivery()).isEqualTo(TestData.TODAY.plusDays(5));
        assertThat(joy.getStock()).isEqualTo(9);
        assertThat(path.getStock()).isEqualTo(9);
        assertThat(cart.getItems()).isEmpty();
        assertThat(cart.getCouponCode()).isNull();
        verify(giftPoints).validateRedemption(20, 50, new BigDecimal("468.96"));
        verify(giftPoints).adjust(user, null, -20, GiftPointType.REDEEMED);
    }

    @Test
    void emptyCartIsUnprocessable() {
        when(carts.findByUserId(7L)).thenReturn(Optional.of(new Cart()));

        assertThatThrownBy(() -> service.checkout(7L, new CheckoutRequest(3L, 0)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Cart is empty");
    }

    @Test
    void addressOfAnotherUserIsNotFound() {
        when(carts.findByUserId(7L)).thenReturn(Optional.of(cart));
        when(addresses.findByIdAndUserId(3L, 7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.checkout(7L, new CheckoutRequest(3L, 0)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void insufficientStockIsUnprocessableAndNothingChanges() {
        when(carts.findByUserId(7L)).thenReturn(Optional.of(cart));
        when(addresses.findByIdAndUserId(3L, 7L)).thenReturn(Optional.of(new Address()));
        path.setStock(0);
        when(books.findAllByIdForUpdate(List.of(1L, 2L))).thenReturn(List.of(joy, path));

        assertThatThrownBy(() -> service.checkout(7L, new CheckoutRequest(3L, 0)))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("The Path to Success");

        verify(orders, never()).saveAndFlush(any());
        assertThat(joy.getStock()).isEqualTo(10);
        assertThat(cart.getItems()).hasSize(2);
    }

@Test
    void giftPointsDefaultToZeroAndDoNotReduceTheTotal() {
        stubHappyPath();
        when(users.findByIdForUpdate(7L)).thenReturn(Optional.of(TestData.user(7, 50)));

        OrderDto order = service.checkout(7L, new CheckoutRequest(3L, null));

        assertThat(order.giftPointsUsed()).isZero();
        assertThat(order.total()).isEqualByComparingTo("468.96");
    }
}