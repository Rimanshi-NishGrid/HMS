# Backend Project Structure - Hospital Management System

## Overview
Spring Boot application for Hospital Management System with modular architecture.

**Base Package:** `com.hospital.hms`  
**Build Tool:** Maven  
**Framework:** Spring Boot  
**Database:** PostgreSQL with Flyway migrations

---

## Root Directory Structure

```
backend/
├── .mvn/                           # Maven wrapper files
├── api-docs/                       # API documentation
│   ├── postman/                    # Postman collections
│   └── API_TESTING_GUIDE.md
├── logs/                           # Application logs
├── src/                            # Source code
│   ├── main/
│   │   ├── java/                   # Java source files
│   │   └── resources/              # Configuration files
│   └── test/                       # Test files
├── target/                         # Build output
├── uploads/                        # File uploads
│   └── medicine-documents/
├── pom.xml                         # Maven configuration
├── mvnw, mvnw.cmd                  # Maven wrapper scripts
└── *.sql, *.sh, *.md              # Database scripts, test scripts, docs
```

---

## Java Source Structure

### Main Application
```
com.hospital.hms/
└── HospitalManagementSystemApplication.java    # Spring Boot main class
```

---

## Common Layer (`com.hospital.hms.common`)

### Configuration (`common/config/`)
- `JwtUtil.java` - JWT token utilities
- `PasswordEncoderConfig.java` - Password encoding configuration
- `SecurityConfig.java` - Spring Security configuration

### Controllers (`common/controller/`)
- `DataFixController.java` - Data fix and maintenance endpoints

### DTOs (`common/dto/`)
- `ApiResponse.java` - Standard API response wrapper

### Entities (`common/entity/`)
- `BaseEntity.java` - Base entity with common fields (id, timestamps)

### Enums (`common/enums/`)
- `AdminLevel.java` - Admin level enumeration
- `Gender.java` - Gender enumeration
- `UserStatus.java` - User status enumeration

### Security (`common/security/`)
- `AuthorizationService.java` - Authorization logic
- `CustomUserDetailsService.java` - User details service for authentication
- `JwtAuthenticationFilter.java` - JWT filter for request authentication

### Services (`common/service/`)
- `CodeGenerationService.java` - Generate codes (UHID, bill numbers, etc.)
- `DataInitService.java` - Initialize default data
- `FileUploadService.java` - Handle file uploads

---

## Module Layer (`com.hospital.hms.module`)

### 1. Admin Module (`module/admin/`)

**Controllers:**
- `AdminController.java` - Admin management
- `DeletionRequestController.java` - Handle deletion requests
- `DepartmentController.java` - Department management
- `SubAdminController.java` - Sub-admin management

**DTOs:**
- `CreateSuperAdminRequest.java`
- `DeletionRequestDto.java`, `DeletionRequestResponse.java`
- `DepartmentAssignmentDto.java`
- `PermissionDto.java`
- `SubAdminRequest.java`

**Entities:**
- `DeletionRequest.java` - Deletion request tracking
- `Department.java` - Hospital departments
- `FeatureToggle.java` - Feature flags
- `Permission.java` - System permissions
- `SuperAdminPermission.java` - Super admin permissions
- `UserDepartment.java` - User-department mapping

**Repositories:**
- `DeletionRequestRepository.java`
- `DepartmentRepository.java`
- `FeatureToggleRepository.java`
- `PermissionRepository.java`
- `SuperAdminPermissionRepository.java`
- `UserDepartmentRepository.java`

**Services:**
- `AdminService.java`
- `DeletionRequestService.java`
- `DepartmentService.java`
- `PermissionService.java`
- `SubAdminService.java`

---

### 2. Appointment Module (`module/appointment/`)

**Controllers:**
- `AppointmentController.java` - Appointment CRUD and management

**DTOs:**
- `AppointmentRequest.java`
- `AppointmentResponse.java`
- `AppointmentStatsResponse.java`
- `TimeSlotDto.java`

**Entities:**
- `Appointment.java` - Patient appointments

**Repositories:**
- `AppointmentRepository.java`

**Services:**
- `AppointmentService.java`

---

### 3. Auth Module (`module/auth/`)

**Controllers:**
- `AuthController.java` - Login, logout, token refresh
- `RoleController.java` - Role management
- `UserController.java` - User management

**DTOs:**
- `LoginRequest.java`, `LoginResponse.java`
- `UserRequest.java`, `UserResponse.java`

