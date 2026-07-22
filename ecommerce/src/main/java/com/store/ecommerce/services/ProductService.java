package com.store.ecommerce.services;

import com.store.ecommerce.entities.Category;
import com.store.ecommerce.entities.Product;
import com.store.ecommerce.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(
            ProductRepository productRepository,
            CategoryService categoryService
    ) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public Product createProduct(
            String name,
            String description,
            BigDecimal price,
            Integer stockQuantity,
            Long categoryId
    ) {
        validateProductData(
                name,
                description,
                price,
                stockQuantity,
                categoryId
        );

        Category category =
                categoryService.getCategoryById(categoryId);

        Product product = new Product(
                name.trim(),
                normalizeDescription(description),
                price,
                stockQuantity,
                category
        );

        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found with id: " + id
                        )
                );
    }

    public Product updateProduct(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Integer stockQuantity,
            Long categoryId
    ) {
        validateProductData(
                name,
                description,
                price,
                stockQuantity,
                categoryId
        );

        Product product = getProductById(id);

        Category category =
                categoryService.getCategoryById(categoryId);

        product.setName(name.trim());
        product.setDescription(
                normalizeDescription(description)
        );
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setCategory(category);

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);

        productRepository.delete(product);
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return productRepository.findAll();
        }

        return productRepository
                .findByNameContainingIgnoreCase(keyword.trim());
    }

    public List<Product> getProductsByCategory(
            Long categoryId
    ) {
        categoryService.getCategoryById(categoryId);

        return productRepository.findByCategoryId(categoryId);
    }

    private void validateProductData(
            String name,
            String description,
            BigDecimal price,
            Integer stockQuantity,
            Long categoryId
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name is required"
            );
        }

        if (name.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Product name cannot exceed 150 characters"
            );
        }

        if (
                description != null
                        && description.trim().length() > 1000
        ) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 1000 characters"
            );
        }

        if (price == null) {
            throw new IllegalArgumentException(
                    "Product price is required"
            );
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Product price must be greater than zero"
            );
        }

        if (stockQuantity == null) {
            throw new IllegalArgumentException(
                    "Stock quantity is required"
            );
        }

        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative"
            );
        }

        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Category id is required"
            );
        }
    }

    private String normalizeDescription(
            String description
    ) {
        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }
}