package com.bookworm.store.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank @Size(max = 60) String firstName,
        @NotBlank @Size(max = 60) String lastName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 200) String addressLine,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Size(max = 80) String state,
        @NotBlank @Pattern(regexp = "^[0-9]{6}$") String pin,
        @NotBlank @Size(max = 80) String country,
        @NotBlank @Size(max = 5) String phoneCountryCode,
        @NotBlank @Pattern(regexp = "^[0-9]{10}$") String phoneNumber,
        @JsonProperty("isDefault") Boolean isDefault) {
}