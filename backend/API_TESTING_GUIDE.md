# HMS API Testing Guide

## Overview
This guide provides comprehensive information for testing all Hospital Management System APIs.

## Prerequisites
1. Backend server running on `http://localhost:8080`
2. Database properly configured and initialized
3. Postman or curl for testing

## Quick Start

### 1. Start the Backend
```bash
cd backend
./mvnw spring-boot:run
```

Wait for the message: "Started HospitalManagementSystemApplication"

### 2. Run Automated Tests
```bash
cd backend
./test-apis.sh
```

### 3. Import Postman Collection
- Open Postman
- Import `backend/api-docs/postman/Complete.postman_collection.json`
- Import environment `backend/api-docs/postman/HMS_Local_Environment.postman_environment.json`
- Run "Login" request first to get token
- Token is automatically saved to environment variable
- Test other endpoints

## Manual Testing with curl

### Get JWT Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin1234"}'
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {...}
  }
}
```

Save the token value.

### Test Protected Endpoint
```bash
TOKEN="your_token_here"

curl -X GET "http://localhost:8080/api/patients?hospitalId=1" \
  -H "Authorization: Bearer $TOKEN"
```

## API Modules

### 1. Authentication & Authorization
- Login/Logout
- Token management
- Role-based access control

### 2. Patient Management
- Patient registration
- Patient search
- Medical history
- UHID generation

### 3. Doctor Management
- Doctor profiles
- Specializations
- Schedules
- Availability

### 4. Appointment System
- Book appointments
- Available slots
- Appointment status
- Cancellations

### 5. OPD (Outpatient Department)
- OPD visits
- Vital signs
- Prescriptions
- Visit history

### 6. Pharmacy
- Medicine inventory
- Stock management
- Dispensing
- Vendor management
- Purchase orders

### 7. Laboratory
- Test templates
- Lab orders
- Sample collection
- Results management
- Report generation

### 8. Billing & Payments
- Bill generation
- Payment recording
- Revenue tracking
- Payment methods

### 9. Admin & Access Control
- Super admin management
- Sub-admin management
- Department assignments
- Permission management
- Deletion requests

## Testing Scenarios

### Scenario 1: Patient Registration & Appointment
1. Register a new patient
2. Create doctor profile
3. Create doctor schedule
4. Book appointment
5. Check available slots
6. Confirm appointment

### Scenario 2: OPD Visit & Prescription
1. Create OPD visit
2. Record vital signs
3. Add diagnosis
4. Create prescription
5. Complete visit

### Scenario 3: Lab Order & Results
1. Create lab order
2. Collect sample
3. Update order status
4. Add lab results
5. Verify results
6. Publish results

### Scenario 4: Billing & Payment
1. Create bill with items
2. Apply discount
3. Record payment
4. Check payment status
5. Generate receipt

### Scenario 5: Pharmacy Operations
1. Check medicine stock
2. Record purchase
3. Dispense medicine
4. Update stock
5. Check low stock alerts

## Common Issues & Solutions

### Issue 1: 403 Forbidden
**Cause**: Missing or invalid JWT token
**Solution**: Login first and use the token in Authorization header

### Issue 2: 401 Unauthorized
**Cause**: Token expired or invalid credentials
**Solution**: Login again to get a new token

### Issue 3: 400 Bad Request
**Cause**: Invalid request body or missing required fields
**Solution**: Check request body format and required fields

### Issue 4: 404 Not Found
**Cause**: Resource doesn't exist or wrong endpoint
**Solution**: Verify the endpoint URL and resource ID

### Issue 5: 500 Internal Server Error
**Cause**: Server-side error
**Solution**: Check server logs for details

## API Response Format

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {...}
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

## Environment Variables

### Postman Environment
```json
{
  "base_url": "http://localhost:8080",
  "auth_token": "",
  "hospital_id": "1",
  "patient_id": "1",
  "doctor_id": "1",
  "user_id": "2",
  "appointment_id": "1",
  "super_admin_id": "1"
}
```

## Default Test Data

### Users
- **Admin**: username=`admin`, password=`admin1234`
- **SuperAdmin**: username=`superadmin`, password=`admin1234`

### Hospital
- ID: 1
- Name: YASHOKALA NARAYAN HEALTH CENTRE'

### Medicines (Sample)
- Paracetamol 500mg (MED001)
- Ibuprofen 400mg (MED002)
- Amoxicillin 500mg (MED003)
- Cetirizine 10mg (MED004)
- Omeprazole 20mg (MED005)

### Lab Tests (Sample)
- CBC - Complete Blood Count
- LFT - Liver Function Test
- RFT - Renal Function Test
- FBS - Fasting Blood Sugar
- HbA1c

## Swagger UI

Access interactive API documentation:
```
http://localhost:8080/swagger-ui/index.html
```

Features:
- Browse all endpoints
- Try out APIs directly
- View request/response schemas
- Download OpenAPI spec

## Performance Testing

### Load Testing with Apache Bench
```bash
# Test login endpoint
ab -n 100 -c 10 -p login.json -T application/json \
  http://localhost:8080/api/auth/login
```

### Stress Testing
```bash
# Test with authentication
ab -n 1000 -c 50 -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/patients?hospitalId=1
```

## Security Testing

### Test Cases
1. Access protected endpoint without token
2. Access with expired token
3. Access with invalid token
4. Test role-based access control
5. Test SQL injection prevention
6. Test XSS prevention

## Monitoring

### Check Application Health
```bash
curl http://localhost:8080/actuator/health
```

### View Metrics
```bash
curl http://localhost:8080/actuator/metrics
```

## Troubleshooting

### Enable Debug Logging
Edit `application.yaml`:
```yaml
logging:
  level:
    com.hospital.hms: DEBUG
```

### Check Database Connection
```bash
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c "SELECT 1"
```

### View Application Logs
```bash
tail -f backend/logs/hms-application.log
```

## Next Steps

1. Review API_ENDPOINTS_COMPLETE.md for full endpoint list
2. Import Postman collection
3. Run test-apis.sh script
4. Test each module systematically
5. Report any issues found

## Support

For issues or questions:
1. Check server logs
2. Review API documentation
3. Test with Swagger UI
4. Verify database state
