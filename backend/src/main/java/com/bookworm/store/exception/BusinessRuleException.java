package com.bookworm.store.exception;

/** Business validation failure; maps to 422. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
