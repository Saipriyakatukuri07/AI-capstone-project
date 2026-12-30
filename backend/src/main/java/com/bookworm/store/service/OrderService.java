package com.bookworm.store.service;

import com.bookworm.store.dto.CheckoutRequest;
import com.bookworm.store.dto.OrderDto;
import com.bookworm.store.dto.PageResponse;
import com.bookworm.store.dto.PriceSummary;
import com.bookworm.store.entity.Address;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.Cart;
import com.bookworm.store.entity.CartItem;
import com.bookworm.store.entity.Coupon;
import com.bookworm.store.entity.GiftPointType;
import com.bookworm.store.entity.Order;
import com.bookworm.store.entity.OrderItem;
import com.bookworm.store.entity.OrderStatus;
import com.bookworm.store.entity.User;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.OrderMapper;
import com.bookworm.store.repository.AddressRepository;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.CartRepository;
import com.bookworm.store.repository.CouponRepository;
import com.bookworm.store.repository.OrderRepository;
import com.bookworm.store.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final BookRepository bookRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final PricingService pricingService;
    private final GiftPointService giftPointService;
    private final OrderCancellationService cancellationService;
    private final OrderMapper orderMapper;
    private final Clock clock;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
            AddressRepository addressRepository, BookRepository bookRepository, CouponRepository couponRepository,
            UserRepository userRepository, PricingService pricingService, GiftPointService giftPointService,
            OrderCancellationService cancellationService, OrderMapper orderMapper, Clock clock) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.bookRepository = bookRepository;
        this.couponRepository = couponRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
        this.giftPointService = giftPointService;
        this.cancellationService = cancellationService;
        this.orderMapper = orderMapper;
        this.clock = clock;
    }

    public OrderDto checkout(Long userId, CheckoutRequest request) {
        Cart cart = cartRepository.findByUserId(userId).filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new BusinessRuleException("Cart is empty"));
        Address address = addressRepository.findByIdAndUserId(request.addressId(), userId)
                .orElseThrow(() -> new NotFoundException("Address not found"));

        List<Long> bookIds = cart.getItems().stream().map(i -> i.getBook().getId()).sorted().toList();
        Map<Long, Book> books = bookRepository.findAllByIdForUpdate(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));
        for (CartItem item : cart.getItems()) {
            Book book = books.get(item.getBook().getId());
            if (item.getQuantity() > book.getStock()) {
                throw new BusinessRuleException("Only " + book.getStock() + " copies of '" + book.getTitle()
                        + "' are in stock");
            }
        }

        Coupon coupon = cart.getCouponCode() == null ? null
                : couponRepository.findByCodeIgnoreCase(cart.getCouponCode()).orElse(null);
        PriceSummary summary = pricingService.summarize(cart.getItems(), coupon);
        User user = userRepository.findByIdForUpdate(userId).orElseThrow(() -> new NotFoundException("User not found"));
        int giftPoints = request.giftPoints() == null ? 0 : request.giftPoints();
        giftPointService.validateRedemption(giftPoints, user.getGiftPoints(), summary.total());

        LocalDate today = LocalDate.now(clock);
        Order order = new Order();
        order.setUserId(userId);
        order.setAddress(address);
        order.setStatus(OrderStatus.PLACED);
        order.setSubtotal(summary.subtotal());
        order.setTax(summary.tax());
        order.setDeliveryCharge(summary.deliveryCharge());
        order.setCouponCode(summary.couponCode());
        order.setDiscount(summary.discount());
        order.setGiftPointsUsed(giftPoints);
        order.setTotal(summary.total().subtract(BigDecimal.valueOf(giftPoints)));
        order.setCreatedAt(clock.instant());
        LocalDate expected = today;
        for (CartItem item : cart.getItems()) {
            Book book = books.get(item.getBook().getId());
            LocalDate deliveryDate = today.plusDays(book.getDeliveryDays());
            order.getItems().add(new OrderItem(order, book, item.getQuantity(), book.getPrice(), deliveryDate));
            book.setStock(book.getStock() - item.getQuantity());
            if (deliveryDate.isAfter(expected)) {
                expected = deliveryDate;
            }
        }
        order.setExpectedDelivery(expected);
        orderRepository.saveAndFlush(order);

        giftPointService.adjust(user, order.getId(), -giftPoints, GiftPointType.REDEEMED);
        cart.getItems().clear();
        cart.setCouponCode(null);
        cart.setUpdatedAt(clock.instant());
        log.info("Order {} placed by user {}", order.getId(), userId);
        return toDto(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderDto> list(Long userId, Integer page, Integer size) {
        Pageable base = Paging.pageable(page, size);
        Pageable pageable = PageRequest.of(base.getPageNumber(), base.getPageSize(),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<OrderDto> orders = orderRepository.findByUserId(userId, pageable).map(this::toDto);
        return PageResponse.of(orders);
    }

    @Transactional(readOnly = true)
    public OrderDto get(Long userId, Long orderId) {
        return toDto(orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found")));
    }

    private OrderDto toDto(Order order) {
        return orderMapper.toOrder(order, cancellationService.isCancellable(order));
    }
}