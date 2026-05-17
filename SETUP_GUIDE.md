# Bazaar E-Commerce Platform - Setup Guide

## Prerequisites

1. **Java Development Kit (JDK) 17** or higher
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`

2. **Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **MySQL 8.0+**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Make sure MySQL server is running

4. **IDE** (Optional but recommended)
   - IntelliJ IDEA, Eclipse, or NetBeans

## Database Setup

### Step 1: Create Database and User

```bash
# Login to MySQL
mysql -u root -p

# In MySQL shell:
CREATE DATABASE bazaar_db;
CREATE USER 'bazaar_user'@'localhost' IDENTIFIED BY 'bazaar_pass';
GRANT ALL PRIVILEGES ON bazaar_db.* TO 'bazaar_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### Step 2: Run Schema

```bash
# From project root directory
mysql -u root -p bazaar_db < database/schema.sql
```

### Step 3: Update Database Configuration

Edit `src/main/resources/application.properties` if you used different credentials:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Application Setup

### Step 1: Build the Project

```bash
# From project root directory
mvn clean install
```

### Step 2: Run the Application

```bash
mvn spring-boot:run
```

Or run directly:

```bash
java -jar target/bazaar-1.0.0.jar
```

### Step 3: Verify Backend is Running

Open browser and navigate to:
- API Base: http://localhost:8080/api
- Test endpoint: http://localhost:8080/api/products

You should see a JSON response with products.

## Frontend Setup

### Access the Application

Simply open the frontend in a browser:

1. **Option 1: Direct File Access**
   - Navigate to `src/main/resources/static/index.html`
   - Open in web browser

2. **Option 2: Through Spring Boot (Recommended)**
   - The application will automatically serve static files
   - Navigate to: http://localhost:8080/index.html

### Test User Accounts

The database comes pre-populated with test accounts:

#### Admin Account
- **Username:** admin
- **Password:** admin123
- **Role:** ADMIN
- **Access:** Full platform access, revenue tracking

#### Seller Accounts
1. **Tech Store**
   - **Username:** techstore
   - **Password:** seller123
   - **Role:** SELLER

2. **Fashion Hub**
   - **Username:** fashionhub
   - **Password:** seller123
   - **Role:** SELLER

3. **Book World**
   - **Username:** bookworld
   - **Password:** seller123
   - **Role:** SELLER

#### Buyer Accounts
1. **Username:** buyer1
   - **Password:** buyer123
   - **Role:** BUYER

2. **Username:** buyer2
   - **Password:** buyer123
   - **Role:** BUYER

## Testing the Application

### 1. User Registration and Login (UC001, UC002)

1. Navigate to http://localhost:8080/auth.html
2. Register a new account or login with existing credentials
3. Verify JWT token is returned and stored

### 2. Browse Products (UC004)

1. Navigate to http://localhost:8080/products.html
2. View all products
3. Use search functionality
4. Filter by price range

### 3. Add to Cart (UC005)

1. Click "Add to Cart" on any product
2. Navigate to cart page
3. Verify items are displayed correctly

### 4. Checkout Process (UC006)

1. In cart, enter shipping address
2. Select payment method (Credit Card or Cash on Delivery)
3. Click "Proceed to Checkout"
4. Verify order is created and commission is calculated

**This demonstrates:**
- **OrderManager** (GRASP Controller) orchestrating the process
- **CommissionService** (Strategy Pattern) calculating fees
- **PaymentFactory** (Factory Pattern) creating payment processor
- **NotificationService** (Observer Pattern) sending notifications

### 5. View Order History (UC011)

1. After placing an order, check order history
2. Track order status
3. View estimated delivery date

### 6. Submit Review (UC008 - Dual Rating)

1. Wait for order status to be "DELIVERED" (or update manually in database)
2. Submit review with both product and seller ratings
3. Verify ratings are updated separately

### 7. Request Return (UC009)

1. For delivered orders (within 7 days)
2. Request return with reason
3. Seller receives notification (Observer Pattern)
4. Seller can approve/reject return

### 8. Admin Functions

Login as admin and access:
- Platform revenue: http://localhost:8080/dashboard/admin/revenue
- All users: http://localhost:8080/dashboard/admin/users
- All orders: http://localhost:8080/dashboard/admin/orders
- All transactions: http://localhost:8080/dashboard/admin/transactions

## API Endpoints Reference

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login

