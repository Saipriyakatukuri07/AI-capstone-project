package com.bookworm.store.service;

import com.bookworm.store.dto.PaymentDto;
import com.bookworm.store.dto.PaymentRequest;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderItem;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.Payment;
import com.bookworm.store.entity.PaymentMethod;
import com.bookworm.store.entity.PaymentStatus;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.BadRequestException;
import com.bookworm.store.exception.BadRequestException.FieldProblem;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.exception.ConflictException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.OrderRepository;
import com.bookworm.store.repository.PaymentRepository;
import com.bookworm.store.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Simulated payment gateway. Card number, CVV and expiry are validated and then discarded. */
@Service
@Transactional
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter.ofPattern("MM/yyyy");

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final GiftPointService giftPointService;
    private final OrderMapper orderMapper;
    private final Clock clock;

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository,
            BookRepository bookRepository, UserRepository userRepository, GiftPointService giftPointService,
            OrderMapper orderMapper, Clock clock) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.giftPointService = giftPointService;
        this.orderMapper = orderMapper;
        this.clock = clock;
    }

    public PaymentDto pay(Long userId, PaymentRequest request) {
        validateMethodFields(request);
        Order order = orderRepository.findWithLockByIdAndUserId(request.orderId(), userId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new ConflictException("Order is not awaiting payment");
        }
        boolean card = isCard(request.method());
        if (card) {
            requireNotExpired(request.expiry());
            if (request.cardNumber().endsWith("0000")) {
                throw new BusinessRuleException("Payment declined");
            }
        }

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setMethod(request.method());
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setAmount(order.getTotal());
        payment.setCardLast4(card ? request.cardNumber().substring(request.cardNumber().length() - 4) : null);
        payment.setNameOnCard(card ? request.nameOnCard() : null);
        payment.setTransactionRef("TXN-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 12).toUpperCase(Locale.ROOT));
        payment.setCreatedAt(clock.instant());
        paymentRepository.saveAndFlush(payment);

        order.setStatus(OrderStatus.PAID);
        creditCopiesSold(order);
        int earned = giftPointService.pointsEarned(order.getTotal());
        if (earned > 0) {
            User user = userRepository.findByIdForUpdate(userId).orElseThrow(() -> new NotFoundException("User not found"));
            giftPointService.adjust(user, order.getId(), earned, GiftPointType.EARNED);
        }
        log.info("Order {} paid via {}", order.getId(), request.method());
        return orderMapper.toPayment(payment);
    }

    @Transactional(readOnly = true)
    public PaymentDto getByOrder(Long userId, Long orderId) {
        orderRepository.findByIdAndUserId(orderId, userId).orElseThrow(() -> new NotFoundException("Order not found"));
        return paymentRepository.findByOrderId(orderId).map(orderMapper::toPayment)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }

    private void creditCopiesSold(Order order) {
        List<Long> bookIds = order.getItems().stream().map(i -> i.getBook().getId()).sorted().toList();
        Map<Long, Book> books = bookRepository.findAllByIdForUpdate(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));
        for (OrderItem item : order.getItems()) {
            Book book = books.get(item.getBook().getId());
            book.setCopiesSold(book.getCopiesSold() + item.getQuantity());
        }
    }

    private void validateMethodFields(PaymentRequest r) {
        List<FieldProblem> errors = new ArrayList<>();
        if (isCard(r.method())) {
            requireText(errors, "cardNumber", r.cardNumber());
            requireText(errors, "nameOnCard", r.nameOnCard());
            requireText(errors, "cvv", r.cvv());
            requireText(errors, "expiry", r.expiry());
        } else if (r.method() == PaymentMethod.UPI && (r.upiId() == null || !r.upiId().contains("@"))) {
            errors.add(new FieldProblem("upiId", "must be a UPI id containing '@'"));
        }
        if (!errors.isEmpty()) {
            throw new BadRequestException(errors);
        }
    }

    private static void requireText(List<FieldProblem> errors, String field, String value) {
        if (value == null || value.isBlank()) {
            errors.add(new FieldProblem(field, "is required for card payments"));
        }
    }

    private void requireNotExpired(String expiry) {
        if (YearMonth.parse(expiry, EXPIRY_FORMAT).isBefore(YearMonth.from(LocalDate.now(clock)))) {
            throw new BusinessRuleException("Card has expired");
        }
    }

    private static boolean isCard(PaymentMethod method) {
        return method == PaymentMethod.CREDIT_CARD || method == PaymentMethod.DEBIT_CARD;
    }
}