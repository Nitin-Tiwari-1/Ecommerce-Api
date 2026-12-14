package com.shop.ecommerce.ecommerce.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank @Size(max = 150) String fullName,

        @NotBlank
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be 10 to 15 digits")
        String phone,

        @NotBlank @Size(max = 200) String line1,
        @Size(max = 200) String line2,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String state,

        @NotBlank
        @Pattern(regexp = "^[1-9][0-9]{5}$", message = "must be a 6-digit PIN code")
        String postalCode,

        boolean makeDefault) {
}