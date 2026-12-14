package com.shop.ecommerce.ecommerce.category.dto;

import java.util.List;

public record CategoryNode(Long id, String name, String slug, List<CategoryNode> children) {
}