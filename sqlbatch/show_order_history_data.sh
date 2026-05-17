#!/bin/bash
# Script to show database storage for: View Order History
# Use Case: UC011 (Automatically implemented by checkout)

echo "=========================================="
echo "ORDER HISTORY DATA (Buyer Order History)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show order history for all buyers
SELECT 
    o.id AS 'Order ID',
    u.id AS 'Buyer ID',
    u.username AS 'Buyer',
    o.status AS 'Status',
    o.total_amount AS 'Total (Rs)',
    o.payment_method AS 'Payment Method',
    o.created_at AS 'Order Date',
    COUNT(oi.id) AS 'Items Count'
FROM orders o
JOIN users u ON o.buyer_id = u.id
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id, u.id, u.username, o.status, o.total_amount, o.payment_method, o.created_at
ORDER BY o.created_at DESC;

-- Show order history grouped by buyer
SELECT 
    u.id AS 'Buyer ID',
    u.username AS 'Buyer',
    COUNT(o.id) AS 'Total Orders',
    SUM(o.total_amount) AS 'Total Spent (Rs)',
    AVG(o.total_amount) AS 'Avg Order Value (Rs)',
    MAX(o.created_at) AS 'Last Order Date'
FROM users u
JOIN orders o ON u.id = o.buyer_id
WHERE u.role = 'BUYER'
GROUP BY u.id, u.username
ORDER BY COUNT(o.id) DESC;

-- Show detailed order history with items
SELECT 
    o.id AS 'Order ID',
    u.username AS 'Buyer',
    o.created_at AS 'Order Date',
    o.status AS 'Status',
    GROUP_CONCAT(oi.product_name SEPARATOR ', ') AS 'Products',
    o.total_amount AS 'Total (Rs)'
FROM orders o
JOIN users u ON o.buyer_id = u.id
JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id, u.username, o.created_at, o.status, o.total_amount
ORDER BY o.created_at DESC
LIMIT 20;

-- Show order history statistics
SELECT 
    COUNT(*) AS 'Total Orders',
    COUNT(DISTINCT buyer_id) AS 'Unique Buyers',
    SUM(total_amount) AS 'Total Revenue (Rs)',
    AVG(total_amount) AS 'Avg Order Value (Rs)',
    MIN(created_at) AS 'First Order',
    MAX(created_at) AS 'Latest Order'
FROM orders;

EOF

echo ""
echo "=========================================="
echo "This shows all order history data"
echo "Each buyer can view their complete order history"
echo "=========================================="

