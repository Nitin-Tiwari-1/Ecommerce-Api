package com.shop.ecommerce.ecommerce.product;

import com.shop.ecommerce.ecommerce.category.Category;
import com.shop.ecommerce.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, unique = true, length = 64)
    private String sku;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    @BatchSize(size = 50)          // loads images for 50 products in ONE query (avoids N+1)
    private List<ProductImage> images = new ArrayList<>();

    public void replaceImages(List<String> urls) {
        images.clear();
        if (urls == null) return;
        int order = 0;
        for (String url : urls) {
            ProductImage img = new ProductImage();
            img.setProduct(this);
            img.setUrl(url.trim());
            img.setSortOrder(order++);
            images.add(img);
        }
    }
}