package com.bookworm.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bookworm.store.dto.OrderDto;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.Payment;
import com.bookworm.store.entity.PaymentStatus;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.ConflictException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.mapper.UserMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.OrderRepository;
import com.bookworm.store.repository.PaymentRepository;
import com.bookworm.store.repository.UserRepository;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCancellationServiceTest {

    @Mock
    OrderRepository orders;
    @Mock
    BookRepository books;
    @Mock
    PaymentRepository payments;
    @Mock
    UserRepository users;
    @Mock
    GiftPointService giftPoints;

    OrderCancellationService service;
    Book book;
    User user;

    @BeforeEach
    void setUp() {
        service = new OrderCancellationService(orders, books, payments, users, giftPoints,
                new OrderMapper(new UserMapper()), TestData.clock());
        book = TestData.book(10, "Joy of Minimalism", "149.00", 5, 3);
        book.setCopiesSold(100);
        user = TestData.user(7, 0);
    }

    private Order orderPlacedHoursAgo(OrderStatus status, long hours) {
        Order order = TestData.order(1, 7, status, TestData.NOW.minus(Duration.ofHours(hours)), book, 2, "298.00");
        order.setGiftPointsUsed(20);
        when(orders.findWithLockByIdAndUserId(1L, 7L)).thenReturn(Optional.of(order));
        return order;
    }

    private void stubCancelCollaborators() {
        when(books.findAllByIdForUpdate(List.of(10L))).thenReturn(List.of(book));
        when(users.findByIdForUpdate(7L)).thenReturn(Optional.of(user));
    }

    @Test
    void placedOrderIs47HoursOldCanBeCancelled_stockRestoredAndPointsReturned() {
        Order order = orderPlacedHoursAgo(OrderStatus.PLACED, 47);
        stubCancelCollaborators();

        OrderDto dto = service.cancel(7L, 1L);

        assertThat(dto.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(dto.cancellable()).isFalse();
        assertThat(order.getCancelledAt()).isEqualTo(TestData.NOW);
        assertThat(book.getStock()).isEqualTo(7);
        assertThat(book.getCopiesSold()).isEqualTo(100);
        verify(payments, never()).findByOrderId(any());
        verify(giftPoints).adjust(user, 1L, 20, GiftPointType.REFUNDED);
        verify(giftPoints).reverseEarned(user, 1L);
    }

    @Test
    void orderExactly48HoursOldCanStillBeCancelled() {
        orderPlacedHoursAgo(OrderStatus.PLACED, 48);
        stubCancelCollaborators();

        assertThat(service.cancel(7L, 1L).status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void orderOlderThan48HoursIsRejectedWith409AndNothingChanges() {
        Order order = orderPlacedHoursAgo(OrderStatus.PAID, 49);

        assertThatThrownBy(() -> service.cancel(7L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Orders can only be cancelled within 48 hours of placing them");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(book.getStock()).isEqualTo(5);
        verify(giftPoints, never()).adjust(any(), any(), eq(20), any());
    }

    @Test
    void alreadyCancelledShippedAndDeliveredOrdersAreRejected() {
        orderPlacedHoursAgo(OrderStatus.CANCELLED, 1);
        assertThatThrownBy(() -> service.cancel(7L, 1L)).isInstanceOf(ConflictException.class)
                .hasMessageContaining("already cancelled");

        orderPlacedHoursAgo(OrderStatus.SHIPPED, 1);
        assertThatThrownBy(() -> service.cancel(7L, 1L)).isInstanceOf(ConflictException.class)
                .hasMessageContaining("shipped or delivered");

        orderPlacedHoursAgo(OrderStatus.DELIVERED, 1);
        assertThatThrownBy(() -> service.cancel(7L, 1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void cancellingPaidOrderRefundsPaymentAndTakesBackCopiesSold() {
        orderPlacedHoursAgo(OrderStatus.PAID, 2);
        stubCancelCollaborators();
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.SUCCESS);
        when(payments.findByOrderId(1L)).thenReturn(Optional.of(payment));

        service.cancel(7L, 1L);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(book.getCopiesSold()).isEqualTo(98);
        assertThat(book.getStock()).isEqualTo(7);
    }

    @Test
    void unknownOrOtherUsersOrderIsNotFound() {
        when(orders.findWithLockByIdAndUserId(1L, 7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(7L, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancellableFlagFollowsStatusAndWindow() {
        assertThat(service.isCancellable(TestData.order(1, 7, OrderStatus.PLACED,
                TestData.NOW.minus(Duration.ofHours(47)), book, 1, "10.00"))).isTrue();
        assertThat(service.isCancellable(TestData.order(1, 7, OrderStatus.PAID,
                TestData.NOW.minus(Duration.ofHours(49)), book, 1, "10.00"))).isFalse();
        assertThat(service.isCancellable(TestData.order(1, 7, OrderStatus.SHIPPED,
                TestData.NOW.minus(Duration.ofHours(1)), book, 1, "10.00"))).isFalse();
    }
}