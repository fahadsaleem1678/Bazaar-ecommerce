#!/bin/bash
# Script to run Bazaar application on port 8082 (Seller Instance 2)

echo "Starting Bazaar Application - SELLER Instance 2 (Port 8082)..."
echo "=============================================="
echo "Access at: http://localhost:8082"
echo "Login as: fashionhub / seller123"
echo "=============================================="

cd "$(dirname "$0")"

# Kill any existing process on port 8082
lsof -ti:8082 2>/dev/null | xargs kill -9 2>/dev/null

# Run on port 8082
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8082

