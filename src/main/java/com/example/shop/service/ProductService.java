package com.example.shop.service;

import com.example.shop.entity.Product;
import com.example.shop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getProducts(String keyword, String category, String status, 
                                     Integer page, Integer pageSize, String sortBy, String sortOrder) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) 
                    ? Sort.Direction.DESC 
                    : Sort.Direction.ASC;
            pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));
        }
        
        Product.Status statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = Product.Status.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // 忽略无效的状态值
            }
        }
        
        return productRepository.findByFilters(keyword, category, statusEnum, pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
    }

    @Transactional
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, Product product) {
        Product existing = getProductById(id);
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        existing.setCategory(product.getCategory());
        existing.setDescription(product.getDescription());
        existing.setImage(product.getImage());
        if (product.getStatus() != null) {
            existing.setStatus(product.getStatus());
        }
        return productRepository.save(existing);
    }

    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<String> getCategories() {
        return productRepository.findAll().stream()
                .map(Product::getCategory)
                .distinct()
                .filter(cat -> cat != null && !cat.isEmpty())
                .toList();
    }
}

