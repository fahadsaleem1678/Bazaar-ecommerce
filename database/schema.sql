-- Bazaar E-Commerce Platform - Database Schema
-- MySQL Database

-- Create database
CREATE DATABASE IF NOT EXISTS bazaar_db;
USE bazaar_db;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS return_requests;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- ==================== USERS TABLE ====================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'SELLER', 'BUYER') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone_number VARCHAR(20),
    seller_rating DOUBLE DEFAULT 0.0,
    total_reviews INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- ==================== CATEGORIES TABLE ====================
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    commission_rate DOUBLE NOT NULL DEFAULT 5.0,
    INDEX idx_name (name)
);

-- ==================== PRODUCTS TABLE ====================
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    seller_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DOUBLE NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    image_url VARCHAR(500),
    product_rating DOUBLE DEFAULT 0.0,
    total_reviews INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    INDEX idx_seller (seller_id),
    INDEX idx_category (category_id),
    INDEX idx_name (name),
    INDEX idx_price (price)
);

-- ==================== CART TABLE ====================
CREATE TABLE cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_product (user_id, product_id),
    INDEX idx_user (user_id)
);

-- ==================== ORDERS TABLE ====================
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    buyer_id BIGINT NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURNED') NOT NULL DEFAULT 'PENDING',
    total_amount DOUBLE NOT NULL,
    commission_amount DOUBLE NOT NULL,
    seller_amount DOUBLE NOT NULL,
    shipping_address VARCHAR(500) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    estimated_delivery TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_buyer (buyer_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
);

-- ==================== ORDER_ITEMS TABLE ====================
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    quantity INT NOT NULL,
    price DOUBLE NOT NULL,
    commission_rate DOUBLE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_order (order_id),
    INDEX idx_seller (seller_id)
);

-- ==================== REVIEWS TABLE ====================
CREATE TABLE reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    product_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    product_rating INT NOT NULL CHECK (product_rating BETWEEN 1 AND 5),
    seller_rating INT NOT NULL CHECK (seller_rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_product (product_id),
    INDEX idx_seller (seller_id),
    INDEX idx_buyer (buyer_id)
);

-- ==================== RETURN_REQUESTS TABLE ====================
CREATE TABLE return_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    reason TEXT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_buyer (buyer_id),
    INDEX idx_seller (seller_id),
    INDEX idx_status (status)
);

-- ==================== TRANSACTIONS TABLE ====================
CREATE TABLE transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    total_amount DOUBLE NOT NULL,
    commission_amount DOUBLE NOT NULL,
    seller_amount DOUBLE NOT NULL,
    type ENUM('SALE', 'REFUND', 'COMMISSION') NOT NULL DEFAULT 'SALE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_order (order_id),
    INDEX idx_seller (seller_id),
    INDEX idx_type (type),
    INDEX idx_created (created_at)
);

-- ==================== INSERT INITIAL DATA ====================

-- Insert Categories with Commission Rates (Information Expert - GRASP)
INSERT INTO categories (name, description, commission_rate) VALUES
('Electronics', 'Electronic devices and gadgets', 5.0),
('Fashion', 'Clothing, shoes, and accessories', 8.0),
('Home & Garden', 'Home decor and gardening supplies', 6.0),
('Books', 'Physical and digital books', 3.0),
('Sports & Outdoors', 'Sports equipment and outdoor gear', 7.0),
('Toys & Games', 'Toys, games, and hobbies', 6.5),
('Health & Beauty', 'Health and beauty products', 8.5),
('Automotive', 'Car parts and accessories', 5.5);

-- Insert Admin User
INSERT INTO users (username, email, password, role, full_name, address, phone_number) VALUES
('admin', 'admin@bazaar.pk', 'admin123', 'ADMIN', 'Ahmed Ali', 'Plot 15, Block 5, Clifton, Karachi', '0300-1234567');

-- Insert Sample Sellers
INSERT INTO users (username, email, password, role, full_name, address, phone_number, seller_rating) VALUES
('techstore', 'tech@techstore.pk', 'seller123', 'SELLER', 'TechZone Pakistan', 'Shop 42, Hafeez Centre, Gulberg III, Lahore', '0301-2345678', 4.5),
('fashionhub', 'info@fashionhub.pk', 'seller123', 'SELLER', 'Fashion Hub Pakistan', 'Ground Floor, Dolmen Mall, Clifton, Karachi', '0302-3456789', 4.8),
('bookworld', 'contact@bookworld.pk', 'seller123', 'SELLER', 'Book World Pakistan', 'Shop 12, F-7 Markaz, Islamabad', '0303-4567890', 4.6);

-- Insert Sample Buyers
INSERT INTO users (username, email, password, role, full_name, address, phone_number) VALUES
('buyer1', 'ahmed.hassan@gmail.com', 'buyer123', 'BUYER', 'Ahmed Hassan', 'House 45, Street 7, DHA Phase 5, Karachi', '0304-5678901'),
('buyer2', 'fatima.ali@yahoo.com', 'buyer123', 'BUYER', 'Fatima Ali', 'Apartment 302, Block B, Model Town, Lahore', '0305-6789012'),
('buyer3', 'muhammad.khan@hotmail.com', 'buyer123', 'BUYER', 'Muhammad Khan', 'House 23, Sector F-8/2, Islamabad', '0306-7890123');

-- Insert Sample Products

