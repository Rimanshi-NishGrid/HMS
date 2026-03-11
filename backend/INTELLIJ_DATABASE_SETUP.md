# IntelliJ Database Setup Guide

## Problem
IntelliJ shows "Cannot resolve column" warnings because it doesn't have database schema information.

## Solution

### Step 1: Ensure PostgreSQL is Running

```bash
# Check if PostgreSQL is running
sudo systemctl status postgresql

# If not running, start it
sudo systemctl start postgresql
```

### Step 2: Create Database and User

```bash
# Connect to PostgreSQL as superuser
sudo -u postgres psql

# Run these commands in psql:
CREATE DATABASE hms_db;
CREATE USER hmsadmin WITH PASSWORD 'hms123';
GRANT ALL PRIVILEGES ON DATABASE hms_db TO hmsadmin;

# Exit psql
\q
```

### Step 3: Create Schema

```bash
# Connect to hms_db as hmsadmin
psql -U hmsadmin -d hms_db -h localhost

# Run the database-setup.sql script
\i database-setup.sql

# Or manually run:
CREATE SCHEMA IF NOT EXISTS hms;
GRANT ALL ON SCHEMA hms TO hmsadmin;

# Exit
\q
```

### Step 4: Run Spring Boot Application Once

This will create all tables automatically via Hibernate:

```bash
cd backend
./mvnw spring-boot:run
```

Wait for the application to start completely, then stop it (Ctrl+C).

### Step 5: Configure IntelliJ Database Connection

1. **Open Database Tool Window**
   - View → Tool Windows → Database
   - Or press `Ctrl+Shift+F12` (Linux/Windows) / `Cmd+Shift+F12` (Mac)

2. **Add Data Source**
   - Click `+` button → Data Source → PostgreSQL
   
3. **Fill in Connection Details:**
   ```
   Name: hms_db@localhost
   Host: localhost
   Port: 5432
   Authentication: User & Password
   User: hmsadmin
   Password: hms123
   Database: hms_db
   URL: jdbc:postgresql://localhost:5432/hms_db?currentSchema=hms
   ```

4. **Download Driver** (if prompted)
   - Click "Download missing driver files"
   - Wait for download to complete

5. **Configure Schemas**
   - Click on "Schemas" tab
   - **IMPORTANT:** Uncheck `public` schema
   - **Check only `hms` schema**
   - This ensures IntelliJ only looks at your application schema

6. **Test Connection**
   - Click "Test Connection" button
   - Should show "Succeeded" with green checkmark

7. **Apply and OK**

### Step 6: Assign Data Source to Project

1. In Database tool window, right-click on your data source (`hms_db@localhost`)
2. Select **"Assign Data Sources..."**
3. In the dialog:
   - Check your project: `hospital-management-system`
   - Check the backend module
4. Click OK

### Step 7: Configure JPA Data Sources

1. Go to **File → Project Structure** (Ctrl+Alt+Shift+S)
2. Select **Modules** → **backend**
3. Click on **JPA** facet (if not present, add it)
4. Set **Default JPA Provider:** Hibernate
5. Add **persistence.xml** location (if needed)
6. Click OK

### Step 8: Refresh Database Schema

1. In Database tool window, right-click on your data source
2. Select **"Refresh"** or press F5
3. Expand: `hms_db` → `schemas` → `hms` → `tables`
4. You should see all your tables

### Step 9: Verify

1. Open any entity file (e.g., `Dispensing.java`)
2. The "Cannot resolve column" warnings should be gone
3. You should see autocomplete for column names
4. Ctrl+Click on column names should navigate to database

## Troubleshooting

### Issue: "Cannot resolve column" still appears

**Solution:**
1. File → Invalidate Caches → Invalidate and Restart
2. After restart, refresh database connection
3. Re-assign data source to project

### Issue: "Connection refused"

**Solution:**
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Check PostgreSQL is listening on port 5432
sudo netstat -plnt | grep 5432

# Check pg_hba.conf allows local connections
sudo nano /etc/postgresql/*/main/pg_hba.conf
# Ensure this line exists:
# host    all             all             127.0.0.1/32            md5
```

### Issue: "Schema 'hms' not found"

**Solution:**
```bash
# Connect to database
psql -U hmsadmin -d hms_db -h localhost

# Create schema
CREATE SCHEMA IF NOT EXISTS hms;

# Verify
\dn
```

### Issue: "Authentication failed"

**Solution:**
```bash
# Reset password
sudo -u postgres psql
ALTER USER hmsadmin WITH PASSWORD 'hms123';
\q
```

## Quick Setup Script

Create a file `setup-db.sh`:

```bash
#!/bin/bash

echo "Setting up HMS Database..."

# Create database and user
sudo -u postgres psql << EOF
CREATE DATABASE hms_db;
CREATE USER hmsadmin WITH PASSWORD 'hms123';
GRANT ALL PRIVILEGES ON DATABASE hms_db TO hmsadmin;
\q
EOF

# Create schema
psql -U hmsadmin -d hms_db -h localhost << EOF
CREATE SCHEMA IF NOT EXISTS hms;
GRANT ALL ON SCHEMA hms TO hmsadmin;
\q
EOF

echo "Database setup complete!"
echo "Now run: ./mvnw spring-boot:run"
```

Make it executable and run:
```bash
chmod +x setup-db.sh
./setup-db.sh
```

## Alternative: Disable IntelliJ Inspections

If you don't want to configure the database connection, you can disable the inspection:

1. **File → Settings** (Ctrl+Alt+S)
2. **Editor → Inspections**
3. **SQL → Unresolved reference**
4. Uncheck "Unresolved reference"
5. Click OK

**Note:** This hides the warnings but doesn't provide database autocomplete features.

## Benefits of Proper Setup

✅ No more "Cannot resolve column" warnings
✅ Autocomplete for column names
✅ Navigate to database schema from code
✅ SQL validation in @Query annotations
✅ Database diagram generation
✅ Quick database queries from IDE

## Summary

The key points are:
1. Database must be running with schema created
2. IntelliJ needs the PostgreSQL driver
3. Data source must be configured with correct schema (`hms`, not `public`)
4. Data source must be assigned to your project
5. Run the application once to let Hibernate create tables

After following these steps, IntelliJ will have full database awareness and all warnings will disappear.
