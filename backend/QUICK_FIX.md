# Quick Fix for IntelliJ "Cannot Resolve Column" Warnings

## Option 1: Automated Setup (Recommended)

```bash
# Run this script to set up everything
cd backend
./setup-database.sh

# Then start the application once
./mvnw spring-boot:run
# Wait for it to start, then stop it (Ctrl+C)
```

## Option 2: Manual IntelliJ Configuration

### In the Database Dialog (the one you have open):

1. **Fill in these exact values:**
   ```
   Host: localhost
   Port: 5432
   User: hmsadmin
   Password: hms123
   Database: hms_db
   ```

2. **Click "Schemas" tab**
   - Uncheck `public`
   - Check `hms` ✓

3. **Click "Test Connection"**
   - If it fails, run `./setup-database.sh` first

4. **Click "OK"**

5. **Right-click the data source → "Assign Data Sources..."**
   - Check your project
   - Click OK

6. **File → Invalidate Caches → Invalidate and Restart**

## Option 3: Disable the Warning (Quick but not recommended)

1. **File → Settings** (Ctrl+Alt+S)
2. **Editor → Inspections**
3. **SQL → Unresolved reference**
4. Uncheck it
5. Click OK

## Verify It Works

After setup, in any entity file:
- No red underlines on `@Column(name = "...")`
- Ctrl+Click on column name navigates to database
- Autocomplete works for column names

## Still Not Working?

Run these commands:

```bash
# Check if PostgreSQL is running
sudo systemctl status postgresql

# Check if database exists
psql -U hmsadmin -d hms_db -h localhost -c "\dn"
# Should show 'hms' schema

# Check if tables exist
psql -U hmsadmin -d hms_db -h localhost -c "\dt hms.*"
# Should show all tables
```

If no tables exist, run the application once:
```bash
./mvnw spring-boot:run
```

## The Root Cause

IntelliJ needs:
1. ✅ Database connection configured
2. ✅ Correct schema selected (`hms`, not `public`)
3. ✅ Tables created (by running the app once)
4. ✅ Data source assigned to project

Without these, IntelliJ can't validate column names.
