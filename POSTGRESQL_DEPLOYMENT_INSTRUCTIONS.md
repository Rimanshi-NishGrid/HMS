# PostgreSQL Deployment Instructions for Medicine Enhancements

## ✅ CORRECTED FOR POSTGRESQL DATABASE

Since your database is PostgreSQL (not MySQL), here are the correct deployment commands:

## 🚀 Deployment Steps

### 1. Run Database Migration (PostgreSQL)
```bash
# Medicine enhancements migration
psql -h localhost -U hmsadmin -d hms_db -f backend/add-medicine-enhancements.sql

# Pharmacy roles migration (if needed for user management)
psql -h localhost -U hmsadmin -d hms_db -f backend/add-pharmacy-roles.sql
```

### 2. Alternative Connection Method
If you need to enter password interactively:
```bash
# Connect to PostgreSQL and run the script
psql -h localhost -U hmsadmin -d hms_db
\i backend/add-medicine-enhancements.sql
\q
```

### 3. Verify Migration
```bash
# Check if columns were added successfully
psql -h localhost -U hmsadmin -d hms_db -c "
SELECT column_name, data_type, is_nullable, column_default 
FROM information_schema.columns 
WHERE table_schema = 'hms' 
  AND table_name = 'medicines' 
  AND column_name IN ('invoice_document_path', 'patient_category', 'payment_status');"
```

### 4. Restart Backend Server
```bash
cd backend
mvn spring-boot:run
```

### 5. Create Upload Directory
```bash
mkdir -p uploads/medicine-documents
chmod 755 uploads
```

## 🎯 What the Migration Does

### New Columns Added:
- `invoice_document_path` - Stores file path for uploaded documents
- `invoice_document_name` - Original filename
- `invoice_document_type` - MIME type (PDF, JPG, etc.)
- `invoice_document_size` - File size in bytes
- `payment_status` - PENDING, PAID, PARTIAL (default: PENDING)
- `payment_reference` - Payment notes/reference
- `patient_category` - OPD, IPD, DAYCARE, EMERGENCY, WALKING_CUSTOMER (default: WALKING_CUSTOMER)

### Indexes Created:
- `idx_medicines_patient_category` - For fast category filtering
- `idx_medicines_payment_status` - For payment status queries

## 🧪 Test After Deployment

1. **Check Database**:
   ```bash
   psql -h localhost -U hmsadmin -d hms_db -c "\d hms.medicines"
   ```

2. **Test Frontend**:
   - Navigate to `/pharmacy/medicines/add`
   - Verify patient category dropdown appears
   - Test file upload functionality
   - Check payment status options

3. **Test API**:
   ```bash
   # Test file upload endpoint
   curl -X POST http://localhost:8080/api/medicines/with-document \
     -H "Content-Type: multipart/form-data" \
     -F "hospitalId=1" \
     -F "medicineName=Test Medicine" \
     -F "patientCategory=OPD" \
     -F "paymentStatus=PENDING"
   ```

## 🔧 Troubleshooting

### If Migration Fails:
1. **Check PostgreSQL Connection**:
   ```bash
   psql -h localhost -U hmsadmin -d hms_db -c "SELECT version();"
   ```

2. **Check Schema Exists**:
   ```bash
   psql -h localhost -U hmsadmin -d hms_db -c "SELECT schema_name FROM information_schema.schemata WHERE schema_name = 'hms';"
   ```

3. **Check Table Exists**:
   ```bash
   psql -h localhost -U hmsadmin -d hms_db -c "SELECT table_name FROM information_schema.tables WHERE table_schema = 'hms' AND table_name = 'medicines';"
   ```

### If Columns Already Exist:
The migration uses `ADD COLUMN IF NOT EXISTS` so it's safe to run multiple times.

## ✅ Ready to Use!

After successful migration, your medicine module will have:
- ✅ File upload functionality for invoices/documents
- ✅ Patient category selection (OPD, IPD, Daycare, Emergency, Walking Customer)
- ✅ Payment status tracking (Pending, Paid, Partial)
- ✅ Enhanced user interface with all new features

The system is now ready for production use with PostgreSQL! 🎉