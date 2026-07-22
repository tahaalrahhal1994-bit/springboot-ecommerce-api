package com.store.ecommerce.controllers;

import com.store.ecommerce.services.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(
            OrderService orderService
    ) {
        this.orderService = orderService;
    }

    @PostMapping("/api/orders")
    public ResponseEntity<Map<String, Object>>
    createOrder() {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        orderService.createOrder()
                );
    }

    @GetMapping("/api/orders")
    public ResponseEntity<List<Map<String, Object>>>
    getMyOrders() {
        return ResponseEntity.ok(
                orderService.getCurrentUserOrders()
        );
    }

    @GetMapping("/api/orders/{orderId}")
    public ResponseEntity<Map<String, Object>>
    getMyOrder(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                orderService
                        .getCurrentUserOrderById(
                                orderId
                        )
        );
    }

    @GetMapping("/api/admin/orders")
    public ResponseEntity<List<Map<String, Object>>>
    getAllOrders() {
        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }

    @PutMapping(
            "/api/admin/orders/{orderId}/status"
    )
    public ResponseEntity<Map<String, Object>>
    updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> request
    ) {
        return ResponseEntity.ok(
                orderService.updateOrderStatus(
                        orderId,
                        request.get("status")
                )
        );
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