**Entities:**
- `Role.java` - User roles
- `User.java` - System users

**Repositories:**
- `RoleRepository.java`
- `UserRepository.java`

**Services:**
- `AuthService.java`
- `RoleService.java`
- `UserService.java`

---

### 4. Billing Module (`module/billing/`)

**Controllers:**
- `BillController.java` - Bill management
- `PaymentController.java` - Payment processing

**DTOs:**
- `BillingSummaryDto.java`
- `BillItemDto.java`
- `BillRequest.java`, `BillResponse.java`
- `PaymentRequest.java`, `PaymentResponse.java`

**Entities:**
- `Bill.java` - Patient bills
- `BillItem.java` - Bill line items
- `Payment.java` - Payment records

**Repositories:**
- `BillRepository.java`
- `BillItemRepository.java`
- `PaymentRepository.java`

**Services:**
- `BillService.java`
- `PaymentService.java`

---

### 5. Day Care Module (`module/daycare/`)

**Controllers:**
- `DayCareController.java` - Day care patient management

**DTOs:**
- `DayCareDto.java`
- `DayCareRequest.java`
- `DiagnosisRequest.java`
- `DischargeRequest.java`

**Entities:**
- `DayCare.java` - Day care admissions

**Repositories:**
- `DayCareRepository.java`

**Services:**
- `DayCareService.java`

---

### 6. Doctor Module (`module/doctor/`)

**Controllers:**
- `DoctorController.java` - Doctor management
- `DoctorScheduleController.java` - Doctor schedule management

**DTOs:**
- `DoctorRequest.java`, `DoctorResponse.java`
- `DoctorScheduleRequest.java`, `DoctorScheduleResponse.java`

**Entities:**
- `Doctor.java` - Doctor profiles
- `DoctorSchedule.java` - Doctor schedules

**Repositories:**
- `DoctorRepository.java`
- `DoctorScheduleRepository.java`

**Services:**
- `DoctorService.java`
- `DoctorScheduleService.java`

---

### 7. Hospital Module (`module/hospital/`)

**Controllers:**
- `HospitalController.java` - Hospital information management

**DTOs:**
- `HospitalResponse.java`

**Entities:**
- `Hospital.java` - Hospital details

**Repositories:**
- `HospitalRepository.java`

**Services:**
- `HospitalService.java`

---

### 8. IPD Module (`module/ipd/`)
**In-Patient Department**

**Controllers:**
- `AdmissionController.java` - Patient admissions
- `IPDBillingController.java` - IPD billing
- `NursingController.java` - Nursing notes
- `WardController.java` - Ward and bed management

**DTOs:**
- `AdmissionRequest.java`, `AdmissionResponse.java`
- `BedDto.java`
- `DischargeRequest.java`
- `IPDBillDto.java`, `IPDBillingItemDto.java`
- `NursingNoteDto.java`
- `TransferRequest.java`
- `WardDto.java`

**Entities:**
- `Admission.java` - Patient admissions
- `Bed.java` - Hospital beds
- `IPDBilling.java` - IPD bills
- `IPDBillingItem.java` - IPD bill items
- `NursingNote.java` - Nursing notes
- `Ward.java` - Hospital wards

**Repositories:**
- `AdmissionRepository.java`
- `BedRepository.java`
- `IPDBillingRepository.java`
- `NursingNoteRepository.java`
- `WardRepository.java`

**Services:**
- `AdmissionService.java`
- `IPDBillingService.java`
- `NursingService.java`
- `WardService.java`

---

### 9. Lab Module (`module/lab/`)

**Controllers:**
- `LabOrderController.java` - Lab test orders
- `LabResultController.java` - Lab test results
- `LabTestTemplateController.java` - Lab test templates

**DTOs:**
- `LabOrderRequest.java`, `LabOrderResponse.java`
- `LabResultRequest.java`, `LabResultResponse.java`
- `LabSummaryDto.java`
- `LabTestTemplateDto.java`

**Entities:**
- `LabOrder.java` - Lab orders
- `LabOrderItem.java` - Lab order items
- `LabResult.java` - Lab results
- `LabResultParameter.java` - Lab result parameters
- `LabTestTemplate.java` - Lab test templates

**Repositories:**
- `LabOrderRepository.java`
- `LabOrderItemRepository.java`
- `LabResultRepository.java`
- `LabResultParameterRepository.java`
- `LabTestTemplateRepository.java`

