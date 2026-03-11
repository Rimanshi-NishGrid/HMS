#!/bin/bash

echo "Testing Customer Return API..."

# Test creating a customer return
echo "Creating customer return..."
curl -X POST http://localhost:8080/api/pharmacy/customer-returns \
  -H "Content-Type: application/json" \
  -d '{
    "billNumber": "BILL-001",
    "prescriptionNumber": "RX123ABC",
    "customerName": "John Doe",
    "customerPhone": "9876543210",
    "purchaseDate": "2026-03-10",
    "returnDate": "2026-03-11",
    "refundAmount": 150.00,
    "refundMode": "CASH",
    "reason": "Medicine expired",
    "notes": "Customer returned expired medicine",
    "items": [
      {
        "medicineId": 1,
        "quantity": 2,
        "price": 50.00,
        "discount": 5.00,
        "gstPercentage": 18.0,
        "totalAmount": 106.20
      }
    ]
  }' | jq '.'

echo -e "\n\nGetting all customer returns..."
curl -X GET http://localhost:8080/api/pharmacy/customer-returns | jq '.'