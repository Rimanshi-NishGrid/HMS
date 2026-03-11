# Hospital Management System - Complete API Documentation

## Base URL
```
http://localhost:8080
```

## Authentication
All endpoints (except Auth endpoints) require Bearer token authentication.
Add header: `Authorization: Bearer <token>`

## API Endpoints Summary

### 1. Authentication (`/api/auth`)
- `POST /api/auth/login` - Login and get JWT token
- `GET /api/auth/test` - Test authentication

### 2. Patients (`/api/patients`)
- `POST /api/patients?hospitalId={id}` - Register new patient
- `GET /api/patients?hospitalId={id}` - Get all patients
- `GET /api/patients/{id}` - Get patient by ID
- `GET /api/patients/uhid/{uhid}` - Get patient by UHID
- `GET /api/patients/search?hospitalId={id}&query={text}` - Search patients
- `PUT /api/patients/{id}` - Update patient
- `DELETE /api/patients/{id}` - Delete patient
- `GET /api/patients/count?hospitalId={id}` - Get patient count

### 3. Users (`/api/users`)
- `POST /api/users?hospitalId={id}` - Create user
- `GET /api/users?hospitalId={id}` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/role/{roleName}?hospitalId={id}` - Get users by role
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### 4. Doctors (`/api/doctors`)
- `POST /api/doctors` - Create doctor profile
- `GET /api/doctors?hospitalId={id}` - Get all doctors
- `GET /api/doctors/{id}` - Get doctor by ID
- `GET /api/doctors/specialization/{spec}` - Get doctors by specialization
- `PUT /api/doctors/{id}` - Update doctor
- `DELETE /api/doctors/{id}` - Delete doctor

### 5. Doctor Schedules (`/api/doctors/schedules`)
- `POST /api/doctors/schedules` - Create schedule
- `GET /api/doctors/schedules/doctor/{doctorId}` - Get schedules by doctor
- `PUT /api/doctors/schedules/{id}` - Update schedule
- `DELETE /api/doctors/schedules/{id}` - Delete schedule

### 6. Appointments (`/api/appointments`)
- `POST /api/appointments` - Book appointment
- `GET /api/appointments/{id}` - Get appointment by ID
- `GET /api/appointments/doctor/{doctorId}?date={date}` - Get appointments by doctor
- `GET /api/appointments/patient/{patientId}` - Get appointments by patient
- `GET /api/appointments/available-slots?doctorId={id}&date={date}` - Get available slots
- `PATCH /api/appointments/{id}/status?status={status}` - Update appointment status
- `DELETE /api/appointments/{id}?reason={text}` - Cancel appointment

### 7. Departments (`/api/departments`)
- `GET /api/departments` - Get all departments
- `GET /api/departments/active` - Get active departments
- `GET /api/departments/{id}` - Get department by ID

### 8. Admin (`/api/admin`)
- `POST /api/admin/super-admin?adminId={id}&hospitalId={id}` - Create super admin
- `GET /api/admin/super-admins?hospitalId={id}` - Get all super admins

### 9. Sub-Admins (`/api/sub-admins`)
- `POST /api/sub-admins?superAdminId={id}&hospitalId={id}` - Create sub admin
- `GET /api/sub-admins?hospitalId={id}` - Get all sub admins
- `GET /api/sub-admins/{id}/departments` - Get sub admin departments
- `PUT /api/sub-admins/{id}/departments?superAdminId={id}` - Update sub admin departments
- `DELETE /api/sub-admins/{id}?superAdminId={id}` - Delete sub admin

### 10. Deletion Requests (`/api/deletion-requests`)
- `POST /api/deletion-requests?userId={id}` - Create deletion request
- `GET /api/deletion-requests/pending` - Get pending requests
- `GET /api/deletion-requests/my-requests?userId={id}` - Get my requests
- `GET /api/deletion-requests/{id}` - Get request by ID
- `PATCH /api/deletion-requests/{id}/approve?superAdminId={id}&comments={text}` - Approve request
- `PATCH /api/deletion-requests/{id}/reject?superAdminId={id}&reason={text}` - Reject request
- `GET /api/deletion-requests/pending-count` - Get pending count

### 11. Medicines (`/api/medicines`)
- `GET /api/medicines` - Get all medicines
- `GET /api/medicines/{id}` - Get medicine by ID
- `GET /api/medicines/search?query={text}` - Search medicines
- `GET /api/medicines/code/{code}` - Get medicine by code
- `GET /api/medicines/low-stock` - Get low stock medicines

### 12. Pharmacy (`/api/pharmacy`)
- `GET /api/pharmacy/dashboard?date={date}` - Get pharmacy dashboard

### 13. Vendors (`/api/pharmacy/vendors`)
- `POST /api/pharmacy/vendors` - Create vendor
- `GET /api/pharmacy/vendors` - Get all vendors
- `GET /api/pharmacy/vendors/{id}` - Get vendor by ID
- `GET /api/pharmacy/vendors/active` - Get active vendors
- `PUT /api/pharmacy/vendors/{id}` - Update vendor
- `DELETE /api/pharmacy/vendors/{id}` - Delete vendor

### 14. Stock Management (`/api/pharmacy/stock`)
- `POST /api/pharmacy/stock/purchase` - Record purchase
- `GET /api/pharmacy/stock/medicine/{medicineId}` - Get stock by medicine
- `GET /api/pharmacy/stock/transactions?medicineId={id}&startDate={date}&endDate={date}` - Get transactions
- `POST /api/pharmacy/stock/adjust` - Adjust stock

### 15. Dispensing (`/api/pharmacy/dispensing`)
- `POST /api/pharmacy/dispensing` - Dispense medicine
- `GET /api/pharmacy/dispensing/{id}` - Get dispensing by ID
- `GET /api/pharmacy/dispensing/prescription/{prescriptionId}` - Get by prescription
- `GET /api/pharmacy/dispensing/patient/{patientId}` - Get by patient
- `GET /api/pharmacy/dispensing/date-range?startDate={date}&endDate={date}` - Get by date range

### 16. OPD Visits (`/api/opd/visits`)
- `POST /api/opd/visits` - Create OPD visit
- `GET /api/opd/visits/{id}` - Get visit by ID
- `GET /api/opd/visits/patient/{patientId}` - Get visits by patient
- `GET /api/opd/visits/doctor/{doctorId}?date={date}` - Get visits by doctor
- `PUT /api/opd/visits/{id}` - Update visit
- `PATCH /api/opd/visits/{id}/complete` - Complete visit

### 17. Prescriptions (`/api/prescriptions`)
- `POST /api/prescriptions` - Create prescription
- `GET /api/prescriptions/{id}` - Get prescription by ID
- `GET /api/prescriptions/number/{number}` - Get prescription by number
- `GET /api/prescriptions/patient/{patientId}` - Get prescriptions by patient

### 18. Lab Test Templates (`/api/lab/tests`)
- `POST /api/lab/tests` - Create test template
- `GET /api/lab/tests` - Get all active tests
- `GET /api/lab/tests/{id}` - Get test by ID
- `GET /api/lab/tests/category/{category}` - Get tests by category
- `GET /api/lab/tests/search?query={text}` - Search tests
- `PUT /api/lab/tests/{id}` - Update test template

### 19. Lab Orders (`/api/lab/orders`)
- `POST /api/lab/orders?userId={id}` - Create lab order
- `GET /api/lab/orders/{id}?userId={id}` - Get order by ID
- `GET /api/lab/orders/number/{orderNumber}?userId={id}` - Get order by number
- `GET /api/lab/orders/patient/{patientId}?userId={id}` - Get orders by patient
- `GET /api/lab/orders/status/{status}?userId={id}` - Get orders by status
- `GET /api/lab/orders/date-range?startDate={date}&endDate={date}&userId={id}` - Get orders by date range
- `PATCH /api/lab/orders/{id}/status?status={status}&userId={id}` - Update order status
- `PATCH /api/lab/orders/{id}/collect-sample?userId={id}` - Collect sample
- `GET /api/lab/orders/summary/daily?date={date}&userId={id}` - Get daily summary

### 20. Lab Results (`/api/lab/results`)
- `POST /api/lab/results?userId={id}` - Create lab result
- `GET /api/lab/results/{id}?userId={id}` - Get result by ID
- `GET /api/lab/results/patient/{patientId}?userId={id}` - Get results by patient
- `PATCH /api/lab/results/{id}/verify?userId={id}` - Verify result
- `PATCH /api/lab/results/{id}/publish?userId={id}` - Publish result

### 21. Bills (`/api/bills`)
- `POST /api/bills?userId={id}` - Create bill
- `GET /api/bills/{id}?userId={id}` - Get bill by ID
- `GET /api/bills/number/{billNumber}?userId={id}` - Get bill by number
- `GET /api/bills/patient/{patientId}?userId={id}` - Get bills by patient
- `GET /api/bills/date/{date}?userId={id}` - Get bills by date
- `GET /api/bills/status/{status}?userId={id}` - Get bills by status
- `GET /api/bills/revenue/daily?date={date}&userId={id}` - Get daily revenue

### 22. Payments (`/api/payments`)
- `POST /api/payments?userId={id}` - Record payment
- `GET /api/payments/{id}?userId={id}` - Get payment by ID
- `GET /api/payments/number/{paymentNumber}?userId={id}` - Get payment by number
- `GET /api/payments/bill/{billId}?userId={id}` - Get payments by bill
- `GET /api/payments/date-range?startDate={date}&endDate={date}&userId={id}` - Get payments by date range
- `GET /api/payments/collection/daily?date={date}&userId={id}` - Get daily collection

## Testing the APIs

### Step 1: Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin1234"}'
```

