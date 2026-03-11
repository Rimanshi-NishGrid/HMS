-- Insert sample medicines if none exist
INSERT INTO medicines (medicine_name, manufacturer, medicine_type, mrp, sell_price, stock_quantity, reorder_level, expiry_date, created_at, updated_at, is_active)
SELECT 'Paracetamol 500mg', 'ABC Pharma', 'TABLET', 10.00, 8.50, 100, 20, '2025-12-31', NOW(), NOW(), true
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE medicine_name = 'Paracetamol 500mg');

INSERT INTO medicines (medicine_name, manufacturer, medicine_type, mrp, sell_price, stock_quantity, reorder_level, expiry_date, created_at, updated_at, is_active)
SELECT 'Amoxicillin 250mg', 'XYZ Pharma', 'CAPSULE', 25.00, 22.00, 50, 10, '2025-11-30', NOW(), NOW(), true
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE medicine_name = 'Amoxicillin 250mg');

INSERT INTO medicines (medicine_name, manufacturer, medicine_type, mrp, sell_price, stock_quantity, reorder_level, expiry_date, created_at, updated_at, is_active)
SELECT 'Cough Syrup', 'DEF Pharma', 'SYRUP', 45.00, 40.00, 25, 5, '2025-10-31', NOW(), NOW(), true
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE medicine_name = 'Cough Syrup');

INSERT INTO medicines (medicine_name, manufacturer, medicine_type, mrp, sell_price, stock_quantity, reorder_level, expiry_date, created_at, updated_at, is_active)
SELECT 'Vitamin D3', 'GHI Pharma', 'TABLET', 120.00, 110.00, 75, 15, '2026-06-30', NOW(), NOW(), true
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE medicine_name = 'Vitamin D3');

INSERT INTO medicines (medicine_name, manufacturer, medicine_type, mrp, sell_price, stock_quantity, reorder_level, expiry_date, created_at, updated_at, is_active)
SELECT 'Aspirin 75mg', 'JKL Pharma', 'TABLET', 15.00, 12.50, 200, 30, '2025-09-30', NOW(), NOW(), true
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE medicine_name = 'Aspirin 75mg');

-- Check if medicines were inserted
SELECT COUNT(*) as total_medicines FROM medicines WHERE is_active = true;