**Services:**
- `CriticalValueAlertService.java` - Critical value alerts
- `LabOrderService.java`
- `LabPdfService.java` - Generate lab reports
- `LabResultService.java`
- `LabTestTemplateService.java`

---

### 10. OPD Module (`module/opd/`)
**Out-Patient Department**

**Controllers:**
- `OpdVisitController.java` - OPD visits
- `PrescriptionController.java` - Prescriptions

**DTOs:**
- `OpdVisitRequest.java`, `OpdVisitResponse.java`
- `PrescriptionItemDto.java`
- `PrescriptionRequest.java`, `PrescriptionResponse.java`
- `VitalSignsDto.java`

**Entities:**
- `OpdVisit.java` - OPD visits
- `Prescription.java` - Prescriptions
- `PrescriptionItem.java` - Prescription items
- `VitalSigns.java` - Patient vital signs

**Repositories:**
- `OpdVisitRepository.java`
- `PrescriptionRepository.java`
- `VitalSignsRepository.java`

**Services:**
- `OpdVisitService.java`
- `PrescriptionService.java`

---

### 11. Patient Module (`module/patient/`)

**Controllers:**
- `PatientController.java` - Patient registration and management

**DTOs:**
- `PatientRequest.java`, `PatientResponse.java`

**Entities:**
- `Patient.java` - Patient records

**Repositories:**
- `PatientRepository.java`

**Services:**
- `PatientService.java`

---

### 12. Pharmacy Module (`module/pharmacy/`)
**Most comprehensive module**

**Controllers (21 controllers):**
- `CustomerPaymentController.java` - Customer payments
- `DispensingController.java` - Medicine dispensing
- `MedicineController.java` - Medicine management
- `PharmacyAccountsController.java` - Accounts management
- `PharmacyAnalyticsController.java` - Analytics
- `PharmacyController.java` - General pharmacy operations
- `PharmacyCustomerController.java` - Customer management
- `PharmacyExpenseController.java` - Expense tracking
- `PharmacyIncomeController.java` - Income tracking
- `PharmacyReportsController.java` - Reports
- `PharmacySaleController.java` - Sales
- `PurchaseInvoiceController.java` - Purchase invoices
- `PurchaseReturnController.java` - Purchase returns
- `SalesInvoiceController.java` - Sales invoices
- `SalesReturnController.java` - Sales returns
- `StockAdjustmentController.java` - Stock adjustments
- `StockController.java` - Stock queries
- `StockManagementController.java` - Stock management
- `SupplierPaymentController.java` - Supplier payments
- `VendorBillingController.java` - Vendor billing
- `VendorController.java` - Vendor management

**DTOs (38 DTOs):**
- Customer: `CustomerPaymentRequest.java`, `PharmacyCustomerRequest.java`
- Dispensing: `DispensingItemDto.java`, `DispensingItemResponseDto.java`, `DispensingRequest.java`, `DispensingResponse.java`
- Financial: `ExpenseRequest.java`, `IncomeRequest.java`
- Medicine: `MedicineBatchDto.java`
- Analytics: `PharmacyAnalyticsResponse.java`, `PharmacyDashboardResponse.java`, `PharmacySummaryDto.java`
- Reports: `ExpiryReportResponse.java`, `ProfitLossResponse.java`, `SalesReportResponse.java`, `StockReportResponse.java`
- Purchase: `PurchaseInvoiceRequest.java`, `PurchaseOrderRequest.java`, `PurchaseReturnRequest.java`
- Sales: `PharmacySaleItemRequest.java`, `PharmacySaleRequest.java`, `SalesInvoiceItemRequest.java`, `SalesInvoiceRequest.java`, `SalesInvoiceResponse.java`, `SalesReturnRequest.java`
- Stock: `StockAdjustmentRequest.java`, `StockAlertDto.java`, `StockTransactionRequest.java`, `StockTransferRequest.java`
- Vendor: `SupplierPaymentRequest.java`, `VendorBillingItemRequest.java`, `VendorBillingRequest.java`, `VendorDto.java`

