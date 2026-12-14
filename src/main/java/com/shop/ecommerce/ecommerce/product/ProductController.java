package com.shop.ecommerce.ecommerce.product;

import com.shop.ecommerce.ecommerce.common.dto.PageResponse;
import com.shop.ecommerce.ecommerce.product.dto.ProductFilter;
import com.shop.ecommerce.ecommerce.product.dto.ProductResponse;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<ProductResponse> list(@RequestParam(required = false) String q,
                                              @RequestParam(required = false) Long category,
                                              @RequestParam(required = false) BigDecimal minPrice,
                                              @RequestParam(required = false) BigDecimal maxPrice,
                                              @RequestParam(required = false) Boolean inStock,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "12") int size,
                                              @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return service.search(new ProductFilter(q, category, minPrice, maxPrice, inStock),
                page, size, sort, true);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return service.get(id, true);
    }
}