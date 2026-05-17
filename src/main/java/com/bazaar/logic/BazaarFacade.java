package com.bazaar.logic;

import com.bazaar.models.*;
import com.bazaar.db.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * BazaarFacade - Implements the Facade Design Pattern
 * 
 * GoF FACADE PATTERN:
 * This class provides a unified, simplified interface to a complex subsystem
 * of business logic services. Instead of controllers dealing with multiple
 * service classes directly (OrderManager, CartService, UserManager, etc.),
 * they interact with this single Facade class.
 * 
 * BENEFITS:
 * - Reduces coupling between controllers and service layer
 * - Simplifies the interface for clients (controllers)
 * - Hides the complexity of the subsystem
 * - Promotes Low Coupling and High Cohesion (GRASP)
 * - Makes the system easier to use and understand
 * 
 * CRITICAL REQUIREMENT:
 * Controllers should ONLY communicate through this Facade, NOT directly with services.
 */
public class BazaarFacade {
    
    // COMPOSITION: BazaarFacade owns and manages all these service components.
    // These services are created in the constructor and their lifecycle is tied
    // to the BazaarFacade instance. When BazaarFacade is destroyed, these services
    // are also destroyed. This represents a strong "has-a" relationship where
    // the services cannot exist independently of the Facade.
    private final UserManager userManager;
    private final CartService cartService;
    private final OrderManager orderManager;
    private final ReviewService reviewService;
    private final ReturnService returnService;
    private final CommissionService commissionService;
    private final NotificationService notificationService;
    
    // COMPOSITION: BazaarFacade owns and manages all these repository components.
    // These repositories are created in the constructor and their lifecycle is tied
    // to the BazaarFacade instance. This represents a strong "has-a" relationship.
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final OrderRepository orderRepository;
    private final ReturnRequestRepository returnRequestRepository;
    
    /**
     * Constructor initializes all subsystem components
     * This is where the Facade assembles its subsystem
     */
    public BazaarFacade() {
        // Initialize services with proper dependencies
        this.commissionService = new CommissionService();
        this.notificationService = new NotificationService();
        this.orderManager = new OrderManager(commissionService, notificationService);
        this.returnService = new ReturnService(notificationService);
        
        this.userManager = new UserManager();
        this.cartService = new CartService();
        this.reviewService = new ReviewService();
        
        // Initialize repositories
        this.productRepository = new ProductRepository();
        this.categoryRepository = new CategoryRepository();
        this.transactionRepository = new TransactionRepository();
        this.orderRepository = new OrderRepository();
        this.returnRequestRepository = new ReturnRequestRepository();
    }
    
    // ==================== USER MANAGEMENT (UC001, UC002, UC012) ====================
    
    public User registerUser(String username, String email, String password, 
                            Role role, String fullName) throws SQLException {
        return userManager.registerUser(username, email, password, role, fullName);
    }
    
    public User loginUser(String usernameOrEmail, String password) throws SQLException {
        return userManager.loginUser(usernameOrEmail, password);
    }
    
    public User updateUserProfile(Long userId, String email, String fullName, 
                                 String address, String phoneNumber) throws SQLException {
        return userManager.updateUserProfile(userId, email, fullName, address, phoneNumber);
    }
    
    public void changePassword(Long userId, String oldPassword, String newPassword) throws SQLException {
        userManager.changePassword(userId, oldPassword, newPassword);
    }
    
    public User getUserById(Long userId) throws SQLException {
        return userManager.getUserById(userId);
    }
    
    public List<User> getAllUsers() throws SQLException {
        return userManager.getAllUsers();
    }
    
    public boolean deleteUser(Long userId, Long adminId) throws SQLException {
        // Prevent admin from deleting themselves
        if (userId.equals(adminId)) {
            throw new IllegalArgumentException("You cannot delete your own account");
        }
        
        // Get user to verify they exist
        User user = userManager.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        // Delete user through UserManager
        return userManager.deleteUser(userId);
    }
    
