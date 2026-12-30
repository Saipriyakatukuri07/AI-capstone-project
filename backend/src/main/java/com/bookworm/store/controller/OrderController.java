package com.bookworm.store.controller;

import com.bookworm.store.dto.BookDto;
import com.bookworm.store.dto.CheckoutRequest;
import com.bookworm.store.dto.OrderDto;
import com.bookworm.store.dto.PageResponse;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.OrderCancellationService;
import com.bookworm.store.service.OrderService;
import com.bookworm.store.service.RecommendationService;
import jakarta.validation.Valid;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderCancellationService cancellationService;
    private final RecommendationService recommendationService;

    public OrderController(OrderService orderService, OrderCancellationService cancellationService,
            RecommendationService recommendationService) {
        this.orderService = orderService;
        this.cancellationService = cancellationService;
        this.recommendationService = recommendationService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> checkout(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CheckoutRequest request) {
        OrderDto order = orderService.checkout(principal.id(), request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentContextPath().path("/orders/{id}").buildAndExpand(order.id()).toUri()).body(order);
    }

    @GetMapping
    public PageResponse<OrderDto> listOrders(@AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return orderService.list(principal.id(), page, size);
    }

    @GetMapping("/buy-again")
    public List<BookDto> listBuyAgain(@AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Integer limit) {
        return recommendationService.buyAgain(principal.id(), limit);
    }

    @GetMapping("/{id}")
    public OrderDto getOrder(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return orderService.get(principal.id(), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderDto cancelOrder(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return cancellationService.cancel(principal.id(), id);
    }
}