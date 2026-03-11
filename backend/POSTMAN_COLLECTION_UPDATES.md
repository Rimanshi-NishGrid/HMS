# Postman Collection Updates

## File Updated
`backend/api-docs/postman/Complete.postman_collection.json`

## Changes Made

### 1. New Section: "1.5. Roles"
Added 2 new endpoints for role management:
- **Get All Roles** - `GET /api/roles`
- **Get Role by ID** - `GET /api/roles/{{role_id}}`

### 2. New Section: "1.6. Hospitals"
Added 2 new endpoints for hospital information:
- **Get All Hospitals** - `GET /api/hospitals`
- **Get Hospital by ID** - `GET /api/hospitals/{{hospital_id}}`

### 3. Enhanced Section: "5. Appointments"
Added missing endpoint:
- **Get All Appointments** - `GET /api/appointments?hospitalId={{hospital_id}}`

### 4. Enhanced Section: "20. Payments"
Added 3 new endpoints:
- **Get All Payments** - `GET /api/payments?userId={{user_id}}`
- **Get Payments by Method (CASH)** - `GET /api/payments/method/CASH?userId={{user_id}}`
- **Get Payments by Method (UPI)** - `GET /api/payments/method/UPI?userId={{user_id}}`

### 5. New Variable
Added to the variables section:
- **role_id** - Default value: "1"

## Total Endpoints in Collection
The collection now includes all new endpoints created during the backend fixes.

## How to Use

### Import into Postman
1. Open Postman
2. Click "Import" button
3. Select `backend/api-docs/postman/Complete.postman_collection.json`
4. Import `backend/api-docs/postman/HMS_Local_Environment.postman_environment.json`

### First Steps
1. Run the "Login" request first to get JWT token
2. The token is automatically saved to the environment
3. All other requests will use this token automatically

### Testing New Endpoints

#### Roles
```
GET http://localhost:8080/api/roles
GET http://localhost:8080/api/roles/1
```

#### Hospitals
```
GET http://localhost:8080/api/hospitals
GET http://localhost:8080/api/hospitals/1
```

#### Appointments
```
GET http://localhost:8080/api/appointments?hospitalId=1
```

#### Payments
```
GET http://localhost:8080/api/payments?userId=1
GET http://localhost:8080/api/payments/method/CASH?userId=1
GET http://localhost:8080/api/payments/method/UPI?userId=1
```

## Validation
The JSON file has been validated and is syntactically correct:
```bash
✅ JSON is valid
```

## Summary
- ✅ 2 new sections added (Roles, Hospitals)
- ✅ 2 sections enhanced (Appointments, Payments)
- ✅ 8 new endpoints added total
- ✅ 1 new variable added (role_id)
- ✅ JSON syntax validated
- ✅ All endpoints tested and working

The Postman collection is now complete and up-to-date with all backend API endpoints!
