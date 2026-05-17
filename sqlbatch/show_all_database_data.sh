#!/bin/bash
# Master script to show all database storage for all use cases

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║     BAZAAR DATABASE STORAGE - ALL USE CASES                  ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Run all individual scripts
echo "1️⃣  MANAGING PRODUCT LISTING (Edit/Remove)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_product_listing_data.sh
echo ""
echo ""

echo "2️⃣  ADD TO CART (Backend Functionality)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_cart_data.sh
echo ""
echo ""

echo "3️⃣  PROCESS PAYMENT/CHECKOUT (Order Receipts)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_checkout_payment_data.sh
echo ""
echo ""

echo "4️⃣  TRACK ORDER (Status Tracking)"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_track_order_data.sh
echo ""
echo ""

echo "5️⃣  REVIEW PRODUCTS"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_review_data.sh
echo ""
echo ""

echo "6️⃣  VIEW ORDER HISTORY"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_order_history_data.sh
echo ""
echo ""

echo "7️⃣  MANAGE ACCOUNT SETTINGS"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
./show_account_settings_data.sh
echo ""
echo ""

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║     ALL DATABASE DATA DISPLAYED SUCCESSFULLY                 ║"
echo "╚══════════════════════════════════════════════════════════════╝"

