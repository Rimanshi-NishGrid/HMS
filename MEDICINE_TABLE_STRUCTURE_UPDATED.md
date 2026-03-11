# Medicine Table Structure - UPDATED ✅

## New Columns Added

| Column Name | Data Type | Description |
|------------|-----------|-------------|
| **batch_number** | VARCHAR(100) | Batch number for medicine tracking |
| **gst_percentage** | DECIMAL(5,2) | GST percentage (e.g., 5.00, 12.00, 18.00) |
| **purchase_price** | DECIMAL(10,2) | Price at which medicine was purchased from vendor |
| **sell_price** | DECIMAL(10,2) | Actual selling price to customer |
| **profit** | DECIMAL(10,2) | **AUTO-CALCULATED**: sell_price - purchase_price |

## Complete Medicine Table Structure

### Identification & Basic Info
- **id** (BIGINT) - Primary key
- **medicine_code** (VARCHAR(50)) - Unique code (e.g., YAS-MED-2026-0001)
- **medicine_name** (VARCHAR(200)) - Medicine name
- **generic_name** (VARCHAR(200)) - Generic/scientific name
- **category** (VARCHAR(100)) - TABLET, CAPSULE, SYRUP, INJECTION, etc.
- **manufacturer** (VARCHAR(200)) - Manufacturer name
- **strength** (VARCHAR(50)) - e.g., 500mg, 10ml
- **unit** (VARCHAR(20)) - STRIP, BOTTLE, VIAL, TUBE, etc.
- **composition** (VARCHAR(500)) - Chemical composition

### Pricing Information (NEW + EXISTING)
- **batch_number** (VARCHAR(100)) - 🆕 Batch tracking number
- **gst_percentage** (DECIMAL(5,2)) - 🆕 GST % (default: 0.00)
- **purchase_price** (DECIMAL(10,2)) - 🆕 Purchase cost per unit
- **unit_price** (DECIMAL(10,2)) - Base unit price
- **mrp** (DECIMAL(10,2)) - Maximum Retail Price
- **sell_price** (DECIMAL(10,2)) - 🆕 Actual selling price
- **profit** (DECIMAL(10,2)) - 🆕 **AUTO-CALCULATED** (sell_price - purchase_price)

### Stock Management
- **available_quantity** (INTEGER) - Current stock available
- **reserved_quantity** (INTEGER) - Stock reserved for orders
- **minimum_stock_level** (INTEGER) - Minimum stock threshold
- **reorder_level** (INTEGER) - Reorder point

### Dates
- **manufacturing_date** (DATE) - Manufacturing date
- **expiry_date** (DATE) - Expiry date
- **created_at** (TIMESTAMP) - Record creation time
- **updated_at** (TIMESTAMP) - Last update time

### Additional Information
- **storage_conditions** (VARCHAR(200)) - Storage requirements
- **description** (TEXT) - Detailed description
- **side_effects** (TEXT) - Known side effects
- **dosage_instructions** (TEXT) - How to take the medicine
- **dosage_form** (VARCHAR(50)) - Form of medicine
- **prescription_required** (BOOLEAN) - Requires prescription?
- **is_active** (BOOLEAN) - Is medicine active?
- **is_discontinued** (BOOLEAN) - Is medicine discontinued?

## Profit Calculation

The **profit** column is **automatically calculated** by the database:

```sql
profit = sell_price - purchase_price
```

### Example:
- Purchase Price: ₹50.00
- Sell Price: ₹75.00
- **Profit: ₹25.00** (automatically calculated)

## Usage Example

```sql
-- Insert medicine with new pricing fields
INSERT INTO medicines (
    medicine_code, medicine_name, generic_name, category,
    batch_number, gst_percentage, purchase_price, mrp, sell_price,
    available_quantity, is_active
) VALUES (
    'YAS-MED-2026-0001', 'Paracetamol 500mg', 'Acetaminophen', 'TABLET',
    'BATCH-2026-001', 18.00, 50.00, 100.00, 75.00,
    100, true
);

-- Profit will be automatically calculated as: 75.00 - 50.00 = 25.00
```

## Next Steps

1. ✅ Database columns added
2. ✅ Medicine entity updated
3. ⏳ Update CreateMedicineModal to include new fields
4. ⏳ Update MedicinesPage table to display new columns
5. ⏳ Restart backend to apply entity changes

## Status
✅ Database migration complete
✅ Entity updated
⚠️ Backend restart required
⚠️ Frontend forms need updating
