#!/bin/bash

# Personal Vehicle Control Test Script
# Replace YOUR_USERNAME and YOUR_PASSWORD with your actual credentials

BASE_URL="http://localhost:3000"
USERNAME="957730"  # Thay đổi username của bạn ở đây
PASSWORD="1951890a"  # Thay đổi password của bạn ở đây

echo "🚗 Testing with Personal Credentials"
echo "Username: $USERNAME"
echo "=================================="

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

print_status() {
    local status=$1
    local message=$2
    if [ "$status" == "SUCCESS" ]; then
        echo -e "${GREEN}✅ $message${NC}"
    elif [ "$status" == "ERROR" ]; then
        echo -e "${RED}❌ $message${NC}"
    else
        echo -e "${BLUE}ℹ️  $message${NC}"
    fi
}

# Step 1: Login
print_status "INFO" "Logging in with personal credentials..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{
    \"username\": \"$USERNAME\",
    \"password\": \"$PASSWORD\",
    \"deviceInfo\": {
      \"manufacturer\": \"iPhone\",
      \"model\": \"iPhone 14\",
      \"release\": \"16.0\"
    }
  }")

echo "Login Response: $LOGIN_RESPONSE"

if echo "$LOGIN_RESPONSE" | grep -q '"success":true'; then
    TOKEN=$(echo "$LOGIN_RESPONSE" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
    print_status "SUCCESS" "Login successful!"
    print_status "INFO" "Token: $TOKEN"
    
    # Step 2: Vehicle Commands
    echo ""
    print_status "INFO" "Testing vehicle commands..."
    
    # Get vehicle status first
    echo ""
    print_status "INFO" "Getting vehicle status..."
    STATUS_RESPONSE=$(curl -s -X GET "$BASE_URL/api/vehicle/status" \
        -H "Authorization: Bearer $TOKEN")
    echo "Status: $STATUS_RESPONSE"
    
    # Lock vehicle
    echo ""
    print_status "INFO" "Locking vehicle..."
    LOCK_RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/lock" \
        -H "Authorization: Bearer $TOKEN")
    echo "Lock: $LOCK_RESPONSE"
    
    # Unlock vehicle
    echo ""
    print_status "INFO" "Unlocking vehicle..."
    UNLOCK_RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/unlock" \
        -H "Authorization: Bearer $TOKEN")
    echo "Unlock: $UNLOCK_RESPONSE"
    
    # Start engine
    echo ""
    print_status "INFO" "Starting engine..."
    START_RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/start" \
        -H "Authorization: Bearer $TOKEN")
    echo "Start: $START_RESPONSE"
    
    # Find vehicle
    echo ""
    print_status "INFO" "Finding vehicle (horn/light)..."
    FIND_RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/find" \
        -H "Authorization: Bearer $TOKEN")
    echo "Find: $FIND_RESPONSE"
    
    # Open trunk
    echo ""
    print_status "INFO" "Opening trunk..."
    TRUNK_RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/trunk/open" \
        -H "Authorization: Bearer $TOKEN")
    echo "Trunk: $TRUNK_RESPONSE"
    
    echo ""
    print_status "SUCCESS" "All commands sent! Check your vehicle for responses."
    
else
    print_status "ERROR" "Login failed!"
    print_status "ERROR" "Please check your username and password"
    echo "Response: $LOGIN_RESPONSE"
fi

echo ""
echo "=================================="
print_status "INFO" "Test completed!"