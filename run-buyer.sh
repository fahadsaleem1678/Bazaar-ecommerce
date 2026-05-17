#!/bin/bash
# Script to run Bazaar application on port 8080 (Buyer instance)

echo "Starting Bazaar Application - BUYER Instance (Port 8080)..."
echo "=============================================="
echo "Access at: http://localhost:8080"
echo "Login as: buyer1 / buyer123"
echo "=============================================="

cd "$(dirname "$0")"

# Kill any existing process on port 8080
lsof -ti:8080 2>/dev/null | xargs kill -9 2>/dev/null

# Run on default port 8080
mvn spring-boot:run

