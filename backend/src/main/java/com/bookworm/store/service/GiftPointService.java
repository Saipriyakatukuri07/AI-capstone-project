package com.bookworm.store.service;

import com.bookworm.store.dto.GiftPointsDto;
import com.bookworm.store.entity.GiftPointTransaction;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.repository.GiftPointTransactionRepository;
import com.bookworm.store.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gift point balance, history and the rules for redeeming, earning and reversing points. 1 point = INR 1. */
@Service
@Transactional
public class GiftPointService {

    private final GiftPointTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final Clock clock;

    public GiftPointService(GiftPointTransactionRepository transactionRepository, UserRepository userRepository,
            OrderMapper orderMapper, Clock clock) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.orderMapper = orderMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public GiftPointsDto get(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        return new GiftPointsDto(user.getGiftPoints(),
                transactionRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                        .map(orderMapper::toGiftPointTransaction).toList());
    }

    /** Points redeemed must not exceed the balance or the (whole-rupee) amount payable after the coupon. */
    public void validateRedemption(int requested, int balance, BigDecimal payable) {
        if (requested > balance) {
            throw new BusinessRuleException("Gift points exceed your balance of " + balance);
        }
        BigDecimal maxByTotal = payable.setScale(0, RoundingMode.FLOOR);
        if (BigDecimal.valueOf(requested).compareTo(maxByTotal) > 0) {
            throw new BusinessRuleException("Gift points cannot exceed the payable amount of " + maxByTotal);
        }
    }

    public int pointsEarned(BigDecimal paidTotal) {
        return paidTotal.divide(BigDecimal.valueOf(100), 0, RoundingMode.FLOOR).intValue();
    }

    /** Applies points (positive or negative) to the balance and records the transaction; zero is skipped. */
    public void adjust(User user, Long orderId, int points, GiftPointType type) {
        if (points == 0) {
            return;
        }
        user.setGiftPoints(user.getGiftPoints() + points);
        transactionRepository.save(new GiftPointTransaction(user.getId(), orderId, points, type, clock.instant()));
    }

    /** On cancellation takes back the points earned for the order, but never more than the current balance. */
    public void reverseEarned(User user, Long orderId) {
        long earned = transactionRepository.sumPointsByOrderAndType(orderId, GiftPointType.EARNED);
        int reversal = (int) Math.min(earned, user.getGiftPoints());
        adjust(user, orderId, -reversal, GiftPointType.REFUNDED);
    }
}