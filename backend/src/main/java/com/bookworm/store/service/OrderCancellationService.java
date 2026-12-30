package com.bookworm.store.service;

import com.bookworm.store.dto.OrderDto;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderItem;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.PaymentStatus;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.ConflictException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.OrderRepository;
import com.bookworm.store.repository.PaymentRepository;
import com.bookworm.store.repository.UserRepository;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The 48 hour cancellation rule and everything a cancellation reverses. */
@Service
@Transactional
public class OrderCancellationService {

    static final Duration CANCELLATION_WINDOW = Duration.ofHours(48);
    static final String WINDOW_MESSAGE = "Orders can only be cancelled within 48 hours of placing them";

    private static final Logger log = LoggerFactory.getLogger(OrderCancellationService.class);

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final GiftPointService giftPointService;
    private final OrderMapper orderMapper;
    private final Clock clock;

    public OrderCancellationService(OrderRepository orderRepository, BookRepository bookRepository,
            PaymentRepository paymentRepository, UserRepository userRepository, GiftPointService giftPointService,
            OrderMapper orderMapper, Clock clock) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.giftPointService = giftPointService;
        this.orderMapper = orderMapper;
        this.clock = clock;
    }

    /** True while the order is PLACED or PAID and not older than 48 hours. */
    public boolean isCancellable(Order order) {
        return blocker(order) == null;
    }

    public OrderDto cancel(Long userId, Long orderId) {
        Order order = orderRepository.findWithLockByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        String blocker = blocker(order);
        if (blocker != null) {
            throw new ConflictException(blocker);
        }
        boolean paid = order.getStatus() == OrderStatus.PAID;

        List<Long> bookIds = order.getItems().stream().map(i -> i.getBook().getId()).sorted().toList();
        Map<Long, Book> books = bookRepository.findAllByIdForUpdate(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));
        for (OrderItem item : order.getItems()) {
            Book book = books.get(item.getBook().getId());
            book.setStock(book.getStock() + item.getQuantity());
            if (paid) {
                book.setCopiesSold(Math.max(0, book.getCopiesSold() - item.getQuantity()));
            }
        }
        if (paid) {
            paymentRepository.findByOrderId(orderId).ifPresent(p -> p.setStatus(PaymentStatus.REFUNDED));
        }

        User user = userRepository.findByIdForUpdate(userId).orElseThrow(() -> new NotFoundException("User not found"));
        giftPointService.adjust(user, orderId, order.getGiftPointsUsed(), GiftPointType.REFUNDED);
        giftPointService.reverseEarned(user, orderId);

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(clock.instant());
        log.info("Order {} cancelled by user {}", orderId, userId);
        return orderMapper.toOrder(order, false);
    }

    private String blocker(Order order) {
        return switch (order.getStatus()) {
            case CANCELLED -> "Order is already cancelled";
            case SHIPPED, DELIVERED -> "Orders that have been shipped or delivered cannot be cancelled";
            case PLACED, PAID -> clock.instant().isAfter(order.getCreatedAt().plus(CANCELLATION_WINDOW))
                    ? WINDOW_MESSAGE : null;
        };
    }
}