# Running Multiple Instances (Buyer & Seller)

This guide explains how to run the Bazaar application on two different ports so you can test buyer and seller functionality simultaneously without session conflicts.

## Quick Start

### Option 1: Using the Scripts (Easiest)

**Terminal 1 - Buyer Instance (Port 8080):**
```bash
./run-buyer.sh
```
Access at: http://localhost:8080

**Terminal 2 - Seller Instance (Port 8081):**
```bash
./run-seller.sh
```
Access at: http://localhost:8081

**Terminal 3 - Seller Instance 2 (Port 8082):**
```bash
./run-seller2.sh
```
Access at: http://localhost:8082

### Option 2: Using Maven Commands

**Terminal 1 - Buyer Instance:**
```bash
mvn spring-boot:run
```
Runs on port 8080 (default)

**Terminal 2 - Seller Instance:**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```
Runs on port 8081

### Option 3: Using Java Directly

**Terminal 1 - Buyer Instance:**
```bash
mvn clean package
java -jar target/bazaar-1.0.0.jar
```

**Terminal 2 - Seller Instance:**
```bash
java -jar target/bazaar-1.0.0.jar --server.port=8081
```

## Usage

1. **Start Buyer Instance** (Terminal 1):
   - Port: 8080
   - URL: http://localhost:8080
   - Login as: buyer1 / buyer123 (or any buyer account)

2. **Start Seller Instance** (Terminal 2):
   - Port: 8081
   - URL: http://localhost:8081
   - Login as: techstore / seller123 (or any seller account)

3. **Start Seller Instance 2** (Terminal 3 - Optional):
   - Port: 8082
   - URL: http://localhost:8082
   - Login as: fashionhub / seller123 (or any seller account)

4. **Test Simultaneously:**
   - Buyer can browse products, add to cart, checkout on port 8080
   - Seller 1 can manage products, view orders, update status on port 8081
   - Seller 2 can manage products, view orders, update status on port 8082
   - All sessions are completely independent

## Benefits

✅ **No Session Conflicts**: Each instance has its own session storage
✅ **Independent Testing**: Test buyer and seller flows simultaneously
✅ **Easy Comparison**: See both sides of the platform side-by-side
✅ **No Refresh Issues**: Each browser tab maintains its own session

## Sample Accounts

**Buyers:**
- Username: `buyer1`, Password: `buyer123`
- Username: `buyer2`, Password: `buyer123`
- Username: `buyer3`, Password: `buyer123`

**Sellers:**
- Username: `techstore`, Password: `seller123`
- Username: `fashionhub`, Password: `seller123`
- Username: `bookworld`, Password: `seller123`

**Admin:**
- Username: `admin`, Password: `admin123`

## Notes

- Both instances share the same database (bazaar_db)
- Changes made by one instance are immediately visible to the other
- Each instance has its own JWT tokens and session storage
- API calls are automatically routed to the correct port based on the page URL

## Troubleshooting

**Port already in use?**
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9

# Kill process on port 8081
lsof -ti:8081 | xargs kill -9

# Kill process on port 8082
lsof -ti:8082 | xargs kill -9
```

**Can't access the application?**
- Make sure MySQL is running
- Check that all instances started successfully
- Verify ports 8080, 8081, and 8082 are not blocked by firewall

