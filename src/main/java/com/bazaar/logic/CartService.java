package com.bazaar.logic;

import com.bazaar.models.Cart;
import com.bazaar.models.Product;
import com.bazaar.models.Role;
import com.bazaar.models.User;
import com.bazaar.db.CartRepository;
import com.bazaar.db.ProductRepository;
import com.bazaar.db.UserRepository;

import java.sql.SQLException;
import java.util.*;

/**
 * CartService - Handles shopping cart business logic
 * UC005
 * 
 * RESTRICTION: Only BUYER role can add items to cart and shop.
 * SELLER and ADMIN roles are restricted from shopping functionality.
 */
public class CartService {
    
    // COMPOSITION: CartService owns and manages these repository components.
    // These repositories are created in the constructor and their lifecycle is tied
    // to the CartService instance. This represents a strong "has-a" relationship.
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public CartService() {
        this.cartRepository = new CartRepository();
        this.productRepository = new ProductRepository();
        this.userRepository = new UserRepository();
    }
    
    /**
     * Add product to cart (UC005)
     * RESTRICTION: Only BUYER role can add items to cart. Sellers and Admins cannot shop.
     */
    public Cart addToCart(Long userId, Long productId, Integer quantity) throws SQLException {
        // Validate user role - only BUYER can add to cart
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (user.getRole() != Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can add items to cart. Sellers and admins cannot shop.");
        }
        // Validate inputs
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        
        // Check product exists and has stock
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        if (!product.isInStock()) {
            throw new IllegalArgumentException("Product is out of stock");
        }
        
        if (!product.hasQuantity(quantity)) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + product.getStockQuantity());
        }
        
        // Check if product already in cart
        Optional<Cart> existingCart = cartRepository.findByUserIdAndProductId(userId, productId);
        
        if (existingCart.isPresent()) {
            // Update quantity
            Cart cart = existingCart.get();
            int newQuantity = cart.getQuantity() + quantity;
            
            // Check if new quantity is available
            if (!product.hasQuantity(newQuantity)) {
                throw new IllegalArgumentException("Cannot add more. Available: " + product.getStockQuantity());
            }
            
            cart.setQuantity(newQuantity);
            return cartRepository.update(cart);
        } else {
            // Add new cart item
            Cart cart = new Cart(userId, productId, quantity);
            return cartRepository.save(cart);
        }
    }
    
    /**
     * Update cart item quantity
     * RESTRICTION: Only BUYER role can update cart.
     */
    public Cart updateCartQuantity(Long userId, Long productId, Integer newQuantity) throws SQLException {
        // Validate user role - only BUYER can update cart
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (user.getRole() != Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can update cart. Sellers and admins cannot shop.");
        }
        if (newQuantity == null || newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        
        Cart cart = cartRepository.findByUserIdAndProductId(userId, productId)
            .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        
        // Check stock availability
        Product product = productRepository.findById(cart.getProductId())
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        if (!product.hasQuantity(newQuantity)) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + product.getStockQuantity());
        }
        
        cart.setQuantity(newQuantity);
        return cartRepository.update(cart);
    }
    
    /**
     * Remove item from cart
     */
    public boolean removeFromCart(Long cartId) throws SQLException {
        return cartRepository.deleteById(cartId);
    }
    
    /**
     * Get user's cart with product details
     * RESTRICTION: Only BUYER role can access cart. Sellers and Admins cannot shop.
     */
    public List<Map<String, Object>> getCart(Long userId) throws SQLException {
        // Validate user role - only BUYER can access cart
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (user.getRole() != Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can access cart. Sellers and admins cannot shop.");
        }
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        List<Map<String, Object>> cartWithDetails = new ArrayList<>();
        
        for (Cart cart : cartItems) {
            Product product = productRepository.findById(cart.getProductId()).orElse(null);
            if (product != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("cartId", cart.getId());
                item.put("productId", product.getId());
                item.put("productName", product.getName());
                item.put("price", product.getPrice());
                item.put("quantity", cart.getQuantity());
                item.put("subtotal", product.getPrice() * cart.getQuantity());
                item.put("imageUrl", product.getImageUrl());
                item.put("inStock", product.isInStock());
                cartWithDetails.add(item);
            }
        }
        
        return cartWithDetails;
    }
    
    /**
     * Calculate cart total
     * RESTRICTION: Only BUYER role can calculate cart total.
     */
    public Double getCartTotal(Long userId) throws SQLException {
        // Validate user role - only BUYER can access cart
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (user.getRole() != Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can access cart. Sellers and admins cannot shop.");
        }
        List<Map<String, Object>> cart = getCart(userId);
        return cart.stream()
            .mapToDouble(item -> (Double) item.get("subtotal"))
            .sum();
    }
    
    /**
     * Clear user's cart (after checkout)
     * RESTRICTION: Only BUYER role can clear cart.
     */
    public boolean clearCart(Long userId) throws SQLException {
        // Validate user role - only BUYER can clear cart
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (user.getRole() != Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can clear cart. Sellers and admins cannot shop.");
        }
        return cartRepository.clearCart(userId);
    }
    
    /**
     * Validate cart before checkout
     */
    public boolean validateCart(Long userId) throws SQLException {
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        
        if (cartItems.isEmpty()) {
            return false;
        }
        
        // Check all items have sufficient stock
        for (Cart cart : cartItems) {
            Product product = productRepository.findById(cart.getProductId()).orElse(null);
            if (product == null || !product.hasQuantity(cart.getQuantity())) {
                return false;
            }
        }
        
        return true;
    }
}

