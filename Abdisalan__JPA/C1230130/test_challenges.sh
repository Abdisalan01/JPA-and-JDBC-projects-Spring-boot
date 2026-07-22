#!/bin/bash
# ============================================================
# TEST SCRIPT - 5 CHALLENGES (User CRUD API)
# Run:  1) docker compose up -d      (PostgreSQL on port 5433)
#       2) ./mvnw spring-boot:run    (start the app)
#       3) bash test_challenges.sh   (in another terminal)
# ============================================================
BASE="http://localhost:8080/users"

echo "=========================================="
echo "CHALLENGE 2: CREATE USER"
echo "=========================================="
echo ""
echo "--- Test 1: Create valid user (expect 201 + UserResponse) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X POST $BASE \
  -H "Content-Type: application/json" \
  -d '{"name":"Abdisalan","email":"abdisalan@test.com","address":"Marka"}'

echo ""
echo "--- Test 2: Create second user (expect 201) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X POST $BASE \
  -H "Content-Type: application/json" \
  -d '{"name":"Ahmed Ali","email":"ahmed@test.com"}'

echo ""
echo "--- Test 3: Duplicate email (expect 409 ExistingEmailException) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X POST $BASE \
  -H "Content-Type: application/json" \
  -d '{"name":"Someone Else","email":"abdisalan@test.com"}'

echo ""
echo "--- Test 4: Blank name (expect 400 validation error) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X POST $BASE \
  -H "Content-Type: application/json" \
  -d '{"name":"","email":"new@test.com"}'

echo ""
echo "--- Test 5: Missing email (expect 400 validation error) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X POST $BASE \
  -H "Content-Type: application/json" \
  -d '{"name":"No Email"}'

echo ""
echo "=========================================="
echo "CHALLENGE 3: READ USERS"
echo "=========================================="
echo ""
echo "--- Test 6: Get all users (expect 200 + list) ---"
curl -s -w "\nHTTP: %{http_code}\n" $BASE

echo ""
echo "--- Test 7: Get user by id=1 (expect 200 + UserResponse) ---"
curl -s -w "\nHTTP: %{http_code}\n" $BASE/1

echo ""
echo "--- Test 8: Get non-existing id=999 (expect 404 UserNotFoundException) ---"
curl -s -w "\nHTTP: %{http_code}\n" $BASE/999

echo ""
echo "=========================================="
echo "CHALLENGE 4: UPDATE USER"
echo "=========================================="
echo ""
echo "--- Test 9: Update user 1 (expect 200 + updated UserResponse) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X PUT $BASE/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Abdisalan Updated","email":"abdisalan@test.com","address":"Mogadishu"}'

echo ""
echo "--- Test 10: Update user 1 with user 2's email (expect 409) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X PUT $BASE/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Abdisalan","email":"ahmed@test.com"}'

echo ""
echo "--- Test 11: Update non-existing user 999 (expect 404) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X PUT $BASE/999 \
  -H "Content-Type: application/json" \
  -d '{"name":"Ghost","email":"ghost@test.com"}'

echo ""
echo "--- Test 12: Update with blank name (expect 400) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X PUT $BASE/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"","email":"abdisalan@test.com"}'

echo ""
echo "=========================================="
echo "CHALLENGE 5: DELETE USER"
echo "=========================================="
echo ""
echo "--- Test 13: Delete user 2 (expect 200 'User deleted successfully') ---"
curl -s -w "\nHTTP: %{http_code}\n" -X DELETE $BASE/2

echo ""
echo "--- Test 14: Delete same user again (expect 404) ---"
curl -s -w "\nHTTP: %{http_code}\n" -X DELETE $BASE/2

echo ""
echo "=========================================="
echo "DONE - all 5 challenges tested"
echo "=========================================="
