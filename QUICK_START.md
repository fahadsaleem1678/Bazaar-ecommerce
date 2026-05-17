# Bazaar E-Commerce Platform - Quick Start Guide

## 🚀 Quick Start (5 Minutes)

### Step 1: Database Setup (2 minutes)

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE bazaar_db;
EXIT;

# Import schema
mysql -u root -p bazaar_db < database/schema.sql
```

### Step 2: Run Application (1 minute)

```bash
# From project root
mvn spring-boot:run
```

Wait for:
```
==============================================
Bazaar E-Commerce Platform is running...
API Base URL: http://localhost:8080/api
==============================================
```

### Step 3: Access Application (1 minute)

Open browser:
- **Frontend:** http://localhost:8080/index.html
- **API Test:** http://localhost:8080/api/products

### Step 4: Login (1 minute)

Navigate to: http://localhost:8080/auth.html

**Test Account:**
- Username: `buyer1`
- Password: `buyer123`

---

## 🎯 Test Design Patterns (10 Minutes)

### 1. Test Complete Checkout Flow
Demonstrates: Controller + Strategy + Factory + Observer

1. Login as buyer1
2. Go to Products page
3. Add "Wireless Headphones" to cart
4. Go to Cart
5. Enter address: "123 Test Street"
6. Select "Credit Card"
7. Click "Proceed to Checkout"

**Watch Console Output:**
```
=== Starting Checkout Process ===
Item: Wireless Bluetooth Headphones | Price: $89.99 | Commission: $4.50
Processing credit card payment of $89.99
Payment successful! Transaction ID: CC-XXXXXX
📧 Sending email to buyer: buyer1@example.com
📧 Sending email to seller: tech@example.com
=== Order Created Successfully: 1 ===
```

**Patterns Demonstrated:**
- ✅ OrderManager (GRASP Controller) - Orchestrating process
- ✅ CommissionService (Strategy) - 5% for Electronics
- ✅ PaymentFactory (Factory) - Creating CreditCardProcessor
- ✅ NotificationService (Observer) - Sending notifications

### 2. Test Different Commission Rates
Demonstrates: Strategy Pattern

Add to cart:
1. Electronics product → 5% commission
2. Fashion product → 8% commission
3. Book product → 3% commission

Checkout and verify different commission calculations in console.

### 3. Test Multiple Payment Methods
Demonstrates: Factory Pattern

Try checkout with:
1. "CREDIT_CARD" → Creates CreditCardProcessor
2. "CASH_ON_DELIVERY" → Creates CashOnDeliveryProcessor

---

## 📋 All Use Cases Quick Test

| UC | Feature | How to Test | Time |
|----|---------|-------------|------|
| UC001 | Register | auth.html → Register tab → Create account | 1 min |
| UC002 | Login | auth.html → Login tab → Use buyer1/buyer123 | 1 min |
| UC003 | Manage Products | Login as seller → Create/Edit/Delete products | 2 min |
| UC004 | Search Products | products.html → Use search bar or filters | 1 min |
| UC005 | Add to Cart | products.html → Click "Add to Cart" | 1 min |
| UC006 | Checkout | cart.html → Enter details → Checkout | 2 min |
| UC007 | Track Order | After checkout → Check order status | 1 min |
| UC008 | Review | POST to /api/orders/review (delivered orders) | 2 min |
| UC009 | Return | POST to /api/orders/return (within 7 days) | 2 min |
| UC010 | Commission | Automatic during checkout (see console) | - |
| UC011 | Order History | GET /api/orders/history?buyerId=1 | 1 min |
| UC012 | Profile | Update profile via API or frontend | 1 min |

---

## 🎨 Design Patterns Locations

| Pattern | File | Line |
|---------|------|------|
| **Singleton** | `db/DatabaseConnection.java` | Class definition |
| **Facade** | `logic/BazaarFacade.java` | Class definition |
| **Strategy** | `logic/CommissionService.java` | `calculateCommission()` |
| **Observer** | `logic/NotificationService.java` | `onOrderCreated()` |
| **Factory** | `logic/PaymentFactory.java` | `createPaymentProcessor()` |
| **Info Expert** | `models/Category.java` | `calculateCommission()` |
| **Controller** | `logic/OrderManager.java` | `processCheckout()` |

---

## 🔧 API Quick Reference

### Core Endpoints

```bash
# Authentication
POST /api/auth/login
POST /api/auth/register

# Products
GET  /api/products
POST /api/products
GET  /api/products/search?keyword=laptop

# Cart & Checkout
POST /api/cart/add
GET  /api/cart?userId=1
POST /api/orders/checkout

# Admin
GET  /api/dashboard/admin/revenue
GET  /api/dashboard/admin/users
```

### Example cURL Commands

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"buyer1","password":"buyer123"}'

# Get Products
curl http://localhost:8080/api/products

# Add to Cart
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{"userId":4,"productId":1,"quantity":1}'

# Checkout
curl -X POST http://localhost:8080/api/orders/checkout \
  -H "Content-Type: application/json" \
  -d '{
    "buyerId":4,
    "shippingAddress":"123 Test St",
    "paymentMethod":"CREDIT_CARD"
  }'
```

---

## 📊 Database Quick Check

```sql
-- Check data
USE bazaar_db;
SELECT * FROM users;
SELECT * FROM products LIMIT 5;
SELECT * FROM categories;

-- Check orders after testing checkout
SELECT * FROM orders;
SELECT * FROM order_items;
SELECT * FROM transactions;

-- Check commission calculations
SELECT 
    o.id as order_id,
    o.total_amount,
    o.commission_amount,
    o.seller_amount,
    (o.commission_amount / o.total_amount * 100) as commission_percentage
FROM orders o;
```

---

## ✅ Verification Checklist

After quick start, verify:

- [ ] Backend running on port 8080
- [ ] Frontend accessible at http://localhost:8080/index.html
- [ ] Can login with test accounts
- [ ] Products display correctly
- [ ] Can add to cart
- [ ] Can checkout successfully
- [ ] Commission calculated correctly (check console)
- [ ] Notifications sent (check console)
- [ ] Different payment methods work
- [ ] Database has order records

---

## 🐛 Common Issues

**Port 8080 in use?**
```bash
# Kill process on port 8080 (macOS/Linux)
lsof -ti:8080 | xargs kill -9

# Or change port in application.properties
server.port=8081
```

**Database connection failed?**
```bash
# Check MySQL is running
mysql.server status

# Check credentials in application.properties
spring.datasource.username=root
spring.datasource.password=root
```

**Frontend not loading?**
- Ensure backend is running first
- Check browser console for errors
- Verify API_BASE_URL in js/app.js

---

## 📖 Next Steps

1. ✅ **Read:** `DESIGN_PATTERNS_DOCUMENTATION.md` for detailed pattern explanations
2. ✅ **Read:** `SETUP_GUIDE.md` for comprehensive setup
3. ✅ **Read:** `README.md` for project overview
4. ✅ **Explore:** Source code with Javadoc comments
5. ✅ **Test:** All 12 use cases
6. ✅ **Experiment:** Add new features using existing patterns

---

## 🎓 Educational Value

This project demonstrates:
- ✅ 5 GoF Design Patterns (all properly documented)
- ✅ 4 GRASP Principles (with real-world application)
- ✅ Full-stack development (Java + Spring Boot + MySQL + Frontend)
- ✅ REST API design
- ✅ Role-Based Access Control (RBAC)
- ✅ 12 Complete Use Cases
- ✅ Production-quality code structure
- ✅ Comprehensive documentation

---

**You're ready to go! 🚀**

Start with the checkout flow to see all patterns working together!

