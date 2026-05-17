#!/bin/bash
# Script to show database storage for: Manage Account Settings
# Use Case: UC012

echo "=========================================="
echo "ACCOUNT SETTINGS DATA (User Profiles)"
echo "=========================================="
echo ""

mysql -u root -proot -D bazaar_db 2>/dev/null << EOF

-- Show all user account information
SELECT 
    u.id AS 'User ID',
    u.username AS 'Username',
    u.email AS 'Email',
    u.role AS 'Role',
    u.full_name AS 'Full Name',
    u.address AS 'Address',
    u.phone_number AS 'Phone',
    u.seller_rating AS 'Seller Rating',
    u.total_reviews AS 'Total Reviews',
    u.created_at AS 'Account Created',
    u.updated_at AS 'Last Updated'
FROM users u
ORDER BY u.role, u.created_at DESC;

-- Show account settings by role
SELECT 
    role AS 'Role',
    COUNT(*) AS 'Total Users',
    COUNT(CASE WHEN address IS NOT NULL THEN 1 END) AS 'Users with Address',
    COUNT(CASE WHEN phone_number IS NOT NULL THEN 1 END) AS 'Users with Phone',
    AVG(seller_rating) AS 'Avg Seller Rating'
FROM users
GROUP BY role
ORDER BY role;

-- Show recently updated profiles
SELECT 
    u.id AS 'User ID',
    u.username AS 'Username',
    u.role AS 'Role',
    u.full_name AS 'Full Name',
    u.email AS 'Email',
    u.address AS 'Address',
    u.phone_number AS 'Phone',
    u.updated_at AS 'Last Updated',
    TIMESTAMPDIFF(DAY, u.created_at, u.updated_at) AS 'Days Since Created'
FROM users u
WHERE u.updated_at > u.created_at
ORDER BY u.updated_at DESC
LIMIT 20;

-- Show seller account details
SELECT 
    u.id AS 'Seller ID',
    u.username AS 'Username',
    u.full_name AS 'Store Name',
    u.email AS 'Email',
    u.address AS 'Store Address',
    u.phone_number AS 'Contact',
    u.seller_rating AS 'Rating',
    u.total_reviews AS 'Reviews',
    COUNT(p.id) AS 'Products Listed'
FROM users u
LEFT JOIN products p ON u.id = p.seller_id
WHERE u.role = 'SELLER'
GROUP BY u.id, u.username, u.full_name, u.email, u.address, u.phone_number, u.seller_rating, u.total_reviews
ORDER BY u.seller_rating DESC;

-- Show buyer account details
SELECT 
    u.id AS 'Buyer ID',
    u.username AS 'Username',
    u.full_name AS 'Full Name',
    u.email AS 'Email',
    u.address AS 'Shipping Address',
    u.phone_number AS 'Phone',
    COUNT(o.id) AS 'Total Orders',
    SUM(o.total_amount) AS 'Total Spent (Rs)'
FROM users u
LEFT JOIN orders o ON u.id = o.buyer_id
WHERE u.role = 'BUYER'
GROUP BY u.id, u.username, u.full_name, u.email, u.address, u.phone_number
ORDER BY COUNT(o.id) DESC;

EOF

echo ""
echo "=========================================="
echo "This shows all account settings data"
echo "Users can update: email, full_name, address, phone_number, password"
echo "=========================================="

