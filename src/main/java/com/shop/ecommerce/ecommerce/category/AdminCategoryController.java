package com.shop.ecommerce.ecommerce.category;

import com.shop.ecommerce.ecommerce.category.dto.CategoryNode;
import com.shop.ecommerce.ecommerce.category.dto.CategoryRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/categories")
public class AdminCategoryController {

    private final CategoryService service;

    public AdminCategoryController(CategoryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryNode create(@Valid @RequestBody CategoryRequest req) {
        return service.create(req);
    }
}