# Bazaar E-Commerce Platform - Design Patterns Documentation

## Overview

This document provides detailed information about the design patterns and GRASP principles implemented in the Bazaar E-Commerce Platform. Each pattern is documented with its location, purpose, implementation details, and benefits.

---

## GoF Design Patterns

### 1. Singleton Pattern

**Location:** `src/main/java/com/bazaar/db/DatabaseConnection.java`

**Intent:** Ensure a class has only one instance and provide a global point of access to it.

**Implementation:**
```java
public class DatabaseConnection {
    private static DatabaseConnection instance;  // Single instance
    private Connection connection;
    
    // Private constructor prevents external instantiation
    private DatabaseConnection() {
        // Initialize database connection
    }
    
    // Thread-safe access to single instance
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
}
```

**Benefits:**
- Controlled access to sole instance
- Reduced namespace pollution
- Permits refinement of operations
- Efficient resource usage (single connection pool)

**Usage Example:**
```java
DatabaseConnection db = DatabaseConnection.getInstance();
Connection conn = db.getConnection();
```

---

### 2. Facade Pattern

**Location:** `src/main/java/com/bazaar/logic/BazaarFacade.java`

**Intent:** Provide a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.

**Implementation:**
```java
public class BazaarFacade {
    // Subsystem components
    private final UserManager userManager;
    private final CartService cartService;
    private final OrderManager orderManager;
    private final ReviewService reviewService;
    private final ReturnService returnService;
    
    // Unified interface methods
    public User registerUser(...) {
        return userManager.registerUser(...);
    }
    
    public Order processCheckout(...) {
        return orderManager.processCheckout(...);
    }
    
    // ... more unified methods
}
```

**Benefits:**
- Shields clients from subsystem components
- Promotes weak coupling between subsystem and clients
- Controllers don't need to know about multiple services
- Simplifies interface for common tasks

**CRITICAL REQUIREMENT:**
All controllers MUST communicate through BazaarFacade ONLY. No direct service instantiation in controllers.

**Usage Example:**
```java
// In Controller
public class ProductController {
    private final BazaarFacade facade = new BazaarFacade();
    
    public Product createProduct(...) {
        return facade.createProduct(...);  // Through facade only!
    }
}
```

---

### 3. Strategy Pattern

**Location:** `src/main/java/com/bazaar/logic/CommissionService.java`

**Intent:** Define a family of algorithms, encapsulate each one, and make them interchangeable. Strategy lets the algorithm vary independently from clients that use it.

**Implementation:**
```java
public class CommissionService {
    // Strategy: Commission varies by category
    public Double calculateCommission(Long categoryId, Double productPrice) {
        Category category = categoryRepository.findById(categoryId).orElseThrow();
        
        // Category acts as context, determining which strategy to use
        return category.calculateCommission(productPrice);
    }
}

// In Category.java (Information Expert)
public Double calculateCommission(Double productPrice) {
    return (productPrice * commissionRate) / 100.0;
}
```

**Strategies:**
- Electronics: 5% commission
- Fashion: 8% commission
- Home & Garden: 6% commission
- Books: 3% commission
- (Easy to add new categories/strategies)

**Benefits:**
- Families of related algorithms
- Alternative implementations
- Eliminates conditional statements
- Easy to add new commission rates

**Usage Example:**
```java
CommissionService commissionService = new CommissionService();
Double commission = commissionService.calculateCommission(categoryId, 100.0);
// Returns 5.0 for Electronics (5% of 100)
// Returns 8.0 for Fashion (8% of 100)
```

---

### 4. Observer Pattern

**Location:** `src/main/java/com/bazaar/logic/NotificationService.java`

**Intent:** Define a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

**Implementation:**
```java
public class NotificationService implements OrderObserver {
    private final List<OrderObserver> observers = new ArrayList<>();
    
    // Register observer
    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }
    
    // Notify all observers
    @Override
    public void onOrderCreated(Order order) {
        // Send email to buyer
        sendEmailToBuyer(...);
        
        // Send email to sellers
        sendEmailToSeller(...);
        
        // Notify all registered observers
        for (OrderObserver observer : observers) {
            observer.onOrderCreated(order);
        }
    }
    
    @Override
    public void onOrderStatusChanged(Order order) {
        // Notify observers of status change
    }
}
```

