package com.bazaar.logic;

import com.bazaar.models.*;
import com.bazaar.db.*;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderManager - Orchestrates the checkout and order management process
 * 
 * GRASP PRINCIPLE: Controller
 * This class acts as a Controller in the GRASP pattern. It coordinates and controls
 * the sequence of activities required to process an order:
 * 1. Validate Stock
 * 2. Calculate Commission (delegates to CommissionService)
 * 3. Process Payment (delegates to PaymentFactory)
 * 4. Create Order
 * 5. Notify observers (delegates to NotificationService)
 * 
 * The Controller doesn't do all the work itself; it delegates to appropriate experts
 * while maintaining control flow, demonstrating both Controller and Low Coupling principles.
 */
public class OrderManager {
    
    // COMPOSITION: OrderManager owns and manages these repository components.
    // These repositories are created in the constructor and their lifecycle is tied
    // to the OrderManager instance. This represents a strong "has-a" relationship.
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;
    
    // COMPOSITION: OrderManager owns references to these service components.
    // While these services are passed in via constructor (dependency injection),
    // OrderManager manages their usage and their lifecycle is tied to OrderManager
    // in the context of this application. This represents a "has-a" relationship.
    private final CommissionService commissionService;
    private final NotificationService notificationService;
    
    public OrderManager(CommissionService commissionService, NotificationService notificationService) {
        this.orderRepository = new OrderRepository();
        this.cartRepository = new CartRepository();
        this.productRepository = new ProductRepository();
        this.transactionRepository = new TransactionRepository();
        this.commissionService = commissionService;
        this.notificationService = notificationService;
    }
    
    /**
     * Process checkout and create order (UC006)
     * GRASP Controller: Orchestrates the entire checkout process
     * RESTRICTION: Only BUYER role can checkout. Sellers and Admins cannot shop.
     */
    public Order processCheckout(Long buyerId, String shippingAddress, String paymentMethod) throws SQLException {
        System.out.println("=== Starting Checkout Process ===");
        
        // Validate user role - only BUYER can checkout
        com.bazaar.db.UserRepository userRepo = new com.bazaar.db.UserRepository();
        com.bazaar.models.User user = userRepo.findById(buyerId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (user.getRole() != com.bazaar.models.Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can checkout. Sellers and admins cannot shop.");
        }
        
        // Step 1: Get cart items
        List<Cart> cartItems = cartRepository.findByUserId(buyerId);
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }
        
        // Step 2: Validate stock and build order items
        List<OrderItem> orderItems = new ArrayList<>();
        Double totalAmount = 0.0;
        Double totalCommission = 0.0;
        
        for (Cart cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + cartItem.getProductId()));
            
            // Validate stock
            if (!product.hasQuantity(cartItem.getQuantity())) {
                throw new IllegalArgumentException("Insufficient stock for: " + product.getName());
            }
            
            // Calculate commission using Strategy Pattern
            Double itemPrice = product.getPrice() * cartItem.getQuantity();
            Double commissionRate = commissionService.getCommissionRate(product.getCategoryId());
            Double commission = commissionService.calculateBulkCommission(
                product.getCategoryId(), product.getPrice(), cartItem.getQuantity()
            );
            
            totalAmount += itemPrice;
            totalCommission += commission;
            
            // Create order item
            OrderItem orderItem = new OrderItem(
                product.getId(),
                product.getSellerId(),
                product.getName(),
                cartItem.getQuantity(),
                product.getPrice(),
                commissionRate
            );
            orderItems.add(orderItem);
            
