#!/bin/bash

# Bazaar MySQL Setup Script (No Sudo Required)

echo "=========================================="
echo "Setting up MySQL for Bazaar Platform"
echo "=========================================="

# Try to connect with different password options
echo "Attempting to connect to MySQL..."

# Try with no password first
mysql -u root -e "SELECT 1;" 2>/dev/null
if [ $? -eq 0 ]; then
    echo "✅ Connected with no password"
    PASSWORD=""
else
    # Try with password 'root'
    mysql -u root -proot -e "SELECT 1;" 2>/dev/null
    if [ $? -eq 0 ]; then
        echo "✅ Connected with password 'root'"
        PASSWORD="root"
    else
        echo "❌ Cannot connect to MySQL"
        echo ""
        echo "Please set your MySQL root password manually:"
        echo "1. Run: mysql.server stop"
        echo "2. Run: mysql.server start --skip-grant-tables"
        echo "3. Run: mysql -u root"
        echo "4. In MySQL: ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';"
        echo "5. Run: mysql.server restart"
        exit 1
    fi
fi

# Create database and import schema
echo ""
echo "Creating database..."
if [ -z "$PASSWORD" ]; then
    mysql -u root -e "CREATE DATABASE IF NOT EXISTS bazaar_db;"
    mysql -u root -e "GRANT ALL PRIVILEGES ON bazaar_db.* TO 'root'@'localhost';"
else
    mysql -u root -p$PASSWORD -e "CREATE DATABASE IF NOT EXISTS bazaar_db;"
    mysql -u root -p$PASSWORD -e "GRANT ALL PRIVILEGES ON bazaar_db.* TO 'root'@'localhost';"
fi

echo "Importing schema..."
if [ -z "$PASSWORD" ]; then
    mysql -u root bazaar_db < database/schema.sql
else
    mysql -u root -p$PASSWORD bazaar_db < database/schema.sql
fi

echo ""
echo "Verifying tables..."
if [ -z "$PASSWORD" ]; then
    mysql -u root -e "USE bazaar_db; SHOW TABLES;"
else
    mysql -u root -p$PASSWORD -e "USE bazaar_db; SHOW TABLES;"
fi

echo ""
echo "=========================================="
echo "✅ MySQL setup complete!"
echo "=========================================="
echo "Database: bazaar_db"
echo "Username: root"
echo "Password: root"
echo ""
echo "You can now run: mvn spring-boot:run"
echo "=========================================="



