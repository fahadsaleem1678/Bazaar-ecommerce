#!/bin/bash
# Script to show database storage for: Manage Product Listing (Edit/Remove)
# Use Case: UC003, UC004

echo "=========================================="
echo "PRODUCT LISTING DATA (Manage Products)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show all products with seller information
SELECT 
    p.id AS 'Product ID',
    p.name AS 'Product Name',
    u.username AS 'Seller Username',
    u.full_name AS 'Seller Name',
    c.name AS 'Category',
    p.price AS 'Price (Rs)',
    p.stock_quantity AS 'Stock',
    p.product_rating AS 'Rating',
    p.image_url AS 'Image URL',
    p.created_at AS 'Created',
    p.updated_at AS 'Last Updated'
FROM products p
JOIN users u ON p.seller_id = u.id
JOIN categories c ON p.category_id = c.id
ORDER BY p.created_at DESC;

-- Show product count by seller
SELECT 
    u.username AS 'Seller',
    COUNT(p.id) AS 'Total Products',
    SUM(p.stock_quantity) AS 'Total Stock',
    AVG(p.product_rating) AS 'Avg Rating'
FROM users u
LEFT JOIN products p ON u.id = p.seller_id
WHERE u.role = 'SELLER'
GROUP BY u.id, u.username
ORDER BY COUNT(p.id) DESC;

EOF

echo ""
echo "=========================================="
echo "This shows all products that can be managed (edited/removed) by sellers"
echo "=========================================="

