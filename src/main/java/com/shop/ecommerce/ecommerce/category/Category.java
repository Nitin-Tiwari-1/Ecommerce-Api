package com.shop.ecommerce.ecommerce.category;

import com.shop.ecommerce.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    // read-only copy of the FK so we can build the tree without touching lazy proxies
    @Column(name = "parent_id", insertable = false, updatable = false)
    private Long parentId;
}