-- Electronics Products (Seller: techstore, seller_id: 2)
INSERT INTO products (seller_id, category_id, name, description, price, stock_quantity, image_url, product_rating) VALUES
(2, 1, 'Wireless Bluetooth Headphones', 'High-quality over-ear headphones with active noise cancellation', 4500.00, 50, 'assets/images/products/WirelessBluetoothHeadphones.webp', 4.5),
(2, 1, 'Smart Watch Series 5', 'Fitness tracking smartwatch with heart rate monitor', 12500.00, 30, 'assets/images/products/SmartWatchSeries5.jpg', 4.7),
(2, 1, 'Laptop Ultrabook 15"', '15-inch laptop with Intel i7, 16GB RAM, 512GB SSD', 185000.00, 15, 'assets/images/products/Laptop Ultrabook 15 Inch.jpg', 4.8),
(2, 1, 'Wireless Mouse', 'Ergonomic wireless mouse with precision tracking', 1500.00, 100, 'assets/images/products/Wireless Mouse.webp', 4.3),
(2, 1, 'Samsung Galaxy A54', '128GB, 8GB RAM, Triple Camera, 5G Ready', 85000.00, 25, 'assets/images/products/Samsung Galaxy A54.jpg', 4.6),
(2, 1, 'Power Bank 20000mAh', 'Fast charging power bank with USB-C and wireless charging', 3500.00, 80, 'assets/images/products/Power Bank 20000mAh .png', 4.4);

-- Fashion Products (Seller: fashionhub, seller_id: 3)
INSERT INTO products (seller_id, category_id, name, description, price, stock_quantity, image_url, product_rating) VALUES
(3, 2, 'Classic Denim Jeans', 'Comfortable blue denim jeans, available in multiple sizes', 3500.00, 80, 'assets/images/products/Classic Denim Jeans.webp', 4.4),
(3, 2, 'Leather Jacket', 'Genuine leather jacket with modern design', 12000.00, 25, 'assets/images/products/Leather Jacket.avif', 4.6),
(3, 2, 'Running Shoes', 'Lightweight running shoes with excellent cushioning', 5500.00, 60, 'assets/images/products/Running Shoes.jpg', 4.5),
(3, 2, 'Casual T-Shirt Pack (5)', 'Pack of 5 premium cotton t-shirts', 2500.00, 120, 'assets/images/products/Casual T-Shirt Pack (5).webp', 4.2),
(3, 2, 'Kurta Shalwar Set', 'Traditional Pakistani kurta shalwar in premium fabric', 4500.00, 45, 'assets/images/products/Kurta Shalwar Set.webp', 4.7),
(3, 2, 'Leather Sandals', 'Comfortable leather sandals for men and women', 2800.00, 70, 'assets/images/products/Leather Sandals.webp', 4.3);

-- Books (Seller: bookworld, seller_id: 4)
INSERT INTO products (seller_id, category_id, name, description, price, stock_quantity, image_url, product_rating) VALUES
(4, 4, 'Design Patterns: Elements of Reusable OOP', 'Classic book on software design patterns by Gang of Four', 3500.00, 40, 'assets/images/products/Design Patterns- Elements of Reusable OOS.jpg', 4.9),
(4, 4, 'Clean Code', 'A Handbook of Agile Software Craftsmanship by Robert Martin', 2800.00, 35, 'assets/images/products/Clean Code.jpeg', 4.8),
(4, 4, 'The Pragmatic Programmer', 'Your Journey to Mastery', 3200.00, 30, 'assets/images/products/The Pragmatic Programmer.webp', 4.7),
(4, 4, 'Introduction to Algorithms', 'Comprehensive guide to algorithms and data structures', 5500.00, 20, 'assets/images/products/Introduction to Algorithms.jpeg', 4.9),
(4, 4, 'Pakistan: A Hard Country', 'In-depth analysis of Pakistan by Anatol Lieven', 1800.00, 25, 'assets/images/products/Pakistan- A Hard Country.jpg', 4.6),
(4, 4, 'Urdu Poetry Collection', 'Classic collection of Urdu poetry by renowned poets', 1200.00, 50, 'assets/images/products/Urdu Poetry.jpeg', 4.8);

-- Home & Garden Products
INSERT INTO products (seller_id, category_id, name, description, price, stock_quantity, image_url, product_rating) VALUES
(2, 3, 'LED Desk Lamp', 'Adjustable LED desk lamp with touch control', 1800.00, 75, 'assets/images/products/LED Desk Lamp.jpg', 4.4),
(3, 3, 'Decorative Throw Pillows (Set of 4)', 'Soft decorative pillows for couch or bed', 2200.00, 90, 'assets/images/products/Decorative Throw Pillows (Set of 4).jpg', 4.1),
(2, 3, 'Pakistani Handmade Rug', 'Traditional handwoven rug 6x4 feet', 15000.00, 15, 'assets/images/products/Pakistani Handmade Rug.jpg', 4.7),
(3, 3, 'Ceramic Dinner Set (20 pieces)', 'Beautiful ceramic dinner set for family', 4500.00, 30, 'assets/images/products/Ceramic Dinner Set (20 pieces).jpeg', 4.5),
(2, 3, 'Wall Clock Traditional Design', 'Elegant wall clock with traditional Pakistani design', 2500.00, 40, 'assets/images/products/Wall Clock Traditional Design.webp', 4.3);

COMMIT;

-- Display Summary
SELECT 'Database setup complete!' AS status;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_products FROM products;
SELECT COUNT(*) AS total_categories FROM categories;

