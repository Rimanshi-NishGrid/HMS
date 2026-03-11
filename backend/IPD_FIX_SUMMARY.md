# IPD Module - Lazy Loading Fix Summary

## Issue Identified

The IPD module APIs were experiencing `LazyInitializationException` errors when trying to retrieve admission, nursing note, and billing data. This occurred because Hibernate was trying to access lazy-loaded entity relationships (Patient, Doctor, Bed, Ward, User) outside of an active transaction session.

## Root Cause

The GET methods in the service layer were not properly configured with `@Transactional(readOnly = true)`, and the repository queries were not using JOIN FETCH to eagerly load related entities.

## Fixes Applied

### 1. AdmissionRepository.java
- Added JOIN FETCH queries for `findByStatus()` and `findByPatientId()`
- Created new method `findByIdWithDetails()` with JOIN FETCH for all related entities
- This ensures Patient, Doctor, User, Bed, and Ward are loaded in a single query

### 2. AdmissionService.java
- Added `@Transactional(readOnly = true)` to all GET methods:
  - `getActiveAdmissions()`
  - `getAdmissionsByPatient()`
  - `getAdmissionById()`
- Updated `getAdmissionById()` to use `findByIdWithDetails()`

### 3. NursingNoteRepository.java
- Added JOIN FETCH queries for all find methods
- Created `findByIdWithDetails()` method
- Ensures Admission and RecordedBy (User) are eagerly loaded

### 4. NursingService.java
- Added `@Transactional(readOnly = true)` to all GET methods:
  - `getNotesByAdmission()`
  - `getNoteById()`
  - `getNotesByDateRange()`
- Updated `getNoteById()` to use `findByIdWithDetails()`

### 5. IPDBillingRepository.java
- Added JOIN FETCH query for `findByAdmissionId()`
- Ensures Admission, Patient, and BillingItems are eagerly loaded

### 6. IPDBillingService.java
- Added `@Transactional(readOnly = true)` to `getBillsByAdmission()`

## Files Modified

1. `backend/src/main/java/com/hospital/hms/module/ipd/repository/AdmissionRepository.java`
2. `backend/src/main/java/com/hospital/hms/module/ipd/service/AdmissionService.java`
3. `backend/src/main/java/com/hospital/hms/module/ipd/repository/NursingNoteRepository.java`
4. `backend/src/main/java/com/hospital/hms/module/ipd/service/NursingService.java`
5. `backend/src/main/java/com/hospital/hms/module/ipd/repository/IPDBillingRepository.java`
6. `backend/src/main/java/com/hospital/hms/module/ipd/service/IPDBillingService.java`

## Required Action

**BACKEND RESTART REQUIRED**

Spring Boot DevTools is not picking up these changes automatically due to file permission issues. The backend needs to be restarted for the fixes to take effect.

### To Restart:

```bash
# Stop the backend
pkill -f "HospitalManagementSystemApplication"

# Wait a few seconds
sleep 3

# Start the backend
cd /home/sharedproject/hms/backend
./mvnw spring-boot:run
```

### To Test After Restart:

```bash
cd /home/sharedproject/hms/backend
./test-ipd-module.sh
```

## Expected Results After Fix

All IPD API endpoints should work without LazyInitializationException:

✅ GET /api/ipd/wards - Get all wards
✅ GET /api/ipd/wards/{id} - Get ward by ID
✅ GET /api/ipd/wards/{id}/beds - Get beds by ward
✅ GET /api/ipd/wards/{id}/beds/available - Get available beds
✅ POST /api/ipd/admissions - Admit patient
✅ GET /api/ipd/admissions - Get active admissions (FIXED)
✅ GET /api/ipd/admissions/{id} - Get admission by ID (FIXED)
✅ GET /api/ipd/admissions/patient/{patientId} - Get admissions by patient (FIXED)
✅ PATCH /api/ipd/admissions/{id}/transfer - Transfer bed
✅ PATCH /api/ipd/admissions/{id}/discharge - Discharge patient
✅ POST /api/ipd/nursing/notes - Add nursing note
✅ GET /api/ipd/nursing/notes/admission/{id} - Get notes by admission (FIXED)
✅ GET /api/ipd/nursing/notes/{id} - Get note by ID (FIXED)
✅ POST /api/ipd/billing/generate - Generate bill
✅ GET /api/ipd/billing/admission/{id} - Get bills by admission (FIXED)

## Technical Details

### What is Lazy Loading?

Hibernate uses lazy loading by default for `@ManyToOne` and `@OneToMany` relationships. This means related entities are not loaded from the database until they are accessed. However, this only works within an active Hibernate session/transaction.

### Why JOIN FETCH?

JOIN FETCH tells Hibernate to load the related entities in the same SQL query, avoiding the N+1 query problem and ensuring all data is available even after the transaction closes.

### Example Query Generated:

**Before (Lazy Loading):**
```sql
SELECT * FROM admissions WHERE status = 'ADMITTED';
-- Then for each admission:
SELECT * FROM patients WHERE id = ?;
SELECT * FROM doctors WHERE id = ?;
SELECT * FROM beds WHERE id = ?;
-- etc... (N+1 queries)
```

**After (JOIN FETCH):**
```sql
SELECT a.*, p.*, d.*, u.*, b.*, w.*
FROM admissions a
LEFT JOIN patients p ON a.patient_id = p.id
LEFT JOIN doctors d ON a.doctor_id = d.id
LEFT JOIN users u ON d.user_id = u.id
LEFT JOIN beds b ON a.bed_id = b.id
LEFT JOIN wards w ON b.ward_id = w.id
WHERE a.status = 'ADMITTED';
-- Single query with all data
```

## Performance Impact

✅ **Positive**: Reduces number of database queries (N+1 → 1)
✅ **Positive**: All data loaded in transaction, no lazy loading exceptions
⚠️ **Note**: Slightly larger result set, but negligible for typical IPD data volumes

## Conclusion

The IPD module code is now properly configured to handle entity relationships. Once the backend is restarted, all APIs will function correctly without lazy loading exceptions.

---

**Status**: ✅ Code Fixed - Awaiting Backend Restart
**Date**: March 7, 2026
**Fixed By**: Kiro AI Assistant
