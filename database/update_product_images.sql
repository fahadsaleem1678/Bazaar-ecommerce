-- Update Product Images to use actual image files
-- Run this after schema.sql to update existing products

USE bazaar_db;

-- Electronics Products
UPDATE products SET image_url = 'assets/images/products/WirelessBluetoothHeadphones.webp' WHERE name = 'Wireless Bluetooth Headphones';
UPDATE products SET image_url = 'assets/images/products/SmartWatchSeries5.jpg' WHERE name = 'Smart Watch Series 5';
UPDATE products SET image_url = 'assets/images/products/Laptop Ultrabook 15 Inch.jpg' WHERE name = 'Laptop Ultrabook 15"';
UPDATE products SET image_url = 'assets/images/products/Wireless Mouse.webp' WHERE name = 'Wireless Mouse';
UPDATE products SET image_url = 'assets/images/products/Samsung Galaxy A54.jpg' WHERE name = 'Samsung Galaxy A54';
UPDATE products SET image_url = 'assets/images/products/Power Bank 20000mAh .png' WHERE name = 'Power Bank 20000mAh';

-- Fashion Products
UPDATE products SET image_url = 'assets/images/products/Classic Denim Jeans.webp' WHERE name = 'Classic Denim Jeans';
UPDATE products SET image_url = 'assets/images/products/Leather Jacket.avif' WHERE name = 'Leather Jacket';
UPDATE products SET image_url = 'assets/images/products/Running Shoes.jpg' WHERE name = 'Running Shoes';
UPDATE products SET image_url = 'assets/images/products/Casual T-Shirt Pack (5).webp' WHERE name = 'Casual T-Shirt Pack (5)';
UPDATE products SET image_url = 'assets/images/products/Kurta Shalwar Set.webp' WHERE name = 'Kurta Shalwar Set';
UPDATE products SET image_url = 'assets/images/products/Leather Sandals.webp' WHERE name = 'Leather Sandals';

-- Books
UPDATE products SET image_url = 'assets/images/products/Design Patterns- Elements of Reusable OOS.jpg' WHERE name = 'Design Patterns: Elements of Reusable OOP';
UPDATE products SET image_url = 'assets/images/products/Clean Code.jpeg' WHERE name = 'Clean Code';
UPDATE products SET image_url = 'assets/images/products/The Pragmatic Programmer.webp' WHERE name = 'The Pragmatic Programmer';
UPDATE products SET image_url = 'assets/images/products/Introduction to Algorithms.jpeg' WHERE name = 'Introduction to Algorithms';
UPDATE products SET image_url = 'assets/images/products/Pakistan- A Hard Country.jpg' WHERE name = 'Pakistan: A Hard Country';
UPDATE products SET image_url = 'assets/images/products/Urdu Poetry.jpeg' WHERE name = 'Urdu Poetry Collection';

-- Home & Garden Products
UPDATE products SET image_url = 'assets/images/products/LED Desk Lamp.jpg' WHERE name = 'LED Desk Lamp';
UPDATE products SET image_url = 'assets/images/products/Decorative Throw Pillows (Set of 4).jpg' WHERE name = 'Decorative Throw Pillows (Set of 4)';
UPDATE products SET image_url = 'assets/images/products/Pakistani Handmade Rug.jpg' WHERE name = 'Pakistani Handmade Rug';
UPDATE products SET image_url = 'assets/images/products/Ceramic Dinner Set (20 pieces).jpeg' WHERE name = 'Ceramic Dinner Set (20 pieces)';
UPDATE products SET image_url = 'assets/images/products/Wall Clock Traditional Design.webp' WHERE name = 'Wall Clock Traditional Design';

SELECT 'Product images updated successfully!' AS status;
SELECT name, image_url FROM products ORDER BY id;