**Subject:** OrderManager triggers events
**Observers:** NotificationService, EmailService, SellerDashboard (can add more)

**Benefits:**
- Abstract coupling between Subject and Observer
- Support for broadcast communication
- Easy to add new notification channels (SMS, Push, etc.)
- Open/Closed Principle: Open for extension, closed for modification

**Usage Example:**
```java
// In OrderManager
notificationService.onOrderCreated(order);  // Triggers all observers
```

---

### 5. Factory Method Pattern

**Location:** `src/main/java/com/bazaar/logic/PaymentFactory.java`

**Intent:** Define an interface for creating an object, but let subclasses decide which class to instantiate. Factory Method lets a class defer instantiation to subclasses.

**Implementation:**
```java
public class PaymentFactory {
    // Factory Method
    public static PaymentProcessor createPaymentProcessor(String paymentMethod) {
        switch (paymentMethod.toUpperCase()) {
            case "CREDIT_CARD":
            case "VISA":
            case "MASTERCARD":
                return new CreditCardProcessor();
                
            case "CASH_ON_DELIVERY":
            case "COD":
                return new CashOnDeliveryProcessor();
                
            // Easy to add new payment methods
            default:
                throw new IllegalArgumentException("Unsupported payment method");
        }
    }
}

// Concrete Products
public class CreditCardProcessor implements PaymentProcessor {
    @Override
    public String processPayment(Double amount, String details) {
        // Process credit card payment
        return transactionId;
    }
}
```

**Products:**
- PaymentProcessor (interface)
- CreditCardProcessor (concrete)
- CashOnDeliveryProcessor (concrete)
- (Can easily add: PayPalProcessor, BankTransferProcessor, etc.)

**Benefits:**
- Eliminates need to bind application classes to specific payment implementations
- Code deals only with PaymentProcessor interface
- Easy to introduce new payment methods
- Promotes Open/Closed Principle

**Usage Example:**
```java
// In OrderManager
PaymentProcessor processor = PaymentFactory.createPaymentProcessor("CREDIT_CARD");
String transactionId = processor.processPayment(totalAmount, cardDetails);
```

---

## GRASP Principles

### 1. Information Expert

**Location:** `src/main/java/com/bazaar/models/Category.java`

**Principle:** Assign a responsibility to the class that has the information necessary to fulfill it.

**Implementation:**
```java
public class Category {
    private Double commissionRate;
    
    /**
     * INFORMATION EXPERT: Category knows its commission rate
     * and has the information to calculate commission
     */
    public Double calculateCommission(Double productPrice) {
        return (productPrice * commissionRate) / 100.0;
    }
}
```

**Why Category?**
- Category HAS the commission rate information
- Category KNOWS how to calculate commission
- No other class needs to know the internal commission logic
- Encapsulation: Commission calculation logic stays with the data

**Benefits:**
- Encapsulation maintained
- Low coupling
- High cohesion
- Easy to maintain and modify

---

### 2. Controller

**Location:** `src/main/java/com/bazaar/logic/OrderManager.java`

**Principle:** Assign the responsibility of handling a system event to a class representing the overall system, a use case scenario, or a use case handler.

**Implementation:**
```java
public class OrderManager {
    // Orchestrates the checkout process
    public Order processCheckout(Long buyerId, String address, String paymentMethod) {
        // Step 1: Get cart items
        List<Cart> cartItems = cartRepository.findByUserId(buyerId);
        
        // Step 2: Validate stock (delegates to Product)
        for (Cart item : cartItems) {
            Product product = productRepository.findById(item.getProductId());
            if (!product.hasQuantity(item.getQuantity())) {
                throw new IllegalArgumentException("Insufficient stock");
            }
        }
        
        // Step 3: Calculate commission (delegates to CommissionService)
        Double commission = commissionService.calculateCommission(...);
        
        // Step 4: Process payment (delegates to PaymentFactory)
        PaymentProcessor processor = PaymentFactory.createPaymentProcessor(paymentMethod);
        processor.processPayment(totalAmount, paymentDetails);
        
        // Step 5: Create order
        Order order = new Order(...);
        order = orderRepository.save(order);
        
        // Step 6: Update stock (delegates to Product)
        product.reduceStock(quantity);
        
        // Step 7: Notify observers (delegates to NotificationService)
        notificationService.onOrderCreated(order);
        
        return order;
    }
}
```