**Entities (32 entities):**
- Stock: `BackupStock.java`, `CounterStock.java`, `MedicineBatch.java`, `StockAdjustment.java`, `StockAlertConfig.java`, `StockTransaction.java`, `StockTransfer.java`
- Medicine: `Medicine.java`
- Customer: `CustomerPayment.java`, `PharmacyCustomer.java`
- Dispensing: `Dispensing.java`, `DispensingItem.java`
- Financial: `PharmacyExpense.java`, `PharmacyIncome.java`
- Sales: `PharmacySale.java`, `PharmacySaleItem.java`, `SalesInvoice.java`, `SalesInvoiceItem.java`, `SalesReturn.java`, `SalesReturnItem.java`
- Purchase: `PurchaseInvoice.java`, `PurchaseInvoiceItem.java`, `PurchaseOrder.java`, `PurchaseReturn.java`, `PurchaseReturnItem.java`
- Vendor: `Vendor.java`, `VendorBilling.java`, `VendorBillingItem.java`, `SupplierPayment.java`

**Repositories (26 repositories):**
- `BackupStockRepository.java`
- `CounterStockRepository.java`
- `CustomerPaymentRepository.java`
- `DispensingItemRepository.java`
- `DispensingRepository.java`
- `MedicineBatchRepository.java`
- `MedicineRepository.java`
- `PharmacyCustomerRepository.java`
- `PharmacyExpenseRepository.java`
- `PharmacyIncomeRepository.java`
- `PharmacySaleItemRepository.java`
- `PharmacySaleRepository.java`
- `PurchaseInvoiceRepository.java`
- `PurchaseOrderRepository.java`
- `PurchaseReturnRepository.java`
- `SalesInvoiceRepository.java`
- `SalesReturnRepository.java`
- `StockAdjustmentRepository.java`
- `StockTransactionRepository.java`
- `StockTransferRepository.java`
- `SupplierPaymentRepository.java`
- `VendorBillingRepository.java`
- `VendorRepository.java`

**Services (23 services):**
- `CustomerPaymentService.java`
- `DispensingService.java`
- `MedicineService.java`
- `PharmacyAccountsService.java`
- `PharmacyAnalyticsService.java`
- `PharmacyCustomerService.java`
- `PharmacyDashboardService.java`
- `PharmacyExpenseService.java`
- `PharmacyIncomeService.java`
- `PharmacyReportsService.java`
- `PharmacySaleService.java`
- `PurchaseInvoiceService.java`
- `PurchaseReturnService.java`
- `SalesInvoiceService.java`
- `SalesReturnService.java`
- `StockAdjustmentService.java`
- `StockAlertService.java`
- `StockManagementService.java`
- `StockService.java`
- `SupplierPaymentService.java`
- `VendorBillingService.java`
- `VendorService.java`

---

### 13. Subscription Module (`module/subscription/`)
**Empty module - placeholder for future implementation**

---

## Resources Structure

```
src/main/resources/
├── db/
│   └── migration/
│       └── V26__create_day_care_table.sql    # Flyway migration
├── application.yaml                           # Main configuration
├── application-local.backup.yaml              # Backup configuration
└── logback-spring.xml                         # Logging configuration
```

---

## Database Scripts (Root Level)

**Setup Scripts:**
- `database-setup.sql` - Initial database setup
- `setup-database.sh` - Database setup script

**Schema Modifications:**
- `add-*.sql` - Various schema additions
- `create-*.sql` - Table creation scripts
- `fix-*.sql` - Schema fixes

**Data Scripts:**
- `backfill-*.sql` - Data backfill scripts
- `update-*.sql` - Data update scripts
- `grant-admin-permissions.sql` - Permission grants
- `cleanup-test-data.sql` - Test data cleanup

---

## Test Scripts

**Module Testing:**
- `test-ipd-module.sh`
- `test-opd-module.sh`
- `test-pharmacy-module.sh`
- `test-lab-module.sh`
- `test-nurse-module.sh`
- `test-daycare-module.sh`
- `test-daycare-debug.sh`
- `test-daycare-simple.sh`

**Integration Testing:**
- `test-patient-registration.sh`
- `test-opd-integration.sh`
- `test-doctor-patients-endpoint.sh`

**Comprehensive Testing:**
- `comprehensive-api-test.sh`
- `test-apis.sh`

**Deployment:**
- `deploy-lab-module.sh`
- `restart-and-test-ipd.sh`

**Status Checks:**
- `check-backend-status.sh`

---

## Documentation Files