    // ==================== PRODUCT MANAGEMENT (UC003, UC004) ====================
    
    public Product createProduct(Long sellerId, Long categoryId, String name, 
                                String description, Double price, Integer stockQuantity) throws SQLException {
        // Verify seller is not admin (admin cannot create products)
        User seller = userManager.getUserById(sellerId);
        if (seller == null) {
            throw new IllegalArgumentException("Seller not found");
        }
        if (seller.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admins cannot create products. Only sellers can manage products.");
        }
        
        Product product = new Product(sellerId, categoryId, name, description, price, stockQuantity);
        return productRepository.save(product);
    }
    
    public Product updateProduct(Long productId, Long sellerId, Long categoryId, String name,
                                String description, Double price, Integer stockQuantity) throws SQLException {
        // Verify seller is not admin
        User seller = userManager.getUserById(sellerId);
        if (seller != null && seller.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admins cannot update products. Only sellers can manage products.");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        // Verify ownership
        if (!product.getSellerId().equals(sellerId)) {
            throw new IllegalArgumentException("You can only update your own products");
        }
        
        product.setCategoryId(categoryId);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setUpdatedAt(java.time.LocalDateTime.now());
        
        return productRepository.update(product);
    }
    
    public boolean deleteProduct(Long productId, Long sellerId) throws SQLException {
        // Verify seller is not admin
        User seller = userManager.getUserById(sellerId);
        if (seller != null && seller.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admins cannot delete products. Only sellers can manage products.");
        }
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        
        // Verify ownership
        if (!product.getSellerId().equals(sellerId)) {
            throw new IllegalArgumentException("You can only delete your own products");
        }
        
        // Check if product has been ordered (cannot delete products with order history)
        if (productRepository.hasOrders(productId)) {
            throw new IllegalArgumentException("Cannot delete product: This product has been ordered and is part of order history. You can set stock to 0 instead.");
        }
        
        return productRepository.deleteById(productId);
    }
    
    public List<Product> getAllProducts() throws SQLException {
        return productRepository.findAll();
    }
    
    public List<Product> searchProducts(String keyword) throws SQLException {
        return productRepository.searchByName(keyword);
    }
    
    public List<Product> filterProductsByPrice(Double minPrice, Double maxPrice) throws SQLException {
        return productRepository.filterByPriceRange(minPrice, maxPrice);
    }
    
    public List<Product> getSellerProducts(Long sellerId) throws SQLException {
        return productRepository.findBySellerId(sellerId);
    }
    
    public Product getProductById(Long productId) throws SQLException {
        return productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }
    
    // ==================== CART MANAGEMENT (UC005) ====================
    
    public Cart addToCart(Long userId, Long productId, Integer quantity) throws SQLException {
        return cartService.addToCart(userId, productId, quantity);
    }
    
    public List<Map<String, Object>> getCart(Long userId) throws SQLException {
        return cartService.getCart(userId);
    }
    
    public boolean removeFromCart(Long cartId) throws SQLException {
        return cartService.removeFromCart(cartId);
    }
    
    public void clearCart(Long userId) throws SQLException {
        cartService.clearCart(userId);
    }
    
    public Double getCartTotal(Long userId) throws SQLException {
        return cartService.getCartTotal(userId);
    }
    
    // ==================== ORDER MANAGEMENT (UC006, UC007, UC011) ====================
    
    public Order processCheckout(Long buyerId, String shippingAddress, String paymentMethod) throws SQLException {
        return orderManager.processCheckout(buyerId, shippingAddress, paymentMethod);
    }
    
    public Order trackOrder(Long orderId) throws SQLException {
        return orderManager.trackOrder(orderId);
    }
    
    public List<Order> getBuyerOrderHistory(Long buyerId) throws SQLException {
        return orderManager.getBuyerOrderHistory(buyerId);
    }
    
    public List<Order> getSellerOrders(Long sellerId) throws SQLException {
        return orderManager.getSellerOrders(sellerId);
    }
    
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) throws SQLException {
        return orderManager.updateOrderStatus(orderId, newStatus);
    }
    
