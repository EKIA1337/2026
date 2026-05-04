package com.pcstore.service;

import com.pcstore.entity.Product;
import com.pcstore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getProducts(int page, int size, String sortBy) {
        Sort sort = switch (sortBy) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "sales" -> Sort.by("sales").descending();
            default -> Sort.by("id").ascending();
        };
        return productRepository.findByStatus(1, PageRequest.of(page, size, sort));
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndStatus(categoryId, 1);
    }

    public Page<Product> searchProducts(String keyword, int page, int size) {
        return productRepository.searchByKeyword(keyword, PageRequest.of(page, size));
    }

    public List<Product> getHotProducts() {
        return productRepository.findTop10ByStatusOrderBySalesDesc(1);
    }
}