**API Documentation:**
- `API_DOCUMENTATION_SUMMARY.md`
- `API_ENDPOINTS_COMPLETE.md`
- `API_TESTING_GUIDE.md`
- `API_TEST_RESULTS.md`
- `API_PATH_CORRECTIONS.md`

**Module Documentation:**
- `IPD_MODULE_TEST_REPORT.md`
- `IPD_FIX_SUMMARY.md`
- `DAYCARE_MODULE_FIX_REPORT.md`
- `ALL_MODULES_FIX_SUMMARY.md`

**Backend Status:**
- `BACKEND_STATUS.md`
- `BACKEND_COMPLETE_SUMMARY.md`
- `BACKEND_TEST_SUMMARY.md`
- `100_PERCENT_SUCCESS.md`

**Setup Guides:**
- `JAVA_SETUP.md`
- `INTELLIJ_DATABASE_SETUP.md`
- `QUICK_FIX.md`
- `QUICK_REFERENCE.md`
- `PROJECT_SUMMARY.md`
- `HELP.md`

**Fix Documentation:**
- `COMPLETE_API_FIX_SUMMARY.md`
- `DATA_FIX_API_SUMMARY.md`
- `DATA_FIX_API_DOCUMENTATION.md`
- `DOCTORS_API_FIX_SUMMARY.md`
- `NEW_ENDPOINTS_ADDED.md`
- `POSTMAN_COLLECTION_UPDATES.md`
- `FINAL_API_TEST_RESULTS.md`

---

## Module Statistics

| Module | Controllers | Services | Entities | Repositories | DTOs |
|--------|------------|----------|----------|--------------|------|
| Admin | 4 | 5 | 6 | 6 | 6 |
| Appointment | 1 | 1 | 1 | 1 | 4 |
| Auth | 3 | 3 | 2 | 2 | 4 |
| Billing | 2 | 2 | 3 | 3 | 6 |
| Day Care | 1 | 1 | 1 | 1 | 4 |
| Doctor | 2 | 2 | 2 | 2 | 4 |
| Hospital | 1 | 1 | 1 | 1 | 1 |
| IPD | 4 | 4 | 6 | 5 | 9 |
| Lab | 3 | 5 | 5 | 5 | 6 |
| OPD | 2 | 2 | 4 | 3 | 6 |
| Patient | 1 | 1 | 1 | 1 | 2 |
| Pharmacy | 21 | 23 | 32 | 26 | 38 |
| **TOTAL** | **45** | **50** | **64** | **56** | **90** |

---

## Architecture Patterns

**Layered Architecture:**
1. **Controller Layer** - REST endpoints, request validation
2. **Service Layer** - Business logic
3. **Repository Layer** - Data access (Spring Data JPA)
4. **Entity Layer** - Domain models
5. **DTO Layer** - Data transfer objects

**Common Patterns:**
- Repository pattern for data access
- Service layer for business logic
- DTO pattern for API contracts
- Base entity for common fields
- JWT-based authentication
- Role-based authorization

**Key Technologies:**
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL
- Flyway (database migrations)
- JWT (authentication)
- Logback (logging)
- Maven (build)

---

## API Structure

**Base URL:** `/api`

**Module Endpoints:**
- `/api/admin/*` - Admin operations
- `/api/appointments/*` - Appointments
- `/api/auth/*` - Authentication
- `/api/billing/*` - Billing
- `/api/daycare/*` - Day care
- `/api/doctors/*` - Doctors
- `/api/hospital/*` - Hospital info
- `/api/ipd/*` - IPD operations
- `/api/lab/*` - Lab operations
- `/api/opd/*` - OPD operations
- `/api/patients/*` - Patients
- `/api/pharmacy/*` - Pharmacy operations

---

## Build & Run

**Build:**
```bash
./mvnw clean install
```

**Run:**
```bash
./mvnw spring-boot:run
```

**Test:**
```bash
./mvnw test
```

---

## Configuration Files

**application.yaml** - Main configuration
- Database connection
- Server port
- JWT settings
- File upload settings
- Logging configuration

**logback-spring.xml** - Logging configuration
- Console logging
- File logging (logs/hms-application.log)
- SQL logging (logs/hms-sql.log)

---

## Notes

- Pharmacy module is the most comprehensive with 21 controllers
- All modules follow consistent layering pattern
- Common layer provides shared utilities and security
- Subscription module is a placeholder for future features
- Extensive test coverage with module-specific test scripts
- Comprehensive API documentation and Postman collections
