#!/bin/bash
# Script to show database storage for: Track Order
# Use Case: UC007 (Automatically implemented by checkout)

echo "=========================================="
echo "TRACK ORDER DATA (Order Status Tracking)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show all orders with tracking information
SELECT 
    o.id AS 'Order ID',
    u.username AS 'Buyer',
    o.status AS 'Current Status',
    o.created_at AS 'Order Placed',
    o.updated_at AS 'Last Updated',
    o.estimated_delivery AS 'Est. Delivery',
    CASE 
        WHEN o.status = 'PENDING' THEN 'Order Placed'
        WHEN o.status = 'CONFIRMED' THEN 'Payment Confirmed'
        WHEN o.status = 'PROCESSING' THEN 'Being Prepared'
        WHEN o.status = 'SHIPPED' THEN 'Dispatched'
        WHEN o.status = 'DELIVERED' THEN 'Delivered'
        WHEN o.status = 'CANCELLED' THEN 'Cancelled'
        WHEN o.status = 'RETURNED' THEN 'Returned'
        ELSE o.status
    END AS 'Status Description',
    TIMESTAMPDIFF(DAY, o.created_at, NOW()) AS 'Days Since Order'
FROM orders o
JOIN users u ON o.buyer_id = u.id
ORDER BY o.created_at DESC;

-- Show order status distribution
SELECT 
    status AS 'Order Status',
    COUNT(*) AS 'Count',
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM orders), 2) AS 'Percentage %'
FROM orders
GROUP BY status
ORDER BY COUNT(*) DESC;

-- Show orders by status timeline
SELECT 
    o.id AS 'Order ID',
    o.status AS 'Status',
    o.created_at AS 'Order Date',
    o.updated_at AS 'Status Updated',
    TIMESTAMPDIFF(HOUR, o.created_at, o.updated_at) AS 'Hours to Update'
FROM orders o
ORDER BY o.id DESC
LIMIT 20;

EOF

echo ""
echo "=========================================="
echo "This shows all order tracking data"
echo "Status changes are tracked via updated_at timestamp"
echo "=========================================="

