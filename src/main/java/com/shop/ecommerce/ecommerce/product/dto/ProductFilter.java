package com.shop.ecommerce.ecommerce.product.dto;

import java.math.BigDecimal;

public record ProductFilter(String q, Long category, BigDecimal minPrice,
                            BigDecimal maxPrice, Boolean inStock) {
}