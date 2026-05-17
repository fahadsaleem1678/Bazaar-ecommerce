#!/bin/bash
# Script to show database storage for: Add to Cart (Backend functionality)
# Use Case: UC005

echo "=========================================="
echo "CART DATA (Add to Cart Functionality)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show all cart items with user and product details
SELECT 
    c.id AS 'Cart ID',
    u.username AS 'Buyer Username',
    u.full_name AS 'Buyer Name',
    p.name AS 'Product Name',
    c.quantity AS 'Quantity',
    p.price AS 'Unit Price (Rs)',
    (c.quantity * p.price) AS 'Subtotal (Rs)',
    c.added_at AS 'Added to Cart'
FROM cart c
JOIN users u ON c.user_id = u.id
JOIN products p ON c.product_id = p.id
ORDER BY c.added_at DESC;

-- Show cart summary by user
SELECT 
    u.id AS 'User ID',
    u.username AS 'Buyer',
    COUNT(c.id) AS 'Items in Cart',
    SUM(c.quantity) AS 'Total Quantity',
    SUM(c.quantity * p.price) AS 'Cart Total (Rs)'
FROM users u
LEFT JOIN cart c ON u.id = c.user_id
LEFT JOIN products p ON c.product_id = p.id
WHERE u.role = 'BUYER'
GROUP BY u.id, u.username
HAVING COUNT(c.id) > 0
ORDER BY SUM(c.quantity * p.price) DESC;

-- Show cart items count
SELECT 
    COUNT(*) AS 'Total Cart Items',
    COUNT(DISTINCT user_id) AS 'Active Buyers with Cart',
    SUM(quantity) AS 'Total Items in All Carts'
FROM cart;

EOF

echo ""
echo "=========================================="
echo "This shows all cart data stored when buyers add items to cart"
echo "=========================================="

