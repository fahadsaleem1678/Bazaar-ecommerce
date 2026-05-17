#!/bin/bash
# Script to show database storage for: Review Products
# Use Case: UC008

echo "=========================================="
echo "REVIEW DATA (Product & Seller Reviews)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show all reviews with product and seller ratings
SELECT 
    r.id AS 'Review ID',
    o.id AS 'Order ID',
    p.name AS 'Product',
    buyer.username AS 'Buyer',
    seller.username AS 'Seller',
    r.product_rating AS 'Product Rating',
    r.seller_rating AS 'Seller Rating',
    LEFT(r.comment, 50) AS 'Comment Preview',
    r.created_at AS 'Review Date'
FROM reviews r
JOIN orders o ON r.order_id = o.id
JOIN products p ON r.product_id = p.id
JOIN users buyer ON r.buyer_id = buyer.id
JOIN users seller ON r.seller_id = seller.id
ORDER BY r.created_at DESC;

-- Show average ratings by product
SELECT 
    p.id AS 'Product ID',
    p.name AS 'Product Name',
    COUNT(r.id) AS 'Total Reviews',
    ROUND(AVG(r.product_rating), 2) AS 'Avg Product Rating',
    p.product_rating AS 'Stored Avg Rating'
FROM products p
LEFT JOIN reviews r ON p.id = r.product_id
GROUP BY p.id, p.name, p.product_rating
HAVING COUNT(r.id) > 0
ORDER BY AVG(r.product_rating) DESC;

-- Show average ratings by seller
SELECT 
    u.id AS 'Seller ID',
    u.username AS 'Seller',
    COUNT(r.id) AS 'Total Reviews',
    ROUND(AVG(r.seller_rating), 2) AS 'Avg Seller Rating',
    u.seller_rating AS 'Stored Avg Rating'
FROM users u
LEFT JOIN reviews r ON u.id = r.seller_id
WHERE u.role = 'SELLER'
GROUP BY u.id, u.username, u.seller_rating
HAVING COUNT(r.id) > 0
ORDER BY AVG(r.seller_rating) DESC;

-- Show review statistics
SELECT 
    COUNT(*) AS 'Total Reviews',
    ROUND(AVG(product_rating), 2) AS 'Avg Product Rating',
    ROUND(AVG(seller_rating), 2) AS 'Avg Seller Rating',
    COUNT(DISTINCT product_id) AS 'Products Reviewed',
    COUNT(DISTINCT seller_id) AS 'Sellers Reviewed'
FROM reviews;

EOF

echo ""
echo "=========================================="
echo "This shows all review data (dual rating system)"
echo "Each review contains both product rating and seller rating"
echo "=========================================="