            System.out.println("Item: " + product.getName() + 
                             " | Price: Rs " + itemPrice + 
                             " | Commission: Rs " + commission);
        }
        
        Double sellerAmount = totalAmount - totalCommission;
        
        System.out.println("Total: Rs " + totalAmount);
        System.out.println("Commission: Rs " + totalCommission);
        System.out.println("Seller Earnings: Rs " + sellerAmount);
        
        // Step 3: Process payment using Factory Pattern
        // POLYMORPHISM: The factory returns a PaymentProcessor interface reference,
        // but the actual object can be CreditCardProcessor, CashOnDeliveryProcessor, etc.
        // The variable paymentProcessor is declared as PaymentProcessor (the interface),
        // but at runtime it holds a specific implementation. When we call processPayment(),
        // the correct implementation's method is invoked based on the actual object type.
        // This demonstrates runtime polymorphism where the method call is resolved at runtime.
        PaymentProcessor paymentProcessor = PaymentFactory.createPaymentProcessor(paymentMethod);
        String transactionId = paymentProcessor.processPayment(totalAmount, paymentMethod);
        
        System.out.println("Payment processed: " + transactionId);
        
        // Step 4: Create order
        Order order = new Order(buyerId, shippingAddress, paymentMethod);
        order.setTotalAmount(totalAmount);
        order.setCommissionAmount(totalCommission);
        order.setSellerAmount(sellerAmount);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setDefaultDeliveryEstimate();
        order.setOrderItems(orderItems);
        
        order = orderRepository.save(order);
        
        // Step 5: Update product stock
        for (Cart cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId()).get();
            product.reduceStock(cartItem.getQuantity());
            productRepository.update(product);
        }
        
        // Step 6: Create transactions for commission tracking
        for (OrderItem item : orderItems) {
            Double itemTotal = item.getPrice() * item.getQuantity();
            Double itemCommission = item.getCommission();
            Double itemSellerEarnings = item.getSellerEarnings();
            
            Transaction transaction = new Transaction(
                order.getId(),
                item.getSellerId(),
                itemTotal,
                itemCommission,
                itemSellerEarnings,
                Transaction.TransactionType.SALE
            );
            transactionRepository.save(transaction);
        }
        
        // Step 7: Clear cart
        cartRepository.clearCart(buyerId);
        
        // Step 8: Notify observers (Observer Pattern)
        notificationService.onOrderCreated(order);
        
        System.out.println("=== Order Created Successfully: " + order.getId() + " ===");
        return order;
    }
    
    /**
     * Track order status (UC007)
     */
    public Order trackOrder(Long orderId) throws SQLException {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }
    
    /**
     * Update order status
     */
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) throws SQLException {
        Order order = orderRepository.updateStatus(orderId, newStatus);
        
        // Notify observers
        notificationService.onOrderStatusChanged(order);
        
        return order;
    }
    
    /**
     * Get order history for buyer (UC011)
     */
    public List<Order> getBuyerOrderHistory(Long buyerId) throws SQLException {
        return orderRepository.findByBuyerId(buyerId);
    }
    
    /**
     * Get orders for seller
     */
    public List<Order> getSellerOrders(Long sellerId) throws SQLException {
        return orderRepository.findBySellerId(sellerId);
    }
    
    /**
     * Get all orders (Admin function)
     */
    public List<Order> getAllOrders() throws SQLException {
        return orderRepository.findAll();
    }
    
    /**
     * Cancel order
     */
    public Order cancelOrder(Long orderId, Long userId) throws SQLException {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        
        // Validate user can cancel this order
        if (!order.getBuyerId().equals(userId)) {
            throw new IllegalArgumentException("Cannot cancel this order");
        }
        
        // Check if order can be cancelled
        if (order.getStatus() == OrderStatus.SHIPPED || 
            order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Cannot cancel shipped or delivered orders");
        }
        
        // Restore product stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product != null) {
                product.increaseStock(item.getQuantity());
                productRepository.update(product);
            }
        }
        
        // Update order status
        order = orderRepository.updateStatus(orderId, OrderStatus.CANCELLED);
        
        // Notify observers
        notificationService.onOrderCancelled(order);
        
        System.out.println("Order cancelled: " + orderId);
        return order;
    }
}

