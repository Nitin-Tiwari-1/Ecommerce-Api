package com.shop.ecommerce.ecommerce.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 5000) String description,

        @NotNull
        @DecimalMin(value = "0.01", message = "must be at least 0.01")
        @Digits(integer = 10, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal price,

        @NotBlank @Size(max = 64) String sku,

        @NotNull @Min(value = 0, message = "must not be negative") Integer stockQuantity,

        @NotNull Long categoryId,

        @Size(max = 10, message = "at most 10 images")
        List<@NotBlank @Size(max = 500) @Pattern(regexp = "^https?://.+", message = "must start with http:// or https://") String> imageUrls,

        Boolean active) {
}