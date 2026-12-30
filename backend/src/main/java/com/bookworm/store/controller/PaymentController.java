package com.bookworm.store.controller;

import com.bookworm.store.dto.PaymentDto;
import com.bookworm.store.dto.PaymentRequest;
import com.bookworm.store.security.UserPrincipal;
import com.bookworm.store.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentDto> createPayment(@AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PaymentRequest request) {
        PaymentDto payment = paymentService.pay(principal.id(), request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentContextPath().path("/payments/{id}").buildAndExpand(payment.orderId()).toUri()).body(payment);
    }

    @GetMapping("/{orderId}")
    public PaymentDto getPaymentByOrder(@AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long orderId) {
        return paymentService.getByOrder(principal.id(), orderId);
    }
}