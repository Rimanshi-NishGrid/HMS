# HMS Backend - API Testing Guide

Complete step-by-step guide to test all HMS APIs using Postman.

---

## Prerequisites

1. **Start the backend:**
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

2. **PostgreSQL running** with database `hms_db` (user: hmsadmin, password: hms123)

3. **Import in Postman:**
   - Collection: `api-docs/postman/Complete.postman_collection.json`
   - Environment: `api-docs/postman/HMS_Local_Environment.postman_environment.json`
   - Select "HMS Local Development" environment

4. **Default credentials:** `admin` / `admin123` (Super Admin)

5. **CRITICAL - Get JWT Token First:**
   - Run **`1. Auth` → `Login`** before any other API
   - The Login request saves the JWT token to `auth_token` automatically
   - All other APIs use `Authorization: Bearer {{auth_token}}` (set at collection level)
   - If you get **403 Forbidden** on any API, run Login again and retry

---

## Testing Order

Test in this order to satisfy dependencies (e.g., create User before Doctor, Patient before Appointment).

---

## Phase 1: Auth & Setup

### 1.1 Auth Test (Health Check)
- **Request:** `1. Auth` → `Auth Test`
- **Expected:** `200` - "Auth API is working!"

### 1.2 Login (REQUIRED - Run This First!)
- **Request:** `1. Auth` → `Login`
- **Expected:** `200` - Returns `token` and `user` in response
- **Note:** The token is automatically saved to `auth_token`. All subsequent requests will use it.
- **If you get 403 on other APIs:** Run Login again – the token may have expired or wasn't set.

---

## Phase 2: Reference Data

### 2.1 Departments
- **Get All Departments** – Should return 8 departments (PHARMACY, LAB, BILLING, etc.)
- **Get Active Departments** – Same list, active only
- **Get Department by ID** – Use `1`

### 2.2 Medicines
- **Get All Medicines** – Should return sample medicines (Paracetamol, Ibuprofen, etc.)
- **Search Medicines** – Query "Paracetamol"

---

## Phase 3: Patients

### 3.1 Register Patient
- **Request:** `2. Patients` → `Register Patient`
- **Expected:** `201` - Patient created with UHID (e.g., HOSP001-PT0001)
- **Action:** Copy `patient_id` from response to environment variable

### 3.2 Get All Patients
- **Expected:** List including the new patient

### 3.3 Get Patient by ID
- Use `{{patient_id}}` or `1`

### 3.4 Get Patient by UHID
- Use UHID from registration (e.g., HOSP001-PT0001)

### 3.5 Search Patients
- Query: "John" or "Doe"

### 3.6 Update Patient
- Modify any field, use `{{patient_id}}`

### 3.7 Get Patient Count
- Should return total count for hospital

### 3.8 Delete Patient (Optional)
- **Warning:** Only use on test data. Update `{{patient_id}}` if needed.

---

## Phase 4: Users (Staff)

### 4.1 Create Doctor User
- **Request:** `3. Users` → `Create Doctor User`
- **Expected:** `201` - User created
- **Action:** Copy `id` from response → set as `{{user_id}}` for Doctor profile

### 4.2 Create Nurse User
- Creates user with NURSE role

### 4.3 Create Reception User
- Creates user with RECEPTION role

### 4.4 Get All Users
- Should list admin + newly created users

### 4.5 Get User by ID
- Use `{{user_id}}` (e.g., 2 for first created doctor)

### 4.6 Get Users by Role (DOCTOR)
- Should return users with DOCTOR role

### 4.7 Update User
- Change email, name, etc.

### 4.8 Delete User (Optional)
- Use only for test users. Update `{{user_id}}` if needed.

---

## Phase 5: Doctors

**Requires:** At least one User with DOCTOR role (Phase 4.1)

### 5.1 Create Doctor Profile
- **Request:** `4. Doctors` → `Create Doctor Profile`
- **Body:** Set `userId` to the ID from Create Doctor User (e.g., 2)
- **Expected:** `201` - Doctor profile created
- **Action:** Copy `id` → set as `{{doctor_id}}`

