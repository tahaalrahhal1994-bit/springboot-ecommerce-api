package com.store.ecommerce.controllers;

import com.store.ecommerce.entities.Product;
import com.store.ecommerce.services.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService
    ) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestBody Map<String, Object> request
    ) {
        Product product =
                productService.createProduct(
                        getStringValue(request, "name"),
                        getStringValue(request, "description"),
                        getBigDecimalValue(request, "price"),
                        getIntegerValue(request, "stockQuantity"),
                        getLongValue(request, "categoryId")
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(
                productService.getAllProducts()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        Product product =
                productService.updateProduct(
                        id,
                        getStringValue(request, "name"),
                        getStringValue(request, "description"),
                        getBigDecimalValue(request, "price"),
                        getIntegerValue(request, "stockQuantity"),
                        getLongValue(request, "categoryId")
                );

        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(
            @PathVariable Long id
    ) {
        productService.deleteProduct(id);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Product deleted successfully"
                )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(
            @RequestParam String keyword
    ) {
        return ResponseEntity.ok(
                productService.searchProducts(keyword)
        );
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Product>>
    getProductsByCategory(
            @PathVariable Long categoryId
    ) {
        return ResponseEntity.ok(
                productService.getProductsByCategory(
                        categoryId
                )
        );
    }

    private String getStringValue(
            Map<String, Object> request,
            String key
    ) {
        Object value = request.get(key);

        if (value == null) {
            return null;
        }

        return value.toString();
    }

    private BigDecimal getBigDecimalValue(
            Map<String, Object> request,
            String key
    ) {
        Object value = request.get(key);

        if (value == null) {
            return null;
        }

        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    key + " must be a valid number"
            );
        }
    }

    private Integer getIntegerValue(
            Map<String, Object> request,
            String key
    ) {
        Object value = request.get(key);

        if (value == null) {
            return null;
        }

        try {
            return Integer.valueOf(value.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    key + " must be a valid integer"
            );
        }
    }

    private Long getLongValue(
            Map<String, Object> request,
            String key
    ) {
        Object value = request.get(key);

        if (value == null) {
            return null;
        }

        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    key + " must be a valid id"
            );
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException exception
    ) {
        return ResponseEntity
                .badRequest()
                .body(
                        Map.of(
                                "error",
                                exception.getMessage()
                        )
                );
    }
}