Save the token from the response.

### Step 2: Use the token for other APIs
```bash
curl -X GET http://localhost:8080/api/patients?hospitalId=1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Common Request Bodies

### Register Patient
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1990-01-01",
  "gender": "MALE",
  "bloodGroup": "O+",
  "phone": "9876543210",
  "email": "john@example.com",
  "address": "123 Main St",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pincode": "400001",
  "emergencyContactName": "Jane Doe",
  "emergencyContactPhone": "9876543299",
  "password": "patient123"
}
```

### Create User
```json
{
  "username": "dr.smith",
  "email": "smith@hospital.com",
  "password": "doctor123",
  "firstName": "John",
  "lastName": "Smith",
  "mobile": "9876543211",
  "status": "ACTIVE",
  "roleNames": ["DOCTOR"]
}
```

### Book Appointment
```json
{
  "patientId": 1,
  "doctorId": 1,
  "appointmentDate": "2026-02-21",
  "appointmentTime": "09:00",
  "appointmentType": "CONSULTATION",
  "chiefComplaint": "Fever and cough",
  "notes": "First visit"
}
```

### Create Lab Order
```json
{
  "patientId": 1,
  "doctorId": 1,
  "testIds": [1, 2],
  "priority": "ROUTINE",
  "clinicalNotes": "Routine checkup"
}
```

### Create Bill
```json
{
  "patientId": 1,
  "items": [
    {
      "description": "Consultation Fee",
      "quantity": 1,
      "unitPrice": 500,
      "amount": 500
    }
  ],
  "discount": 0,
  "notes": "Regular consultation"
}
```

### Record Payment
```json
{
  "billId": 1,
  "amount": 500,
  "paymentMethod": "CASH",
  "notes": "Full payment"
}
```

## Environment Variables for Postman

```
base_url = http://localhost:8080
hospital_id = 1
patient_id = 1
doctor_id = 1
user_id = 2
appointment_id = 1
super_admin_id = 1
auth_token = (set automatically after login)
```