### 5.2 Get Doctor by ID
- Use `{{doctor_id}}`

### 5.3 Get All Doctors
- Requires `hospitalId` query param

### 5.4 Get Doctors by Specialization
- Try "General Physician" or "Cardiology"

### 5.5 Update Doctor
- Change specialization, fee, etc.

---

## Phase 6: Doctor Schedules

**Requires:** Doctor profile (Phase 5)

Create schedules so **Get Available Slots** (Phase 7.5) returns data.  
`dayOfWeek` must match the date you use when booking (e.g., MONDAY for a Monday date).

### 6.1 Create Doctor Schedule
- **Request:** `4b. Doctor Schedules` → `Create Doctor Schedule`
- **Body:** `doctorId`, `dayOfWeek` (MONDAY–SUNDAY), `startTime`, `endTime`
- **Example:** MONDAY 09:00–17:00 for testing Monday appointments
- **Tip:** Create schedules for multiple days (MONDAY, TUESDAY, etc.) as needed

### 6.2 Get Schedules by Doctor
### 6.3 Update Schedule
### 6.4 Delete Schedule

---

## Phase 7: Appointments

**Requires:** Patient (Phase 3), Doctor (Phase 5)

### 7.1 Book Appointment
- **Request:** `5. Appointments` → `Book Appointment`
- **Body:** Use valid `patientId`, `doctorId`, future `appointmentDate`, `appointmentTime`
- **Example:** `appointmentDate`: "2026-02-20", `appointmentTime`: "09:00"
- **Expected:** `201` - Appointment booked with token number
- **Action:** Copy `id` → set as `{{appointment_id}}`

**Note:** If "Time slot is not available" or "Doctor has reached maximum appointments" –  
create a Doctor Schedule (Phase 6) for the appointment date’s day of week, or try a different time.

### 7.2 Get Appointment by ID
- Use `{{appointment_id}}`

### 7.3 Get Appointments by Doctor
- Requires `date` query (e.g., 2026-02-20)

### 7.4 Get Appointments by Patient
- List all appointments for a patient

### 7.5 Get Available Slots
- **Requires:** Doctor must have a schedule (Phase 6) for the date’s day of week
- Use a date that matches the schedule’s day (e.g., 2026-02-17 for MONDAY)

### 7.6 Update Appointment Status
- Status: `SCHEDULED`, `CONFIRMED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`, `NO_SHOW`

### 7.7 Cancel Appointment
- Optional `reason` query param

---

## Phase 8: OPD Visits

**Requires:** Patient, Doctor

### 8.1 Create OPD Visit
- **Request:** `10. OPD Visits` → `Create OPD Visit`
- **Expected:** `201` - OPD visit created
- **Action:** Copy `id` for prescriptions (opdVisitId)

### 8.2 Get Visit by ID
### 8.3 Get Visits by Patient
### 8.4 Get Visits by Doctor
- Requires `date` query param

### 8.5 Update Visit
### 8.6 Complete Visit

---

## Phase 9: Prescriptions

**Requires:** Patient, Doctor, Medicine ID (from Phase 2.2)

### 9.1 Create Prescription
- **Request:** `11. Prescriptions` → `Create Prescription`
- **Body:** `medicineId`: 1 (from Get All Medicines), `patientId`, `doctorId`
- **Expected:** `201` - Prescription created with number (e.g., PRES-000001)

### 9.2 Get Prescription by ID
### 9.3 Get Prescription by Number
- Use prescription number from create response
### 9.4 Get Prescriptions by Patient

---

## Phase 10: Admin Hierarchy (Day 7)

### 10.1 Sub-Admins

**Requires:** Logged in as Super Admin (admin/admin123)

#### Create Sub Admin
- **Request:** `7. Sub-Admins` → `Create Sub Admin`
- **Query:** `superAdminId=1`, `hospitalId=1`
- **Body:** At least one department in `departments` array
- **Expected:** `201` - Sub Admin created

#### Get All Sub Admins
#### Get Sub Admin Departments
- Use sub-admin user ID (e.g., 2)
#### Update Sub Admin Departments
#### Delete Sub Admin
- Deactivates user; use only for test sub-admins

