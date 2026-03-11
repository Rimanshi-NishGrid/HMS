-- Add missing fields to vendor table
ALTER TABLE vendor ADD COLUMN IF NOT EXISTS company VARCHAR(200);
ALTER TABLE vendor ADD COLUMN IF NOT EXISTS gst_number VARCHAR(50);
ALTER TABLE vendor ADD COLUMN IF NOT EXISTS balance DECIMAL(10, 2) DEFAULT 0.00;

-- Stock Adjustment Table
CREATE TABLE IF NOT EXISTS stock_adjustment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    adjustment_number VARCHAR(50) UNIQUE NOT NULL,
    medicine_id BIGINT NOT NULL,
    adjustment_type VARCHAR(20) NOT NULL, -- ADD, REMOVE, DAMAGE, EXPIRED, CORRECTION
    quantity INT NOT NULL,
    reason TEXT,
    batch_number VARCHAR(50),
    stock_location VARCHAR(20), -- COUNTER, BACKUP
    adjusted_by BIGINT,
    adjustment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (medicine_id) REFERENCES medicine(id),
    FOREIGN KEY (adjusted_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Stock Alert Configuration Table
CREATE TABLE IF NOT EXISTS stock_alert_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medicine_id BIGINT NOT NULL,
    min_stock_level INT NOT NULL DEFAULT 10,
    reorder_level INT NOT NULL DEFAULT 20,
    max_stock_level INT,
    alert_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicine(id),
    UNIQUE KEY unique_medicine_alert (medicine_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Expired Medicine Log Table
CREATE TABLE IF NOT EXISTS expired_medicine_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medicine_id BIGINT NOT NULL,
    batch_number VARCHAR(50),
    quantity INT NOT NULL,
    expiry_date DATE NOT NULL,
    disposal_date DATE,
    disposal_method VARCHAR(100),
    disposed_by BIGINT,
    stock_location VARCHAR(20), -- COUNTER, BACKUP
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicine(id),
    FOREIGN KEY (disposed_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Stock Transfer History (already exists as stock_transfer, but let's ensure it has all fields)
ALTER TABLE stock_transfer ADD COLUMN IF NOT EXISTS from_location VARCHAR(20) DEFAULT 'BACKUP';
ALTER TABLE stock_transfer ADD COLUMN IF NOT EXISTS to_location VARCHAR(20) DEFAULT 'COUNTER';
ALTER TABLE stock_transfer ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'COMPLETED';

-- Supplier Payment History (enhance existing supplier_payment if needed)
ALTER TABLE supplier_payment ADD COLUMN IF NOT EXISTS payment_date DATE NOT NULL DEFAULT (CURRENT_DATE);
ALTER TABLE supplier_payment ADD COLUMN IF NOT EXISTS transaction_id VARCHAR(100);

-- Create indexes for better performance
CREATE INDEX idx_stock_adjustment_medicine ON stock_adjustment(medicine_id);
CREATE INDEX idx_stock_adjustment_date ON stock_adjustment(adjustment_date);
CREATE INDEX idx_expired_medicine_date ON expired_medicine_log(expiry_date);
CREATE INDEX idx_expired_medicine_disposal ON expired_medicine_log(disposal_date);
CREATE INDEX idx_stock_alert_medicine ON stock_alert_config(medicine_id);

-- Add views for quick stock overview
CREATE OR REPLACE VIEW v_current_stock AS
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    m.generic_name,
    m.category,
    COALESCE(SUM(cs.quantity), 0) as counter_stock,
    COALESCE(SUM(bs.quantity), 0) as backup_stock,
    COALESCE(SUM(cs.quantity), 0) + COALESCE(SUM(bs.quantity), 0) as total_stock,
    m.available_quantity,
    COALESCE(sac.min_stock_level, 10) as min_stock_level,
    COALESCE(sac.reorder_level, 20) as reorder_level
FROM medicine m
LEFT JOIN counter_stock cs ON m.id = cs.medicine_id AND cs.is_active = TRUE
LEFT JOIN backup_stock bs ON m.id = bs.medicine_id AND bs.is_active = TRUE
LEFT JOIN stock_alert_config sac ON m.id = sac.medicine_id
GROUP BY m.id;

-- View for low stock alerts
CREATE OR REPLACE VIEW v_low_stock_alerts AS
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    m.category,
    COALESCE(SUM(cs.quantity), 0) + COALESCE(SUM(bs.quantity), 0) as current_stock,
    COALESCE(sac.min_stock_level, 10) as min_stock_level,
    COALESCE(sac.reorder_level, 20) as reorder_level,
    'LOW_STOCK' as alert_type
FROM medicine m
LEFT JOIN counter_stock cs ON m.id = cs.medicine_id AND cs.is_active = TRUE
LEFT JOIN backup_stock bs ON m.id = bs.medicine_id AND bs.is_active = TRUE
LEFT JOIN stock_alert_config sac ON m.id = sac.medicine_id
GROUP BY m.id
HAVING current_stock <= COALESCE(sac.min_stock_level, 10);

-- View for expiring medicines (next 90 days)
CREATE OR REPLACE VIEW v_expiring_medicines AS
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    cs.batch_number,
    cs.expiry_date,
    cs.quantity,
    'COUNTER' as location,
    DATEDIFF(cs.expiry_date, CURDATE()) as days_to_expiry
FROM medicine m
INNER JOIN counter_stock cs ON m.id = cs.medicine_id
WHERE cs.is_active = TRUE 
  AND cs.expiry_date IS NOT NULL
  AND cs.expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 90 DAY)
UNION ALL
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    bs.batch_number,
    bs.expiry_date,
    bs.quantity,
    'BACKUP' as location,
    DATEDIFF(bs.expiry_date, CURDATE()) as days_to_expiry
FROM medicine m
INNER JOIN backup_stock bs ON m.id = bs.medicine_id
WHERE bs.is_active = TRUE 
  AND bs.expiry_date IS NOT NULL
  AND bs.expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 90 DAY)
ORDER BY days_to_expiry ASC;

-- View for supplier outstanding balance
CREATE OR REPLACE VIEW v_supplier_outstanding AS
SELECT 
    v.id as vendor_id,
    v.vendor_name,
    v.company,
    v.phone,
    v.gst_number,
    COALESCE(SUM(pi.balance_amount), 0) as outstanding_amount,
    COUNT(pi.id) as pending_invoices
FROM vendor v
LEFT JOIN purchase_invoice pi ON v.id = pi.vendor_id 
    AND pi.payment_status IN ('PENDING', 'PARTIAL')
GROUP BY v.id;
