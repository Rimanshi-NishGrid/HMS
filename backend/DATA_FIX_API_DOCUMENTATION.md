# Data Fix API Documentation

## Overview
The Data Fix API provides utility endpoints for database maintenance, data verification, and troubleshooting. These endpoints are useful for administrators to check and fix data integrity issues.

## Controller
`DataFixController.java` - Located in `com.hospital.hms.common.controller`

## Base URL
```
http://localhost:8080/api/data-fix
```

## Endpoints

### 1. Test Doctors
**GET** `/api/data-fix/test-doctors`

Retrieves all doctors with their associated hospital information for testing purposes.

#### Response
```json
{
  "success": true,
  "message": "Doctors retrieved successfully",
  "data": [
    {
      "id": 1,
      "firstName": "Tanya",
      "lastName": "Singh",
      "specialization": "Surgeon",
      "registrationNumber": "10",
      "consultationFee": 1000.00,
      "experienceYears": 6,
      "hospitalId": 1
    }
  ]
}
```

#### Use Cases
- Verify doctor data is correctly associated with hospitals
- Test doctor retrieval functionality
- Debug doctor-related issues

---

### 2. Verify Data
**GET** `/api/data-fix/verify-data`

Performs comprehensive data verification across the system, checking for data integrity issues.

#### Response
```json
{
  "success": true,
  "message": "Data verification completed",
  "data": {
    "usersWithoutHospital": 0,
    "totalUsers": 8,
    "totalDoctors": 3,
    "totalSuperAdmins": 3,
    "totalPatients": 1
  }
}
```

#### Response Fields
- `usersWithoutHospital` - Count of users not associated with any hospital (should be 0)
- `totalUsers` - Total number of users in the system
- `totalDoctors` - Total number of doctors associated with hospital
- `totalSuperAdmins` - Total number of super admin users
- `totalPatients` - Total number of patients in the system

#### Use Cases
- Health check for data integrity
- Verify all users are properly associated with hospitals
- Get system statistics
- Troubleshoot data issues

---

### 3. Fix Hospital Associations
**GET** `/api/data-fix/fix-hospital-associations`

Automatically fixes users that are not associated with any hospital by assigning them to hospital ID 1.

#### Response
```json
{
  "success": true,
  "message": "Hospital associations fixed successfully",
  "data": {
    "usersWithoutHospitalBefore": 0,
    "usersUpdated": 0,
    "usersWithoutHospitalAfter": 0,
    "doctorsWithHospital": 3,
    "patientsWithHospital": 1
  }
}
```

#### Response Fields
- `usersWithoutHospitalBefore` - Count before fix
- `usersUpdated` - Number of users that were updated
- `usersWithoutHospitalAfter` - Count after fix (should be 0)
- `doctorsWithHospital` - Total doctors with hospital association
- `patientsWithHospital` - Total patients with hospital association

#### Use Cases
- Fix orphaned users without hospital associations
- Data migration cleanup
- Resolve data integrity issues
- System maintenance

---

## Testing

### Using cURL

#### Test Doctors
```bash
curl -s http://localhost:8080/api/data-fix/test-doctors | jq '.'
```

#### Verify Data
```bash
curl -s http://localhost:8080/api/data-fix/verify-data | jq '.'
```

#### Fix Hospital Associations
```bash
curl -s http://localhost:8080/api/data-fix/fix-hospital-associations | jq '.'
```

### Using Postman
Import the updated Postman collection which includes these endpoints in the "Data Fix" section.

## Security
- These endpoints are accessible without authentication for debugging purposes
- In production, consider adding `@PreAuthorize("hasRole('SUPER_ADMIN')")` annotation
- CORS is enabled for localhost:5173 and localhost:5174

## Error Handling
All endpoints return standardized error responses:
```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

## Implementation Details

### Technology Stack
- Spring Boot REST Controller
- JdbcTemplate for direct SQL queries
- Lombok for logging and constructor injection
- Cross-origin support for frontend integration

### Database Queries
The controller uses direct SQL queries via JdbcTemplate for:
- Performance optimization
- Complex joins across multiple tables
- Batch updates for data fixes

## Best Practices

### When to Use
1. **test-doctors**: During development and testing
2. **verify-data**: Regular health checks, before/after migrations
3. **fix-hospital-associations**: After data imports, migrations, or when data integrity issues are detected

### Monitoring
- Check logs for execution details
- Monitor response times for large datasets
- Track `usersUpdated` count in fix operations

## Future Enhancements
Potential additions:
- Fix patient associations
- Verify role assignments
- Check for orphaned records
- Data consistency reports
- Automated data cleanup schedules

## Related Documentation
- `BACKEND_COMPLETE_SUMMARY.md` - Complete backend documentation
- `API_ENDPOINTS_COMPLETE.md` - All API endpoints
- `POSTMAN_COLLECTION_UPDATES.md` - Postman collection changes
