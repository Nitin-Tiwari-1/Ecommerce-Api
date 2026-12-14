package com.shop.ecommerce.ecommerce.product;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Collection;

public final class ProductSpecs {
    private ProductSpecs() {}

    public static Specification<Product> any() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<Product> active() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<Product> keyword(String keyword) {
        String pattern = "%" + escapeLike(keyword.trim().toLowerCase()) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.<String>get("name")), pattern, '\\'),
                cb.like(cb.lower(root.<String>get("description")), pattern, '\\'),
                cb.like(cb.lower(root.<String>get("sku")), pattern, '\\'));
    }

    public static Specification<Product> categoryIn(Collection<Long> ids) {
        return (root, query, cb) -> root.get("category").get("id").in(ids);
    }

    public static Specification<Product> minPrice(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("price"), min);
    }

    public static Specification<Product> maxPrice(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("price"), max);
    }

    public static Specification<Product> inStock() {
        return (root, query, cb) -> cb.greaterThan(root.<Integer>get("stockQuantity"), 0);
    }

    // so a search for "50%" does not act as a wildcard
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}