package com.store.ecommerce.controllers;

import com.store.ecommerce.services.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(
            CartService cartService
    ) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<Map<String, Object>> addItem(
            @RequestBody Map<String, Object> request
    ) {
        Long productId =
                getLongValue(
                        request,
                        "productId"
                );

        Integer quantity =
                getIntegerValue(
                        request,
                        "quantity"
                );

        return ResponseEntity.ok(
                cartService.addItem(
                        productId,
                        quantity
                )
        );
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart() {
        return ResponseEntity.ok(
                cartService.getCurrentUserCart()
        );
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<Map<String, Object>>
    updateItemQuantity(
            @PathVariable Long productId,
            @RequestBody Map<String, Object> request
    ) {
        Integer quantity =
                getIntegerValue(
                        request,
                        "quantity"
                );

        return ResponseEntity.ok(
                cartService.updateItemQuantity(
                        productId,
                        quantity
                )
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Map<String, Object>> removeItem(
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
                cartService.removeItem(productId)
        );
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearCart() {
        return ResponseEntity.ok(
                cartService.clearCart()
        );
    }

    private Long getLongValue(
            Map<String, Object> request,
            String key
    ) {
        Object value = request.get(key);

        if (value == null) {
            throw new IllegalArgumentException(
                    key + " is required"
            );
        }

        try {
            return Long.valueOf(
                    value.toString()
            );
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    key + " must be a valid id"
            );
        }
    }

    private Integer getIntegerValue(
            Map<String, Object> request,
            String key
    ) {
        Object value = request.get(key);

        if (value == null) {
            throw new IllegalArgumentException(
                    key + " is required"
            );
        }

        try {
            return Integer.valueOf(
                    value.toString()
            );
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    key + " must be a valid integer"
            );
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>>
    handleBadRequest(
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