**Responsibilities:**
- Coordinates the checkout use case
- Doesn't do all the work itself
- Delegates to appropriate experts
- Maintains control flow
- Handles system-level operations

**Benefits:**
- Clear separation of concerns
- Reusable business logic
- Easy to test
- Supports use case evolution

---

### 3. Low Coupling

**Implementation:** Controllers → Facade → Services

**Traditional Approach (High Coupling):**
```java
// BAD: Controller directly using multiple services
public class OrderController {
    private OrderManager orderManager = new OrderManager();
    private CartService cartService = new CartService();
    private PaymentService paymentService = new PaymentService();
    private NotificationService notificationService = new NotificationService();
    // ... many more dependencies
}
```

**Bazaar Approach (Low Coupling):**
```java
// GOOD: Controller uses only Facade
public class OrderController {
    private final BazaarFacade facade = new BazaarFacade();
    
    public Order checkout(...) {
        return facade.processCheckout(...);  // One dependency only!
    }
}
```

**Benefits:**
- Changes in services don't affect controllers
- Easy to test (mock facade only)
- Reduced dependencies
- Better maintainability

---

### 4. High Cohesion

**Implementation:** Each service has focused responsibility

- **UserManager:** User authentication and profile management only
- **CartService:** Shopping cart operations only
- **OrderManager:** Order processing only
- **CommissionService:** Commission calculation only
- **NotificationService:** Sending notifications only
- **PaymentFactory:** Creating payment processors only

**Benefits:**
- Easy to understand
- Easy to maintain
- Easy to reuse
- Classes stay focused

---

## Use Case to Pattern Mapping

### UC001 & UC002: Register & Login
- **Pattern:** Facade Pattern
- **Flow:** AuthController → BazaarFacade → UserManager → UserRepository

### UC003: Manage Product Listing
- **Pattern:** Facade Pattern, RBAC validation
- **Flow:** ProductController → BazaarFacade → ProductRepository
- **Validation:** Ownership check (seller can only modify own products)

### UC004: Search Products
- **Pattern:** Facade Pattern
- **Flow:** ProductController → BazaarFacade → ProductRepository (with filters)

### UC005: Add to Cart
- **Pattern:** Facade Pattern
- **Flow:** CartController → BazaarFacade → CartService → Check stock → Save

### UC006: Process Payment (MAIN SHOWCASE)
- **Patterns:** Controller (GRASP), Strategy, Factory, Observer
- **Flow:**
  1. OrderController → BazaarFacade → OrderManager (Controller)
  2. OrderManager validates stock
  3. CommissionService (Strategy) calculates commission based on category
  4. PaymentFactory (Factory) creates appropriate payment processor
  5. Process payment
  6. Create order
  7. NotificationService (Observer) notifies all observers
  8. Update stock
  9. Clear cart

### UC007: Track Order
- **Pattern:** Facade Pattern
- **Flow:** OrderController → BazaarFacade → OrderManager → OrderRepository

### UC008: Review Products (Dual Rating)
- **Pattern:** Facade Pattern, Information Expert
- **Flow:** ReviewService updates both product.productRating and seller.sellerRating
- **Expert:** Product and User know how to update their own ratings

### UC009: Return Product
- **Pattern:** Observer Pattern (notifies seller)
- **Flow:** 
  1. Validate 7-day window
  2. Create ReturnRequest
  3. NotificationService notifies seller

### UC010: Apply Seller Fee (Commission)
- **Pattern:** Strategy Pattern, Information Expert
- **Flow:** CommissionService → Category (Information Expert) → Calculate commission
- **Strategy:** Commission rate varies by category

