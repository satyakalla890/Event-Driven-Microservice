#!/bin/bash

# Configuration
API_URL="http://localhost:8080"
EXPECTED_USER="e2e-user"
EXPECTED_EVENT="PRODUCT_VIEW"

echo "Running E2E Integration tests against Docker Compose live environment..."
echo "Assuming docker-compose up -d is already running."

echo "--------------------------------------------------------"
echo "1. POST /events/generate"
# Fire an event
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $API_URL/events/generate \
     -H "Content-Type: application/json" \
     -d '{
           "userId": "'$EXPECTED_USER'",
           "eventType": "'$EXPECTED_EVENT'",
           "payload": {
             "source": "e2e_test_script"
           }
         }')

HTTP_STATUS=$(echo "$RESPONSE" | tail -n1)
BODY=$(echo "$RESPONSE" | head -n1)

if [ "$HTTP_STATUS" -ne 201 ]; then
  echo "❌ Failed to generate event. HTTP Status: $HTTP_STATUS"
  exit 1
fi

EVENT_ID=$(echo $BODY | jq -r '.eventId')
echo "✅ Event generated beautifully! EventID: $EVENT_ID"

echo "--------------------------------------------------------"
echo "2. Wait for Processing..."
# Sleep to let Kafka and Consumer process the event
sleep 3

echo "--------------------------------------------------------"
echo "3. GET /events/processed"
# Query processed
PROCESSED=$(curl -s -X GET $API_URL/events/processed)

# Check if EVENT_ID exists in the array
RESULT=$(echo $PROCESSED | jq '.[] | select(.eventId=="'$EVENT_ID'")')

if [ -z "$RESULT" ]; then
  echo "❌ Processed event NOT found in /events/processed payload"
  exit 1
fi

echo "✅ Processed event found!"
echo "$RESULT" | jq .

echo "--------------------------------------------------------"
echo "🎉 ALL E2E TESTS PASSED 🎉"
