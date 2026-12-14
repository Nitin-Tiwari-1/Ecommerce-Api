package com.shop.ecommerce.ecommerce.category;

import com.shop.ecommerce.ecommerce.category.dto.CategoryNode;
import com.shop.ecommerce.ecommerce.category.dto.CategoryRequest;
import com.shop.ecommerce.ecommerce.common.exception.ResourceNotFoundException;
import com.shop.ecommerce.ecommerce.common.util.SlugUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    @Transactional
    public CategoryNode create(CategoryRequest req) {
        Category parent = null;
        if (req.parentId() != null) {
            parent = categories.findById(req.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));
        }
        Category c = new Category();
        c.setName(req.name().trim());
        c.setSlug(uniqueSlug(c.getName()));
        c.setParent(parent);
        c = categories.save(c);
        return new CategoryNode(c.getId(), c.getName(), c.getSlug(), List.of());
    }

    @Transactional(readOnly = true)
    public List<CategoryNode> tree() {
        List<Category> all = categories.findAllByOrderByNameAsc();
        Map<Long, List<Category>> byParent = all.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Category::getParentId));
        return all.stream()
                .filter(c -> c.getParentId() == null)
                .map(c -> toNode(c, byParent))
                .toList();
    }

    /** The category itself plus all its sub-categories (used for product filtering). */
    @Transactional(readOnly = true)
    public List<Long> idsWithDescendants(Long rootId) {
        Map<Long, List<Long>> children = new HashMap<>();
        for (Category c : categories.findAll()) {
            if (c.getParentId() != null) {
                children.computeIfAbsent(c.getParentId(), k -> new ArrayList<>()).add(c.getId());
            }
        }
        List<Long> result = new ArrayList<>();
        Deque<Long> stack = new ArrayDeque<>();
        stack.push(rootId);
        while (!stack.isEmpty()) {
            Long id = stack.pop();
            result.add(id);
            stack.addAll(children.getOrDefault(id, List.of()));
        }
        return result;
    }

    private CategoryNode toNode(Category c, Map<Long, List<Category>> byParent) {
        List<CategoryNode> kids = byParent.getOrDefault(c.getId(), List.of()).stream()
                .map(k -> toNode(k, byParent)).toList();
        return new CategoryNode(c.getId(), c.getName(), c.getSlug(), kids);
    }

    private String uniqueSlug(String name) {
        String base = SlugUtil.slugify(name);
        if (base.isEmpty()) base = "category";
        String slug = base;
        int i = 2;
        while (categories.existsBySlug(slug)) {
            slug = base + "-" + i++;
        }
        return slug;
    }
}