    public Order cancelOrder(Long orderId, Long userId) throws SQLException {
        return orderManager.cancelOrder(orderId, userId);
    }
    
    // ==================== REVIEW MANAGEMENT (UC008) ====================
    
    public Review submitReview(Long orderId, Long productId, Long sellerId, Long buyerId,
                              Integer productRating, Integer sellerRating, String comment) throws SQLException {
        return reviewService.submitReview(orderId, productId, sellerId, buyerId, 
                                        productRating, sellerRating, comment);
    }
    
    public List<Review> getProductReviews(Long productId) throws SQLException {
        return reviewService.getProductReviews(productId);
    }
    
    public boolean canReviewOrder(Long orderId, Long buyerId) throws SQLException {
        return reviewService.canReviewOrder(orderId, buyerId);
    }
    
    // ==================== RETURN MANAGEMENT (UC009) ====================
    
    public ReturnRequest requestReturn(Long orderId, Long buyerId, String reason) throws SQLException {
        return returnService.requestReturn(orderId, buyerId, reason);
    }
    
    public ReturnRequest approveReturn(Long returnRequestId, Long sellerId) throws SQLException {
        return returnService.approveReturn(returnRequestId, sellerId);
    }
    
    public ReturnRequest rejectReturn(Long returnRequestId, Long sellerId) throws SQLException {
        return returnService.rejectReturn(returnRequestId, sellerId);
    }
    
    public List<ReturnRequest> getBuyerReturns(Long buyerId) throws SQLException {
        return returnService.getBuyerReturns(buyerId);
    }
    
    public List<ReturnRequest> getSellerReturns(Long sellerId) throws SQLException {
        return returnService.getSellerReturns(sellerId);
    }
    
    // ==================== CATEGORY MANAGEMENT ====================
    
    public List<Category> getAllCategories() throws SQLException {
        return categoryRepository.findAll();
    }
    
    public Category getCategoryById(Long categoryId) throws SQLException {
        return categoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }
    
    // ==================== ADMIN FUNCTIONS ====================
    
    public Double getTotalPlatformRevenue() throws SQLException {
        return transactionRepository.getTotalPlatformRevenue();
    }
    
    public List<Order> getAllOrders() throws SQLException {
        return orderManager.getAllOrders();
    }
    
    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionRepository.findAll();
    }
    
    public Double getSellerEarnings(Long sellerId) throws SQLException {
        return transactionRepository.getTotalSellerEarnings(sellerId);
    }
    
    public List<ReturnRequest> getAllReturns() throws SQLException {
        return returnRequestRepository.findAll();
    }
    
    public ReturnRequest processRefund(Long returnId) throws SQLException {
        // Get return request
        ReturnRequest returnRequest = returnRequestRepository.findById(returnId)
            .orElseThrow(() -> new IllegalArgumentException("Return request not found"));
        
        if (returnRequest.getStatus() != ReturnRequest.ReturnStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved returns can be refunded");
        }
        
        // Get order to refund
        Order order = orderRepository.findById(returnRequest.getOrderId())
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        // Create refund transaction
        Transaction refund = new Transaction();
        refund.setOrderId(order.getId());
        refund.setSellerId(returnRequest.getSellerId());
        refund.setTotalAmount(order.getTotalAmount());
        refund.setCommissionAmount(order.getCommissionAmount());
        refund.setSellerAmount(order.getSellerAmount());
        refund.setType(Transaction.TransactionType.REFUND);
        
        transactionRepository.save(refund);
        
        // Update return status to COMPLETED
        returnRequest = returnRequestRepository.updateStatus(returnId, ReturnRequest.ReturnStatus.COMPLETED);
        
        return returnRequest;
    }
}

