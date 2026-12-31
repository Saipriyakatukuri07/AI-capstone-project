package com.bookworm.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bookworm.store.entity.GiftPointTransaction;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.mapper.UserMapper;
import com.bookworm.store.repository.GiftPointTransactionRepository;
import com.bookworm.store.repository.UserRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GiftPointServiceTest {

    @Mock
    GiftPointTransactionRepository transactions;
    @Mock
    UserRepository users;

    GiftPointService service;

    @BeforeEach
    void setUp() {
        service = new GiftPointService(transactions, users, new OrderMapper(new UserMapper()), TestData.clock());
    }

    @Test
    void redemptionCannotExceedBalance() {
        assertThatThrownBy(() -> service.validateRedemption(51, 50, new BigDecimal("468.96")))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("balance");
        assertThatCode(() -> service.validateRedemption(50, 50, new BigDecimal("468.96"))).doesNotThrowAnyException();
    }

    @Test
    void redemptionCannotExceedFlooredPayableAmount() {
        assertThatThrownBy(() -> service.validateRedemption(469, 1000, new BigDecimal("468.96")))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("payable");
        assertThatCode(() -> service.validateRedemption(468, 1000, new BigDecimal("468.96"))).doesNotThrowAnyException();
        assertThatCode(() -> service.validateRedemption(0, 0, BigDecimal.ZERO)).doesNotThrowAnyException();
    }

    @Test
    void earnsOnePointPerHundredRupeesRoundedDown() {
        assertThat(service.pointsEarned(new BigDecimal("468.96"))).isEqualTo(4);
        assertThat(service.pointsEarned(new BigDecimal("99.99"))).isZero();
        assertThat(service.pointsEarned(new BigDecimal("100.00"))).isEqualTo(1);
    }

    @Test
    void adjustUpdatesBalanceAndRecordsTransaction_butSkipsZero() {
        User user = TestData.user(7, 10);

        service.adjust(user, 3L, -4, GiftPointType.REDEEMED);
        service.adjust(user, 3L, 0, GiftPointType.REDEEMED);

        assertThat(user.getGiftPoints()).isEqualTo(6);
        ArgumentCaptor<GiftPointTransaction> saved = ArgumentCaptor.forClass(GiftPointTransaction.class);
        verify(transactions).save(saved.capture());
        assertThat(saved.getValue().getPoints()).isEqualTo(-4);
        assertThat(saved.getValue().getType()).isEqualTo(GiftPointType.REDEEMED);
        assertThat(saved.getValue().getOrderId()).isEqualTo(3L);
    }

    @Test
    void reversalOfEarnedPointsIsCappedAtCurrentBalance() {
        User user = TestData.user(7, 2);
        when(transactions.sumPointsByOrderAndType(3L, GiftPointType.EARNED)).thenReturn(4L);

        service.reverseEarned(user, 3L);

        assertThat(user.getGiftPoints()).isZero();
        ArgumentCaptor<GiftPointTransaction> saved = ArgumentCaptor.forClass(GiftPointTransaction.class);
        verify(transactions).save(saved.capture());
        assertThat(saved.getValue().getPoints()).isEqualTo(-2);
        assertThat(saved.getValue().getType()).isEqualTo(GiftPointType.REFUNDED);
    }

    @Test
    void noReversalTransactionWhenNothingWasEarnedOrBalanceIsEmpty() {
        when(transactions.sumPointsByOrderAndType(3L, GiftPointType.EARNED)).thenReturn(0L, 4L);

        service.reverseEarned(TestData.user(7, 10), 3L);
        service.reverseEarned(TestData.user(7, 0), 3L);

        verify(transactions, never()).save(any());
    }
}