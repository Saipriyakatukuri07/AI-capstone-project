package com.bookworm.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bookworm.store.dto.PaymentDto;
import com.bookworm.store.dto.PaymentRequest;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.Payment;
import com.bookworm.store.entity.PaymentMethod;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.BadRequestException;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.exception.ConflictException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.mapper.UserMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.OrderRepository;
import com.bookworm.store.repository.PaymentRepository;
import com.bookworm.store.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    OrderRepository orders;
    @Mock
    PaymentRepository payments;
    @Mock
    BookRepository books;
    @Mock
    UserRepository users;
    @Mock
    GiftPointService giftPoints;

    PaymentService service;
    Book book;
    Order order;

    @BeforeEach
    void setUp() {
        service = new PaymentService(orders, payments, books, users, giftPoints, new OrderMapper(new UserMapper()),
                TestData.clock());
        book = TestData.book(10, "Joy of Minimalism", "149.00", 5, 3);
        book.setCopiesSold(100);
        order = TestData.order(1, 7, OrderStatus.PLACED, TestData.NOW, book, 3, "468.96");
    }

    private void stubOrder() {
        when(orders.findWithLockByIdAndUserId(1L, 7L)).thenReturn(Optional.of(order));
    }

    private static PaymentRequest card(String number, String expiry) {
        return new PaymentRequest(1L, PaymentMethod.CREDIT_CARD, number, "Asha Rao", "123", expiry, null);
    }

    @Test
    void cardEndingIn0000IsDeclinedAndNothingIsPersisted() {
        stubOrder();

        assertThatThrownBy(() -> service.pay(7L, card("4111111111110000", "12/2030")))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Payment declined");

        verify(payments, never()).saveAndFlush(any());
        verify(payments, never()).save(any());
        verify(giftPoints, never()).adjust(any(), any(), org.mockito.ArgumentMatchers.anyInt(), any());
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PLACED);
        assertThat(book.getCopiesSold()).isEqualTo(100);
    }

    @Test
    void successfulCardPaymentMarksOrderPaidStoresOnlyLast4AndEarnsPoints() {
        stubOrder();
        when(payments.saveAndFlush(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
        when(books.findAllByIdForUpdate(List.of(10L))).thenReturn(List.of(book));
        User user = TestData.user(7, 0);
        when(users.findByIdForUpdate(7L)).thenReturn(Optional.of(user));
        when(giftPoints.pointsEarned(order.getTotal())).thenReturn(4);

        PaymentDto dto = service.pay(7L, card("4111111111111111", "12/2030"));

        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(payments).saveAndFlush(saved.capture());
        Payment payment = saved.getValue();
        assertThat(payment.getCardLast4()).isEqualTo("1111");
        assertThat(payment.getNameOnCard()).isEqualTo("Asha Rao");
        assertThat(payment.getAmount()).isEqualByComparingTo("468.96");
        assertThat(payment.getTransactionRef()).matches("TXN-[0-9A-F]{12}");
        assertThat(dto.cardLast4()).isEqualTo("1111");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(book.getCopiesSold()).isEqualTo(103);
        verify(giftPoints).adjust(user, 1L, 4, GiftPointType.EARNED);
    }

    @Test
    void walletPaymentNeedsNoCardFieldsAndStoresNoCardData() {
        stubOrder();
        when(payments.saveAndFlush(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
        when(books.findAllByIdForUpdate(List.of(10L))).thenReturn(List.of(book));
        when(giftPoints.pointsEarned(order.getTotal())).thenReturn(0);

        PaymentDto dto = service.pay(7L, new PaymentRequest(1L, PaymentMethod.WALLET, null, null, null, null, null));

        assertThat(dto.cardLast4()).isNull();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(giftPoints, never()).adjust(any(), any(), org.mockito.ArgumentMatchers.anyInt(), any());
    }

    @Test
    void cardPaymentWithoutCardFieldsIsBadRequestListingEveryMissingField() {
        assertThatThrownBy(() -> service.pay(7L,
                new PaymentRequest(1L, PaymentMethod.DEBIT_CARD, null, null, null, null, null)))
                .isInstanceOfSatisfying(BadRequestException.class, e -> assertThat(e.getErrors())
                        .extracting(BadRequestException.FieldProblem::field)
                        .containsExactly("cardNumber", "nameOnCard", "cvv", "expiry"));
    }

    @Test
    void upiRequiresAnIdContainingAtSign() {
        assertThatThrownBy(() -> service.pay(7L,
                new PaymentRequest(1L, PaymentMethod.UPI, null, null, null, null, "asha-upi")))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.pay(7L,
                new PaymentRequest(1L, PaymentMethod.UPI, null, null, null, null, null)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void expiredCardIsUnprocessable() {
        stubOrder();

        assertThatThrownBy(() -> service.pay(7L, card("4111111111111111", "06/2026")))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Card has expired");
        verify(payments, never()).saveAndFlush(any());
    }

    @Test
    void orderThatIsNotPlacedCannotBePaid() {
        order.setStatus(OrderStatus.PAID);
        stubOrder();

        assertThatThrownBy(() -> service.pay(7L, card("4111111111111111", "12/2030")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void unknownOrderIsNotFound() {
        when(orders.findWithLockByIdAndUserId(1L, 7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.pay(7L, card("4111111111111111", "12/2030")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void paymentOfAnotherUsersOrderIsNotFound() {
        when(orders.findByIdAndUserId(1L, 8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByOrder(8L, 1L)).isInstanceOf(NotFoundException.class);
        verify(payments, never()).findByOrderId(any());
    }
}