### 10.2 Deletion Requests

**Create Deletion Request** – Sub Admin only (not Super Admin)  
**Approve/Reject** – Super Admin only

#### Create Deletion Request
- **Request:** `8. Deletion Requests` → `Create Deletion Request`
- **Query:** `userId=2` (Sub Admin ID)
- **Body:** entityType, entityId, departmentCode, reason
- **Expected:** `201` - Request created (e.g., DEL-000001)

#### Get Pending Requests
- Super Admin – list of pending requests

#### Get My Requests
- Sub Admin – their own requests

#### Approve Request
- **Query:** `superAdminId=1`, `comments=Approved`

#### Reject Request
- **Query:** `superAdminId=1`, `reason=Rejection reason`

#### Get Pending Count
- Dashboard widget value

---

## Environment Variables (Update After Responses)

| Variable        | When to Update                         |
|-----------------|----------------------------------------|
| `patient_id`    | After Register Patient                 |
| `user_id`       | After Create Doctor/Nurse/Reception    |
| `doctor_id`     | After Create Doctor Profile            |
| `appointment_id`| After Book Appointment                 |

---

## Common Issues

### 401 Unauthorized / 403 Forbidden
- **Cause:** No valid JWT token sent, or token expired.
- **Fix:** Run `1. Auth` → `Login` first. The token is auto-saved to `auth_token`. Ensure "HMS Local Development" environment is selected.

### 400 Bad Request
- Check required fields in request body.
- Dates: `YYYY-MM-DD` (e.g., 2026-02-20).
- Time: `HH:mm` (e.g., 09:00).
- Gender: `MALE`, `FEMALE`, `OTHER`.
- Status: `ACTIVE`, `INACTIVE`, `SUSPENDED`.

### 404 Not Found
- Verify IDs (patient, doctor, user, etc.) exist.
- Use `Get All` requests to confirm.

### "Doctor not found" / "Patient not found"
- Create User → Create Doctor Profile (for doctors).
- Register Patient (for patients).

### "Time slot is not available"
- Doctor may have no schedule for that day.
- Try another date or ensure `doctor_schedules` has data for that weekday.

### "Super Admin can delete directly without approval"
- Deletion Request create is for Sub Admins only. Use a Sub Admin `userId` in the query.

---

## Quick Test Sequence (Minimal)

1. Auth Test  
2. Login  
3. Get All Departments  
4. Get All Medicines  
5. Register Patient  
6. Create Doctor User  
7. Create Doctor Profile  
8. **Create Doctor Schedule** (for a weekday, e.g., MONDAY)  
9. Book Appointment (use date matching schedule day)  
10. Get Available Slots  
11. Get All Doctors  
12. Create OPD Visit  
13. Create Prescription  
14. Create Sub Admin  
15. Create Deletion Request (as Sub Admin)  
16. Get Pending Requests (as Super Admin)  
17. Approve/Reject Request  

---

## API Summary

| Folder            | Endpoints |
|-------------------|-----------|
| Auth              | 2         |
| Patients          | 8         |
| Users             | 8         |
| Doctors           | 5         |
| Doctor Schedules  | 4         |
| Appointments      | 7         |
| Departments       | 3         |
| Sub-Admins        | 5         |
| Deletion Requests | 7         |
| Medicines         | 2         |
| OPD Visits        | 6         |
| Prescriptions     | 4         |

**Total: 61 API requests**

---

## Doctor User vs Doctor Profile (Important!)

| Concept | What It Is | API | Table |
|---------|------------|-----|-------|
| **Doctor User** | The **login account** – username, password, email, roles | `3. Users` → Create Doctor User | `users` |
| **Doctor Profile** | The **medical details** – specialization, fee, registration | `4. Doctors` → Create Doctor Profile | `doctors` |

**Flow:**  
1. Create **Doctor User** (POST /api/users) – gives them a login with role DOCTOR.  
2. Create **Doctor Profile** (POST /api/doctors) – links to that user (`userId`) and adds medical data.

**Every Doctor needs both.** The profile references the user via `userId`.
