package com.bookworm.store.dto;

import com.bookworm.store.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
        @NotNull Long orderId,
        @NotNull PaymentMethod method,
        @Pattern(regexp = "^[0-9]{13,19}$") String cardNumber,
        @Size(max = 100) String nameOnCard,
        @Pattern(regexp = "^[0-9]{3,4}$") String cvv,
        @Pattern(regexp = "^(0[1-9]|1[0-2])/[0-9]{4}$") String expiry,
        String upiId) {

    /** Never prints card number, CVV or expiry. */
    @Override
    public String toString() {
        return "PaymentRequest[orderId=" + orderId + ", method=" + method + "]";
    }
}