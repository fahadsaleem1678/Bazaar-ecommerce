#!/bin/bash
# Script to show database storage for: Process Payment/Checkout (Pop receipt)
# Use Case: UC006

echo "=========================================="
echo "CHECKOUT & PAYMENT DATA (Order Receipts)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show all orders (receipts) with payment details
SELECT 
    o.id AS 'Order ID',
    u.username AS 'Buyer',
    o.status AS 'Status',
    o.payment_method AS 'Payment Method',
    o.total_amount AS 'Total (Rs)',
    o.commission_amount AS 'Commission (Rs)',
    o.seller_amount AS 'Seller Earnings (Rs)',
    o.shipping_address AS 'Shipping Address',
    o.created_at AS 'Order Date',
    o.estimated_delivery AS 'Est. Delivery'
FROM orders o
JOIN users u ON o.buyer_id = u.id
ORDER BY o.created_at DESC;

-- Show order items for each order (detailed receipt)
SELECT 
    o.id AS 'Order ID',
    oi.product_name AS 'Product',
    oi.quantity AS 'Qty',
    oi.price AS 'Unit Price (Rs)',
    (oi.quantity * oi.price) AS 'Subtotal (Rs)',
    oi.commission_rate AS 'Commission %',
    u.username AS 'Seller'
FROM orders o
JOIN order_items oi ON o.id = oi.order_id
JOIN users u ON oi.seller_id = u.id
ORDER BY o.id DESC, oi.id;

-- Show payment summary by payment method
SELECT 
    payment_method AS 'Payment Method',
    COUNT(*) AS 'Total Orders',
    SUM(total_amount) AS 'Total Revenue (Rs)',
    AVG(total_amount) AS 'Avg Order Value (Rs)'
FROM orders
GROUP BY payment_method
ORDER BY COUNT(*) DESC;

-- Show recent orders (last 10) - Receipt format
SELECT 
    o.id AS 'Order ID',
    u.username AS 'Buyer',
    o.status AS 'Status',
    o.payment_method AS 'Payment Method',
    o.total_amount AS 'Total (Rs)',
    o.created_at AS 'Order Date'
FROM orders o
JOIN users u ON o.buyer_id = u.id
ORDER BY o.created_at DESC
LIMIT 10;

EOF

echo ""
echo "=========================================="
echo "This shows all checkout/payment data (order receipts)"
echo "Each order represents a completed checkout with payment confirmation"
echo "=========================================="

