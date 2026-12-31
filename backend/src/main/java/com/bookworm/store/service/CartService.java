package com.bookworm.store.service;

import com.bookworm.store.dto.BookDto;
import com.bookworm.store.dto.CartDto;
import com.bookworm.store.dto.CartItemDto;
import com.bookworm.store.dto.CartItemRequest;
import com.bookworm.store.entity.Book;
import com.bookworm.store.entity.Cart;
import com.bookworm.store.entity.CartItem;
import com.bookworm.store.entity.Coupon;
import com.bookworm.store.exception.BusinessRuleException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.BookMapper;
import com.bookworm.store.repository.BookRepository;
import com.bookworm.store.repository.CartRepository;
import com.bookworm.store.repository.CouponRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {
    private static final int MAX_ITEM_QUANTITY = 20;

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final CouponRepository couponRepository;
    private final PricingService pricingService;
    private final BookMapper bookMapper;
    private final Clock clock;

    public CartService(CartRepository cartRepository, BookRepository bookRepository, CouponRepository couponRepository,
            PricingService pricingService, BookMapper bookMapper, Clock clock) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
        this.couponRepository = couponRepository;
        this.pricingService = pricingService;
        this.bookMapper = bookMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public CartDto getCart(Long userId) {
        return cartRepository.findByUserId(userId).map(this::toDto).orElseGet(() -> toDto(new Cart()));
    }

    public CartDto addItem(Long userId, CartItemRequest request) {
        Book book = bookRepository.findById(request.bookId()).orElseThrow(() -> new NotFoundException("Book not found"));
        Cart cart = getOrCreate(userId);
        Optional<CartItem> existing = findItem(cart, book.getId());
        int quantity = request.quantity() + existing.map(CartItem::getQuantity).orElse(0);
        if (quantity > MAX_ITEM_QUANTITY) {
            throw new BusinessRuleException("At most " + MAX_ITEM_QUANTITY + " copies of a book can be in the cart");
        }
        requireStock(book, quantity);
        if (existing.isPresent()) {
            existing.get().setQuantity(quantity);
        } else {
            cart.getItems().add(new CartItem(cart, book, quantity));
        }
        return touch(cart);
    }

    public CartDto updateQuantity(Long userId, Long bookId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new NotFoundException("Book is not in the cart"));
        CartItem item = findItem(cart, bookId).orElseThrow(() -> new NotFoundException("Book is not in the cart"));
        requireStock(item.getBook(), quantity);
        item.setQuantity(quantity);
        return touch(cart);
    }

    public void removeItem(Long userId, Long bookId) {
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new NotFoundException("Book is not in the cart"));
        CartItem item = findItem(cart, bookId).orElseThrow(() -> new NotFoundException("Book is not in the cart"));
        cart.getItems().remove(item);
        cart.setUpdatedAt(clock.instant());
    }

    public CartDto applyCoupon(Long userId, String code) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessRuleException("Coupon not found"));
        Cart cart = getOrCreate(userId);
        pricingService.requireApplicable(coupon, pricingService.subtotal(cart.getItems()));
        cart.setCouponCode(coupon.getCode());
        return touch(cart);
    }

    public void removeCoupon(Long userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.setCouponCode(null);
            cart.setUpdatedAt(clock.instant());
        });
    }

    private Cart getOrCreate(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setUpdatedAt(clock.instant());
            return cartRepository.save(cart);
        });
    }

    private Optional<CartItem> findItem(Cart cart, Long bookId) {
        return cart.getItems().stream().filter(i -> i.getBook().getId().equals(bookId)).findFirst();
    }

    private void requireStock(Book book, int quantity) {
        if (quantity > book.getStock()) {
            throw new BusinessRuleException("Only " + book.getStock() + " copies of '" + book.getTitle() + "' are in stock");
        }
    }

    private CartDto touch(Cart cart) {
        cart.setUpdatedAt(clock.instant());
        return toDto(cart);
    }

    private CartDto toDto(Cart cart) {
        List<CartItem> items = cart.getItems();
        List<BookDto> books = bookMapper.toBooks(items.stream().map(CartItem::getBook).toList());
        List<CartItemDto> lines = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            BigDecimal lineTotal = item.getBook().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            lines.add(new CartItemDto(books.get(i), item.getQuantity(), lineTotal));
        }
        Coupon coupon = cart.getCouponCode() == null ? null
                : couponRepository.findByCodeIgnoreCase(cart.getCouponCode()).orElse(null);
        return new CartDto(lines, pricingService.summarize(items, coupon));
    }
}