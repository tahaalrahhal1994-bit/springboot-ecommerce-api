package com.store.ecommerce.services;

import com.store.ecommerce.entities.Cart;
import com.store.ecommerce.entities.CartItem;
import com.store.ecommerce.entities.Product;
import com.store.ecommerce.entities.User;
import com.store.ecommerce.repositories.CartItemRepository;
import com.store.ecommerce.repositories.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserService userService;
    private final ProductService productService;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserService userService,
            ProductService productService
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userService = userService;
        this.productService = productService;
    }

    @Transactional
    public Map<String, Object> addItem(
            Long productId,
            Integer quantity
    ) {
        validateQuantity(quantity);

        User user = userService.getCurrentUser();
        Product product = productService.getProductById(productId);
        Cart cart = getOrCreateCart(user);

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(
                        cart.getId(),
                        productId
                )
                .orElse(null);

        int finalQuantity = quantity;

        if (cartItem != null) {
            finalQuantity =
                    cartItem.getQuantity() + quantity;
        }

        checkStock(product, finalQuantity);

        if (cartItem == null) {
            cartItem = new CartItem(
                    cart,
                    product,
                    quantity
            );
        } else {
            cartItem.setQuantity(finalQuantity);
        }

        cartItemRepository.save(cartItem);

        return getCurrentUserCart();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCurrentUserCart() {
        User user = userService.getCurrentUser();

        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElse(null);

        if (cart == null) {
            return emptyCartResponse(user);
        }

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(
                        cart.getId()
                );

        List<Map<String, Object>> itemResponses =
                cartItems.stream()
                        .map(this::createItemResponse)
                        .toList();

        BigDecimal totalAmount =
                cartItems.stream()
                        .map(this::calculateSubtotal)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("cartId", cart.getId());
        response.put("userId", user.getId());
        response.put("userName", user.getName());
        response.put("items", itemResponses);
        response.put("totalAmount", totalAmount);

        return response;
    }

    @Transactional
    public Map<String, Object> updateItemQuantity(
            Long productId,
            Integer quantity
    ) {
        validateQuantity(quantity);

        User user = userService.getCurrentUser();

        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cart not found"
                        )
                );

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(
                        cart.getId(),
                        productId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product is not in the cart"
                        )
                );

        checkStock(
                cartItem.getProduct(),
                quantity
        );

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return getCurrentUserCart();
    }

    @Transactional
    public Map<String, Object> removeItem(
            Long productId
    ) {
        User user = userService.getCurrentUser();

        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cart not found"
                        )
                );

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(
                        cart.getId(),
                        productId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product is not in the cart"
                        )
                );

        cartItemRepository.delete(cartItem);

        return getCurrentUserCart();
    }

    @Transactional
    public Map<String, Object> clearCart() {
        User user = userService.getCurrentUser();

        Cart cart = cartRepository
                .findByUserId(user.getId())
                .orElse(null);

        if (cart != null) {
            cartItemRepository.deleteByCartId(
                    cart.getId()
            );
        }

        return getCurrentUserCart();
    }

    public Cart getOrCreateCart(User user) {
        return cartRepository
                .findByUserId(user.getId())
                .orElseGet(() ->
                        cartRepository.save(
                                new Cart(user)
                        )
                );
    }

    private void validateQuantity(
            Integer quantity
    ) {
        if (quantity == null) {
            throw new IllegalArgumentException(
                    "Quantity is required"
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }
    }

    private void checkStock(
            Product product,
            Integer requestedQuantity
    ) {
        if (
                product.getStockQuantity()
                        < requestedQuantity
        ) {
            throw new IllegalArgumentException(
                    "Not enough stock. Available quantity: "
                            + product.getStockQuantity()
            );
        }
    }

    private BigDecimal calculateSubtotal(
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

    private Map<String, Object> createItemResponse(
            CartItem cartItem
    ) {
        Map<String, Object> item =
                new LinkedHashMap<>();

        item.put(
                "productId",
                cartItem.getProduct().getId()
        );

        item.put(
                "productName",
                cartItem.getProduct().getName()
        );

        item.put(
                "price",
                cartItem.getProduct().getPrice()
        );

        item.put(
                "quantity",
                cartItem.getQuantity()
        );

        item.put(
                "subtotal",
                calculateSubtotal(cartItem)
        );

        return item;
    }

    private Map<String, Object> emptyCartResponse(
            User user
    ) {
        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("cartId", null);
        response.put("userId", user.getId());
        response.put("userName", user.getName());
        response.put("items", List.of());
        response.put(
                "totalAmount",
                BigDecimal.ZERO
        );

        return response;
    }
}