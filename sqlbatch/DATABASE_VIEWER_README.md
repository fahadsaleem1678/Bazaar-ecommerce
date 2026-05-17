# Database Storage Viewer Scripts

This directory (`sqlbatch/`) contains shell scripts to view database storage for all major use cases in the Bazaar e-commerce platform.

## 📋 Available Scripts

### Individual Use Case Scripts

1. **`show_product_listing_data.sh`** - Manage Product Listing (Edit/Remove)
   - Shows all products with seller information
   - Displays product count by seller
   - Use Case: UC003, UC004

2. **`show_cart_data.sh`** - Add to Cart (Backend Functionality)
   - Shows all cart items with user and product details
   - Displays cart summary by user
   - Use Case: UC005

3. **`show_checkout_payment_data.sh`** - Process Payment/Checkout (Order Receipts)
   - Shows all orders with payment details
   - Displays order items (detailed receipts)
   - Payment summary by payment method
   - Use Case: UC006

4. **`show_track_order_data.sh`** - Track Order (Status Tracking)
   - Shows all orders with tracking information
   - Order status distribution
   - Status timeline
   - Use Case: UC007

5. **`show_review_data.sh`** - Review Products
   - Shows all reviews with product and seller ratings
   - Average ratings by product
   - Average ratings by seller
   - Review statistics
   - Use Case: UC008

6. **`show_order_history_data.sh`** - View Order History
   - Shows order history for all buyers
   - Order history grouped by buyer
   - Detailed order history with items
   - Order history statistics
   - Use Case: UC011

7. **`show_account_settings_data.sh`** - Manage Account Settings
   - Shows all user account information
   - Account settings by role
   - Recently updated profiles
   - Seller account details
   - Buyer account details
   - Use Case: UC012

### Master Script

8. **`show_all_database_data.sh`** - Run All Scripts
   - Executes all individual scripts in sequence
   - Displays complete database overview

## 🚀 Usage

### Navigate to the sqlbatch folder

```bash
cd sqlbatch
```

### Run Individual Script

```bash
./show_product_listing_data.sh
./show_cart_data.sh
./show_checkout_payment_data.sh
./show_track_order_data.sh
./show_review_data.sh
./show_order_history_data.sh
./show_account_settings_data.sh
```

### Run All Scripts at Once

```bash
./show_all_database_data.sh
```

### Or run from the main Bazaar folder

```bash
cd sqlbatch && ./show_all_database_data.sh
```

## ⚙️ Requirements

- MySQL database must be running
- Database name: `bazaar_db`
- MySQL user: `root`
- MySQL password: `root`
- Scripts must be executable (already set)

## 📊 Database Tables Used

- **users** - User accounts and profiles
- **products** - Product listings
- **categories** - Product categories
- **cart** - Shopping cart items
- **orders** - Order records
- **order_items** - Individual items in orders
- **reviews** - Product and seller reviews
- **transactions** - Payment transactions
- **return_requests** - Return/refund requests

## 🔧 Customization

To change database credentials, edit each script and modify:
```bash
mysql -u root -proot -D bazaar_db
```

Replace `root` and `proot` with your MySQL username and password.

## 📝 Notes

- All scripts output formatted tables showing relevant database data
- Scripts are read-only (no data modification)
- Output includes timestamps, IDs, and calculated fields
- Some scripts show aggregated statistics and summaries

## 🐛 Troubleshooting

If you get "Permission denied" error:
```bash
chmod +x show_*.sh
```

If you get "mysql: command not found":
- Ensure MySQL client is installed and in PATH
- On macOS: `brew install mysql-client`
- On Linux: `sudo apt-get install mysql-client`

If connection fails:
- Verify MySQL server is running: `mysqladmin -u root -p status`
- Check database exists: `mysql -u root -p -e "SHOW DATABASES;"`
- Verify credentials in scripts match your MySQL setup