### UC011: View Order History
- **Pattern:** Facade Pattern
- **Flow:** OrderController → BazaarFacade → OrderManager → OrderRepository

### UC012: Manage Account Settings
- **Pattern:** Facade Pattern
- **Flow:** UserController → BazaarFacade → UserManager → UserRepository

### Admin Functions
- **Pattern:** Facade Pattern, Singleton (Database)
- **Flow:** DashboardController → BazaarFacade → TransactionRepository → Sum commissions

---

## Pattern Verification Checklist

### ✅ Singleton Pattern
- [ ] Only one DatabaseConnection instance exists
- [ ] Private constructor prevents external instantiation
- [ ] Thread-safe getInstance() method
- [ ] Clone prevention implemented

### ✅ Facade Pattern
- [ ] BazaarFacade provides unified interface
- [ ] All controllers use ONLY BazaarFacade
- [ ] No direct service instantiation in controllers
- [ ] Simplifies complex subsystem interactions

### ✅ Strategy Pattern
- [ ] Commission varies by category
- [ ] Easy to add new categories/strategies
- [ ] Algorithm selected at runtime
- [ ] No large conditional statements

### ✅ Observer Pattern
- [ ] NotificationService implements OrderObserver
- [ ] OrderManager notifies on events
- [ ] Multiple observers can be registered
- [ ] Loose coupling between subject and observers

### ✅ Factory Method Pattern
- [ ] PaymentFactory creates payment processors
- [ ] Client code uses interface (PaymentProcessor)
- [ ] Easy to add new payment methods
- [ ] No direct instantiation of concrete classes

### ✅ Information Expert (GRASP)
- [ ] Category calculates its own commission
- [ ] Product manages its own stock
- [ ] Order validates its own return eligibility
- [ ] Encapsulation maintained

### ✅ Controller (GRASP)
- [ ] OrderManager orchestrates checkout
- [ ] Delegates to appropriate experts
- [ ] Maintains control flow
- [ ] Doesn't do all work itself

### ✅ Low Coupling
- [ ] Controllers depend only on Facade
- [ ] Services have minimal dependencies
- [ ] Easy to change implementation
- [ ] Easy to test

### ✅ High Cohesion
- [ ] Each service has focused responsibility
- [ ] Related operations grouped together
- [ ] Easy to understand and maintain
- [ ] No God classes

---

## Testing Patterns

### Test Singleton
```bash
# Check that same instance is returned
DatabaseConnection db1 = DatabaseConnection.getInstance();
DatabaseConnection db2 = DatabaseConnection.getInstance();
assert(db1 == db2);  // Same instance
```

### Test Facade
```bash
# Verify controllers use only Facade
grep -r "new UserManager()" src/main/java/com/bazaar/controllers/
# Should return 0 results (except in Facade itself)
```

### Test Strategy
```bash
# Test different commission rates
POST /api/orders/checkout
# Verify commission calculated correctly for each category
# Electronics: 5%, Fashion: 8%, Books: 3%
```

### Test Observer
```bash
# Place order and check console logs
# Should see notification emails being "sent"
# Email to buyer, emails to sellers
```

### Test Factory
```bash
# Test different payment methods
{ "paymentMethod": "CREDIT_CARD" }  // Creates CreditCardProcessor
{ "paymentMethod": "CASH_ON_DELIVERY" }  // Creates CashOnDeliveryProcessor
```

---

## Summary

This Bazaar E-Commerce Platform successfully implements:

**5 GoF Design Patterns:**
1. Singleton (DatabaseConnection)
2. Facade (BazaarFacade)
3. Strategy (CommissionService)
4. Observer (NotificationService)
5. Factory Method (PaymentFactory)

**4 GRASP Principles:**
1. Information Expert (Category)
2. Controller (OrderManager)
3. Low Coupling (Facade pattern)
4. High Cohesion (Focused services)

All patterns are properly documented with Javadoc comments explaining:
- WHY the pattern is used
- HOW it benefits the system
- WHERE to find the implementation

The system demonstrates real-world application of design patterns in a production-quality e-commerce platform with complete CRUD operations, role-based access control, and all 12 specified use cases.