### Products
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/search?keyword=` - Search products
- `GET /api/products/filter?minPrice=&maxPrice=` - Filter by price
- `POST /api/products` - Create product (Seller only)
- `PUT /api/products/{id}` - Update product (Owner only)
- `DELETE /api/products/{id}` - Delete product (Owner only)

### Cart
- `GET /api/cart?userId=` - Get user's cart
- `POST /api/cart/add` - Add to cart
- `DELETE /api/cart/{cartId}` - Remove from cart

### Orders
- `POST /api/orders/checkout` - Process checkout
- `GET /api/orders/track/{orderId}` - Track order
- `GET /api/orders/history?buyerId=` - Get order history
- `PUT /api/orders/{orderId}/status` - Update status (Seller)
- `POST /api/orders/{orderId}/cancel` - Cancel order
- `POST /api/orders/review` - Submit review
- `POST /api/orders/return` - Request return

### Dashboard
- `GET /api/dashboard/admin/revenue` - Platform revenue (Admin)
- `GET /api/dashboard/admin/users` - All users (Admin)
- `GET /api/dashboard/seller/earnings?sellerId=` - Seller earnings
- `POST /api/dashboard/returns/{returnId}/approve` - Approve return
- `POST /api/dashboard/returns/{returnId}/reject` - Reject return

## Design Patterns Verification

### 1. Singleton Pattern
**Location:** `DatabaseConnection.java`
**Verification:**
- Check that only one database connection instance exists
- Try to access getInstance() multiple times
- Verify it returns the same instance

### 2. Facade Pattern
**Location:** `BazaarFacade.java`
**Verification:**
- All controllers ONLY interact with BazaarFacade
- BazaarFacade internally coordinates multiple services
- Controllers never directly instantiate service classes

### 3. Strategy Pattern
**Location:** `CommissionService.java`
**Verification:**
- Different categories have different commission rates
- Commission calculation varies based on category
- Easy to add new categories with different rates

### 4. Observer Pattern
**Location:** `NotificationService.java`
**Verification:**
- When order is created, notifications are sent
- Multiple observers can be registered
- Order events trigger automatic notifications

### 5. Factory Pattern
**Location:** `PaymentFactory.java`
**Verification:**
- Pass payment method name to factory
- Factory returns appropriate payment processor
- Client code doesn't need to know concrete classes

### 6. GRASP - Information Expert
**Location:** `Category.java`
**Verification:**
- Category knows its commission rate
- Category calculates commission for products
- Encapsulates commission logic

### 7. GRASP - Controller
**Location:** `OrderManager.java`
**Verification:**
- Orchestrates checkout process
- Coordinates multiple services
- Maintains control flow without doing all work

## Troubleshooting

### Database Connection Issues

**Error:** "Access denied for user"
- Check MySQL username/password in `application.properties`
- Verify user has correct privileges

**Error:** "Unknown database 'bazaar_db'"
- Run the schema.sql file to create the database

### Application Won't Start

**Error:** "Port 8080 already in use"
- Change port in `application.properties`: `server.port=8081`

**Error:** "Could not find or load main class"
- Run `mvn clean install` again
- Check Java version is 17+

### Frontend Issues

**CORS Errors**
- Ensure Spring Boot app is running on port 8080
- Check `@CrossOrigin(origins = "*")` in controllers

**API calls failing**
- Verify backend is running
- Check browser console for errors
- Verify API_BASE_URL in `app.js`

## Development Tips

1. **Hot Reload**
   - Use Spring Boot DevTools (already included in pom.xml)
   - Changes to Java files auto-reload

2. **Database Inspection**
   - Use MySQL Workbench or command line
   - `mysql -u root -p bazaar_db`
   - Run queries to inspect data

3. **API Testing**
   - Use Postman or curl for API testing
   - Example: `curl http://localhost:8080/api/products`

4. **Logging**
   - Check console output for detailed logs
   - Debug level enabled for com.bazaar package

## Project Structure Summary

```
Bazaar/
├── src/main/java/com/bazaar/
│   ├── models/              # Entity classes
│   ├── controllers/         # REST endpoints (communicate via Facade)
│   ├── logic/              # Business logic with design patterns
│   └── db/                 # Data access layer (Repositories)
├── src/main/resources/
│   ├── static/             # Frontend (HTML, CSS, JS)
│   └── application.properties
├── database/
│   └── schema.sql          # Database schema
├── pom.xml                 # Maven configuration
└── README.md              # Project documentation
```

## Next Steps

1. Explore the codebase to understand design patterns
2. Test all 12 use cases
3. Review Javadoc comments explaining patterns
4. Try adding new features using existing patterns
5. Experiment with different commission rates

## Support

For questions or issues:
- Review the comprehensive README.md
- Check Javadoc comments in code
- Examine use case flows in project documentation

---

**Congratulations! Your Bazaar E-Commerce Platform is ready to use!** 🎉

