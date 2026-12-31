package com.bookworm.store.security;

/** Authenticated caller, rebuilt from the JWT claims on every request. */
public record UserPrincipal(Long id, String email, String role) {
}