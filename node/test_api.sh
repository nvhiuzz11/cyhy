#!/bin/bash

# ZXY268 Vehicle Control API Test Script

BASE_URL="http://localhost:3000"
TOKEN=""

echo "🚗 Testing ZXY268 Vehicle Control API"
echo "======================================"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    local status=$1
    local message=$2
    if [ "$status" == "SUCCESS" ]; then
        echo -e "${GREEN}✅ $message${NC}"
    elif [ "$status" == "ERROR" ]; then
        echo -e "${RED}❌ $message${NC}"
    elif [ "$status" == "INFO" ]; then
        echo -e "${BLUE}ℹ️  $message${NC}"
    elif [ "$status" == "WARNING" ]; then
        echo -e "${YELLOW}⚠️  $message${NC}"
    fi
}

# Test 1: Health Check
echo ""
print_status "INFO" "Testing health endpoint..."
RESPONSE=$(curl -s "$BASE_URL/health")
if echo "$RESPONSE" | grep -q '"success":true'; then
    print_status "SUCCESS" "Health check passed"
else
    print_status "ERROR" "Health check failed"
    echo "$RESPONSE"
fi

# Test 2: API Documentation
echo ""
print_status "INFO" "Testing API documentation..."
RESPONSE=$(curl -s "$BASE_URL/api")
if echo "$RESPONSE" | grep -q '"success":true'; then
    print_status "SUCCESS" "API documentation accessible"
else
    print_status "ERROR" "API documentation failed"
fi

# Test 3: Free Login
echo ""
print_status "INFO" "Testing free login..."
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login/free")
echo "Login Response: $RESPONSE"

if echo "$RESPONSE" | grep -q '"success":true'; then
    TOKEN=$(echo "$RESPONSE" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
    print_status "SUCCESS" "Free login successful"
    print_status "INFO" "Token: $TOKEN"
else
    print_status "ERROR" "Free login failed"
    print_status "WARNING" "Some tests will be skipped without valid token"
fi

# Test 4: Vehicle Commands (only if we have a token)
if [ ! -z "$TOKEN" ]; then
    echo ""
    print_status "INFO" "Testing vehicle commands with token..."
    
    # Test Lock
    echo ""
    print_status "INFO" "Testing vehicle lock..."
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/lock" \
        -H "Authorization: Bearer $TOKEN")
    echo "Lock Response: $RESPONSE"
    
    # Test Unlock
    echo ""
    print_status "INFO" "Testing vehicle unlock..."
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/unlock" \
        -H "Authorization: Bearer $TOKEN")
    echo "Unlock Response: $RESPONSE"
    
    # Test Start Engine
    echo ""
    print_status "INFO" "Testing engine start..."
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/start" \
        -H "Authorization: Bearer $TOKEN")
    echo "Start Response: $RESPONSE"
    
    # Test Find Vehicle
    echo ""
    print_status "INFO" "Testing find vehicle..."
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/find" \
        -H "Authorization: Bearer $TOKEN")
    echo "Find Response: $RESPONSE"
    
    # Test Open Trunk
    echo ""
    print_status "INFO" "Testing open trunk..."
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/trunk/open" \
        -H "Authorization: Bearer $TOKEN")
    echo "Trunk Response: $RESPONSE"
    
    # Test Vehicle Status
    echo ""
    print_status "INFO" "Testing vehicle status..."
    RESPONSE=$(curl -s -X GET "$BASE_URL/api/vehicle/status" \
        -H "Authorization: Bearer $TOKEN")
    echo "Status Response: $RESPONSE"
    
    # Test Custom Command
    echo ""
    print_status "INFO" "Testing custom command..."
    RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/command" \
        -H "Authorization: Bearer $TOKEN" \
        -H "Content-Type: application/json" \
        -d '{"code":"303120","mode":1,"description":"Test start engine"}')
    echo "Custom Command Response: $RESPONSE"
    
else
    print_status "WARNING" "Skipping vehicle tests - no valid token"
fi

# Test 5: Authentication Required Endpoints
echo ""
print_status "INFO" "Testing authentication required endpoints without token..."
RESPONSE=$(curl -s -X POST "$BASE_URL/api/vehicle/lock")
if echo "$RESPONSE" | grep -q '"error".*"Authorization token required"'; then
    print_status "SUCCESS" "Authentication protection working"
else
    print_status "ERROR" "Authentication protection failed"
    echo "$RESPONSE"
fi

# Test 6: Invalid Endpoints
echo ""
print_status "INFO" "Testing 404 handling..."
RESPONSE=$(curl -s "$BASE_URL/api/invalid/endpoint")
if echo "$RESPONSE" | grep -q '"error".*"Endpoint not found"'; then
    print_status "SUCCESS" "404 handling working"
else
    print_status "ERROR" "404 handling failed"
fi

echo ""
echo "======================================"
print_status "INFO" "API testing completed!"
echo ""
print_status "INFO" "To test with real credentials:"
echo "curl -X POST $BASE_URL/api/auth/login \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{\"username\":\"your_username\",\"password\":\"your_password\"}'"
echo ""
print_status "WARNING" "Note: Some commands may fail if not connected to real ZXY268 servers"