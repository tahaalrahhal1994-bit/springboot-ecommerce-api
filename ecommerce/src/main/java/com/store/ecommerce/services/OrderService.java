package com.store.ecommerce.services;

import com.store.ecommerce.entities.Cart;
import com.store.ecommerce.entities.CartItem;
import com.store.ecommerce.entities.Order;
import com.store.ecommerce.entities.OrderItem;
import com.store.ecommerce.entities.Product;
import com.store.ecommerce.entities.User;
import com.store.ecommerce.repositories.CartItemRepository;
import com.store.ecommerce.repositories.CartRepository;
import com.store.ecommerce.repositories.OrderItemRepository;
import com.store.ecommerce.repositories.OrderRepository;
import com.store.ecommerce.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrderService {

    private static final Set<String> ALLOWED_STATUSES =
            Set.of(
                    "PENDING",
                    "PAID",
                    "PROCESSING",
                    "SHIPPED",
                    "DELIVERED",
                    "CANCELLED"
            );

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserService userService
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userService = userService;
    }

    @Transactional
    public Map<String, Object> createOrder() {
        User user = userService.getCurrentUser();

        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cart not found"
                        )
                );

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(
                        cart.getId()
                );

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot create an order from an empty cart"
            );
        }

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            if (
                    product.getStockQuantity()
                            < cartItem.getQuantity()
            ) {
                throw new IllegalArgumentException(
                        "Not enough stock for product: "
                                + product.getName()
                );
            }
        }

        BigDecimal totalAmount =
                cartItems.stream()
                        .map(this::calculateCartItemSubtotal)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        Order savedOrder =
                orderRepository.save(
                        new Order(
                                user,
                                totalAmount,
                                "PENDING"
                        )
                );

        for (CartItem cartItem : cartItems) {
            Product product =
                    cartItem.getProduct();

            orderItemRepository.save(
                    new OrderItem(
                            savedOrder,
                            product,
                            cartItem.getQuantity(),
                            product.getPrice()
                    )
            );

            product.setStockQuantity(
                    product.getStockQuantity()
                            - cartItem.getQuantity()
            );

            productRepository.save(product);
        }

        cartItemRepository.deleteByCartId(
                cart.getId()
        );

        return getCurrentUserOrderById(
                savedOrder.getId()
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCurrentUserOrderById(
            Long orderId
    ) {
        User user = userService.getCurrentUser();

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found with id: "
                                        + orderId
                        )
                );

        if (
                !order.getUser()
                        .getId()
                        .equals(user.getId())
        ) {
            throw new IllegalArgumentException(
                    "You cannot access this order"
            );
        }

        return createOrderResponse(
                order,
                orderItemRepository.findByOrderId(
                        orderId
                )
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>>
    getCurrentUserOrders() {
        User user = userService.getCurrentUser();

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(
                        user.getId()
                )
                .stream()
                .map(order ->
                        createOrderResponse(
                                order,
                                orderItemRepository
                                        .findByOrderId(
                                                order.getId()
                                        )
                        )
                )
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllOrders() {
        return orderRepository
                .findAll()
                .stream()
                .map(order ->
                        createOrderResponse(
                                order,
                                orderItemRepository
                                        .findByOrderId(
                                                order.getId()
                                        )
                        )
                )
                .toList();
    }

    @Transactional
    public Map<String, Object> updateOrderStatus(
            Long orderId,
            String status
    ) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Order status is required"
            );
        }

        String normalizedStatus =
                status.trim().toUpperCase();

        if (
                !ALLOWED_STATUSES.contains(
                        normalizedStatus
                )
        ) {
            throw new IllegalArgumentException(
                    "Invalid order status"
            );
        }

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found with id: "
                                        + orderId
                        )
                );

        order.setStatus(normalizedStatus);
        orderRepository.save(order);

        return createOrderResponse(
                order,
                orderItemRepository.findByOrderId(
                        orderId
                )
        );
    }

    private BigDecimal calculateCartItemSubtotal(
            CartItem cartItem
    ) {
        return cartItem
                .getProduct()
                .getPrice()
                .multiply(
                        BigDecimal.valueOf(
                                cartItem.getQuantity()
                        )
                );
    }

    private Map<String, Object> createOrderResponse(
            Order order,
            List<OrderItem> orderItems
    ) {
        List<Map<String, Object>> itemResponses =
                orderItems.stream()
                        .map(this::createOrderItemResponse)
                        .toList();

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("orderId", order.getId());
        response.put(
                "userId",
                order.getUser().getId()
        );
        response.put(
                "userName",
                order.getUser().getName()
        );
        response.put(
                "status",
                order.getStatus()
        );
        response.put(
                "totalAmount",
                order.getTotalAmount()
        );
        response.put(
                "createdAt",
                order.getCreatedAt()
        );
        response.put("items", itemResponses);

        return response;
    }

    private Map<String, Object> createOrderItemResponse(
            OrderItem orderItem
    ) {
        BigDecimal subtotal =
                orderItem.getPrice()
                        .multiply(
                                BigDecimal.valueOf(
                                        orderItem.getQuantity()
                                )
                        );

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "productId",
                orderItem.getProduct().getId()
        );
        response.put(
                "productName",
                orderItem.getProduct().getName()
        );
        response.put(
                "price",
                orderItem.getPrice()
        );
        response.put(
                "quantity",
                orderItem.getQuantity()
        );
        response.put(
                "subtotal",
                subtotal
        );

        return response;
    }
}