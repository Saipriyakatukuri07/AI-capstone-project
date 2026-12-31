package com.bookworm.store.controller;

import com.bookworm.store.dto.CartDto;
import com.bookworm.store.dto.CartItemRequest;
import com.bookworm.store.dto.CouponRequest;
import com.bookworm.store.dto.QuantityRequest;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartDto getCart(@AuthenticationPrincipal UserPrincipal principal) {
        return cartService.getCart(principal.id());
    }

    @PostMapping("/items")
    public CartDto addCartItem(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(principal.id(), request);
    }

    @PatchMapping("/items/{bookId}")
    public CartDto updateCartItemQuantity(@AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long bookId, @Valid @RequestBody QuantityRequest request) {
        return cartService.updateQuantity(principal.id(), bookId, request.quantity());
    }

    @DeleteMapping("/items/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCartItem(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long bookId) {
        cartService.removeItem(principal.id(), bookId);
    }

    @PostMapping("/coupon")
    public CartDto applyCoupon(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CouponRequest request) {
        return cartService.applyCoupon(principal.id(), request.code());
    }

    @DeleteMapping("/coupon")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCoupon(@AuthenticationPrincipal UserPrincipal principal) {
        cartService.removeCoupon(principal.id());
    }
}