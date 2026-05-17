#!/bin/bash

# Bazaar MySQL Setup Script

echo "=========================================="
echo "Setting up MySQL for Bazaar Platform"
echo "=========================================="

# Stop MySQL if running
echo "Stopping MySQL service..."
brew services stop mysql
sleep 2

# Start MySQL in safe mode (skip password check)
echo "Starting MySQL in safe mode..."
sudo mysqld_safe --skip-grant-tables --skip-networking &
MYSQL_PID=$!
sleep 5

# Connect and set root password
echo "Setting root password to 'root'..."
mysql -u root <<EOF
FLUSH PRIVILEGES;
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
CREATE DATABASE IF NOT EXISTS bazaar_db;
GRANT ALL PRIVILEGES ON bazaar_db.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
EOF

# Kill safe mode MySQL
echo "Stopping safe mode MySQL..."
sudo killall mysqld
sleep 2

# Start MySQL normally
echo "Starting MySQL service normally..."
brew services start mysql
sleep 3

# Import schema
echo "Creating database and importing schema..."
mysql -u root -proot bazaar_db < database/schema.sql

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



