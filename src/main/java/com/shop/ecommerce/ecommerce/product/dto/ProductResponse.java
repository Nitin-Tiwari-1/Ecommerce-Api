package com.shop.ecommerce.ecommerce.product.dto;

import com.shop.ecommerce.ecommerce.product.Product;
import com.shop.ecommerce.ecommerce.product.ProductImage;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductResponse(Long id, String name, String slug, String description, BigDecimal price,
                              String sku, int stockQuantity, boolean inStock, boolean active,
                              Long categoryId, String categoryName, List<String> imageUrls,
                              Instant createdAt) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getSlug(), p.getDescription(), p.getPrice(),
                p.getSku(), p.getStockQuantity(), p.getStockQuantity() > 0, p.isActive(),
                p.getCategory().getId(), p.getCategory().getName(),
                p.getImages().stream().map(ProductImage::getUrl).toList(),
                p.getCreatedAt());
    }
}