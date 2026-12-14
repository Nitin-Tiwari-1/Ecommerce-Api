package com.shop.ecommerce.ecommerce.product;

import com.shop.ecommerce.ecommerce.category.Category;
import com.shop.ecommerce.ecommerce.category.CategoryRepository;
import com.shop.ecommerce.ecommerce.category.CategoryService;
import com.shop.ecommerce.ecommerce.common.dto.PageResponse;
import com.shop.ecommerce.ecommerce.common.exception.BadRequestException;
import com.shop.ecommerce.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.ecommerce.common.exception.ResourceNotFoundException;
import com.shop.ecommerce.ecommerce.common.util.SlugUtil;
import com.shop.ecommerce.ecommerce.product.dto.ProductFilter;
import com.shop.ecommerce.ecommerce.product.dto.ProductRequest;
import com.shop.ecommerce.ecommerce.product.dto.ProductResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

@Service
public class ProductService {

    private static final Set<String> SORT_FIELDS = Set.of("price", "name", "createdAt", "stockQuantity");

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final CategoryService categoryService;

    public ProductService(ProductRepository products, CategoryRepository categories,
                          CategoryService categoryService) {
        this.products = products;
        this.categories = categories;
        this.categoryService = categoryService;
    }

    // ------------------------------------------------------------ reads

    /** activeOnly = true for customers, false for the admin list. */
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(ProductFilter f, int page, int size, String sort,
                                                boolean activeOnly) {
        if (f.minPrice() != null && f.maxPrice() != null && f.minPrice().compareTo(f.maxPrice()) > 0) {
            throw new BadRequestException("minPrice must not be greater than maxPrice");
        }

        Specification<Product> spec = activeOnly ? ProductSpecs.active() : ProductSpecs.any();
        if (f.q() != null && !f.q().isBlank()) {
            spec = spec.and(ProductSpecs.keyword(f.q()));
        }
        if (f.category() != null) {
            spec = spec.and(ProductSpecs.categoryIn(categoryService.idsWithDescendants(f.category())));
        }
        if (f.minPrice() != null) {
            spec = spec.and(ProductSpecs.minPrice(f.minPrice()));
        }
        if (f.maxPrice() != null) {
            spec = spec.and(ProductSpecs.maxPrice(f.maxPrice()));
        }
        if (Boolean.TRUE.equals(f.inStock())) {
            spec = spec.and(ProductSpecs.inStock());
        }

        return PageResponse.of(products.findAll(spec, pageable(page, size, sort))
                .map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id, boolean activeOnly) {
        Product p = (activeOnly ? products.findByIdAndActiveTrue(id) : products.findById(id))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return ProductResponse.from(p);
    }

    // ------------------------------------------------------------ writes (admin)

    @Transactional
    public ProductResponse create(ProductRequest r) {
        Category category = findCategory(r.categoryId());
        String sku = r.sku().trim();
        if (products.existsBySku(sku)) {
            throw new ConflictException("SKU already exists");
        }
        Product p = new Product();
        p.setCategory(category);
        p.setSlug(uniqueSlug(r.name()));
        apply(p, r);
        p.setActive(r.active() == null || r.active());
        return ProductResponse.from(products.save(p));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest r) {
        Product p = products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        String sku = r.sku().trim();
        if (products.existsBySkuAndIdNot(sku, id)) {
            throw new ConflictException("SKU already exists");
        }
        p.setCategory(findCategory(r.categoryId()));   // slug stays the same so old links keep working
        apply(p, r);
        if (r.active() != null) {
            p.setActive(r.active());
        }
        return ProductResponse.from(p);
    }

    /** Soft delete: the row stays (old orders need it), customers just stop seeing it. */
    @Transactional
    public void deactivate(Long id) {
        Product p = products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        p.setActive(false);
    }

    // ------------------------------------------------------------ helpers

    private void apply(Product p, ProductRequest r) {
        p.setName(r.name().trim());
        p.setDescription(r.description() == null || r.description().isBlank() ? null : r.description().trim());
        p.setPrice(r.price().setScale(2, RoundingMode.HALF_UP));
        p.setSku(r.sku().trim());
        p.setStockQuantity(r.stockQuantity());
        if (r.imageUrls() != null) {          // null = leave images unchanged
            p.replaceImages(r.imageUrls());
        }
    }

    private Category findCategory(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private String uniqueSlug(String name) {
        String base = SlugUtil.slugify(name);
        if (base.isEmpty()) base = "product";
        String slug = base;
        int i = 2;
        while (products.existsBySlug(slug)) {
            slug = base + "-" + i++;
        }
        return slug;
    }

    /** sort looks like "price,asc"; only whitelisted fields are allowed. */
    private Pageable pageable(int page, int size, String sort) {
        String[] parts = (sort == null || sort.isBlank() ? "createdAt,desc" : sort).split(",");
        String field = parts[0].trim();
        if (!SORT_FIELDS.contains(field)) {
            throw new BadRequestException("Invalid sort field. Allowed: " + SORT_FIELDS);
        }
        boolean desc = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim());
        Sort order = (desc ? Sort.by(field).descending() : Sort.by(field).ascending())
                .and(Sort.by("id"));                          // tie-breaker so pages never overlap
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), order);
    }
}