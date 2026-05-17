# Bazaar E-Commerce Platform - User Credentials

## 🔐 All User Accounts

### 👥 BUYER Accounts

| Username | Password | Full Name | Email |
|----------|----------|-----------|-------|
| buyer1 | buyer123 | Ahmed Hassan | ahmed.hassan@gmail.com |
| buyer2 | buyer123 | Fatima Ali | fatima.ali@yahoo.com |
| buyer3 | buyer123 | Muhammad Khan | muhammad.khan@hotmail.com |
| testbuyer | test123 | Test Buyer | testbuyer@test.com |

**Total Buyers:** 4

---

### 🏪 SELLER Accounts

| Username | Password | Full Name | Email | Products Listed |
|----------|----------|-----------|-------|----------------|
| techstore | seller123 | TechZone Pakistan | tech@techstore.pk | 10 products |
| fashionhub | seller123 | Fashion Hub Pakistan | info@fashionhub.pk | 8 products |
| bookworld | seller123 | Book World Pakistan | contact@bookworld.pk | 6 products |

**Total Sellers:** 3

**Seller Details:**
- **techstore**: Electronics products (Headphones, Smart Watch, Laptop, etc.)
- **fashionhub**: Fashion products (Jeans, Jackets, Shoes, etc.)
- **bookworld**: Books (Programming books, Urdu Poetry, etc.)

---

### 👨‍💼 ADMIN Account

| Username | Password | Full Name | Email | Access Level |
|----------|----------|-----------|-------|--------------|
| **admin** | **admin123** | Ahmed Ali | admin@bazaar.pk | Full Platform Access |

**Total Admins:** 1

**Admin Capabilities:**
- View all users (Buyers, Sellers, Admins)
- Manage user accounts
- View all orders across the platform
- Generate system-wide reports
- View all transactions
- Manage categories and commission rates

---

## 🚀 Quick Login Guide

### For Testing Buyer Functionality:
```
Username: buyer1
Password: buyer123
URL: http://localhost:8080
```

### For Testing Seller Functionality:
```
Username: techstore
Password: seller123
URL: http://localhost:8081 (or 8082 for second seller instance)
```

### For Testing Admin Functionality:
```
Username: admin
Password: admin123
URL: http://localhost:8080
Access: Full platform administration
```

---

## 📝 Notes

- All passwords are stored as **plain text** (for development/testing purposes)
- All accounts share the same database (`bazaar_db`)
- Each user can only access features based on their role:
  - **BUYER**: Can browse, add to cart, checkout, track orders, review products
  - **SELLER**: Can manage products, view orders, approve/reject returns, view earnings
  - **ADMIN**: Can manage users, view all orders, generate reports

---

## 🔄 Multiple Instance Testing

You can run multiple instances simultaneously:

**Terminal 1 - Buyer Instance:**
```bash
./run-buyer.sh
# Port: 8080
# Login as: buyer1 / buyer123
```

**Terminal 2 - Seller Instance 1:**
```bash
./run-seller.sh
# Port: 8081
# Login as: techstore / seller123
```

**Terminal 3 - Seller Instance 2:**
```bash
./run-seller2.sh
# Port: 8082
# Login as: fashionhub / seller123
```

---

## ⚠️ Security Note

**These credentials are for development/testing only!**
- Passwords are not encrypted
- Do not use these credentials in production
- Change all passwords before deploying to production

