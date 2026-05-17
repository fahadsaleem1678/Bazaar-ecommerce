#!/bin/bash
# Script to run Bazaar application on port 8081 (Seller instance)

echo "Starting Bazaar Application - SELLER Instance (Port 8081)..."
echo "=============================================="
echo "Access at: http://localhost:8081"
echo "Login as: techstore / seller123"
echo "=============================================="

cd "$(dirname "$0")"

# Kill any existing process on port 8081
lsof -ti:8081 2>/dev/null | xargs kill -9 2>/dev/null

# Run on port 8081
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
