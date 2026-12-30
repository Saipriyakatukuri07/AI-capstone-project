package com.bookworm.store.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AddressDto(Long id, String firstName, String lastName, String email, String addressLine, String city,
        String state, String pin, String country, String phoneCountryCode, String phoneNumber,
        @JsonProperty("isDefault") boolean isDefault) {
}