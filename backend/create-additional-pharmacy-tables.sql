-- Additional Pharmacy Module Tables
-- Run this script to create Customer, Returns, Expenses, and Reports tables

-- Customer Management Table
CREATE TABLE IF NOT EXISTS pharmacy_customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(50) UNIQUE NOT NULL,
    customer_name VARCHAR(200) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    credit_limit DECIMAL(10, 2) DEFAULT 0.00,
    balance DECIMAL(10, 2) DEFAULT 0.00,
    is_active BOOLEAN DEFAULT TRUE,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sales Return Table
CREATE TABLE IF NOT EXISTS sales_return (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_number VARCHAR(50) UNIQUE NOT NULL,
    sales_invoice_id BIGINT NOT NULL,
    customer_id BIGINT,
    return_date DATE NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    refund_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    refund_mode VARCHAR(20), -- CASH, CARD, UPI, BANK_TRANSFER
    reason TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sales_invoice_id) REFERENCES sales_invoice(id),
    FOREIGN KEY (customer_id) REFERENCES pharmacy_customer(id),
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sales Return Items Table
CREATE TABLE IF NOT EXISTS sales_return_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sales_return_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    batch_number VARCHAR(50),
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sales_return_id) REFERENCES sales_return(id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicine(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Purchase Return Table
CREATE TABLE IF NOT EXISTS purchase_return (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_number VARCHAR(50) UNIQUE NOT NULL,
    purchase_invoice_id BIGINT NOT NULL,
    vendor_id BIGINT NOT NULL,
    return_date DATE NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    adjustment_type VARCHAR(20) DEFAULT 'CREDIT_NOTE', -- CREDIT_NOTE, REFUND
    refund_amount DECIMAL(10, 2) DEFAULT 0.00,
    reason TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (purchase_invoice_id) REFERENCES purchase_invoice(id),
    FOREIGN KEY (vendor_id) REFERENCES vendor(id),
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Purchase Return Items Table
CREATE TABLE IF NOT EXISTS purchase_return_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_return_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    batch_number VARCHAR(50),
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (purchase_return_id) REFERENCES purchase_return(id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicine(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Expenses Table (for Accounts Module)
CREATE TABLE IF NOT EXISTS pharmacy_expense (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_number VARCHAR(50) UNIQUE NOT NULL,
    expense_category VARCHAR(100) NOT NULL, -- RENT, SALARY, UTILITIES, MAINTENANCE, etc.
    title VARCHAR(200) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    expense_date DATE NOT NULL,
    payment_mode VARCHAR(20), -- CASH, CARD, UPI, CHEQUE, BANK_TRANSFER
    reference_number VARCHAR(100),
    description TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Income Table (for Accounts Module)
CREATE TABLE IF NOT EXISTS pharmacy_income (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    income_number VARCHAR(50) UNIQUE NOT NULL,
    income_category VARCHAR(100) NOT NULL, -- SALES, OTHER_INCOME, etc.
    title VARCHAR(200) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    income_date DATE NOT NULL,
    payment_mode VARCHAR(20),
    reference_number VARCHAR(100),
    description TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Customer Payment Table (for credit sales payment tracking)
CREATE TABLE IF NOT EXISTS customer_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_number VARCHAR(50) UNIQUE NOT NULL,
    customer_id BIGINT NOT NULL,
    sales_invoice_id BIGINT,
    payment_date DATE NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_mode VARCHAR(20) NOT NULL,
    reference_number VARCHAR(100),
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES pharmacy_customer(id),
    FOREIGN KEY (sales_invoice_id) REFERENCES sales_invoice(id),
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Add customer_id to sales_invoice if not exists
ALTER TABLE sales_invoice ADD COLUMN IF NOT EXISTS pharmacy_customer_id BIGINT;
ALTER TABLE sales_invoice ADD CONSTRAINT fk_sales_customer 
    FOREIGN KEY (pharmacy_customer_id) REFERENCES pharmacy_customer(id);

-- Create indexes for better performance
CREATE INDEX idx_customer_phone ON pharmacy_customer(phone);
CREATE INDEX idx_customer_name ON pharmacy_customer(customer_name);
CREATE INDEX idx_sales_return_date ON sales_return(return_date);
CREATE INDEX idx_purchase_return_date ON purchase_return(return_date);
CREATE INDEX idx_expense_date ON pharmacy_expense(expense_date);
CREATE INDEX idx_expense_category ON pharmacy_expense(expense_category);
CREATE INDEX idx_income_date ON pharmacy_income(income_date);
CREATE INDEX idx_customer_payment_date ON customer_payment(payment_date);

-- Create views for reporting

-- Daily Sales Report View
CREATE OR REPLACE VIEW v_daily_sales_report AS
SELECT 
    DATE(bill_date) as sale_date,
    COUNT(*) as total_bills,
    SUM(total_amount) as gross_amount,
    SUM(discount_amount) as total_discount,
    SUM(gst_amount) as total_gst,
    SUM(net_amount) as net_amount,
    SUM(CASE WHEN payment_status = 'PAID' THEN net_amount ELSE 0 END) as cash_sales,
    SUM(CASE WHEN payment_status != 'PAID' THEN balance_amount ELSE 0 END) as credit_sales
FROM sales_invoice
GROUP BY DATE(bill_date);

-- Daily Purchase Report View
CREATE OR REPLACE VIEW v_daily_purchase_report AS
SELECT 
    invoice_date as purchase_date,
    COUNT(*) as total_invoices,
    SUM(total_amount) as gross_amount,
    SUM(discount_amount) as total_discount,
    SUM(gst_amount) as total_gst,
    SUM(net_amount) as net_amount,
    SUM(paid_amount) as paid_amount,
    SUM(balance_amount) as outstanding_amount
FROM purchase_invoice
GROUP BY invoice_date;

-- Stock Value Report View
CREATE OR REPLACE VIEW v_stock_value_report AS
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    m.category,
    COALESCE(SUM(cs.quantity), 0) as counter_stock,
    COALESCE(SUM(bs.quantity), 0) as backup_stock,
    COALESCE(SUM(cs.quantity), 0) + COALESCE(SUM(bs.quantity), 0) as total_stock,
    m.purchase_price,
    m.sell_price,
    (COALESCE(SUM(cs.quantity), 0) + COALESCE(SUM(bs.quantity), 0)) * m.purchase_price as stock_value_at_cost,
    (COALESCE(SUM(cs.quantity), 0) + COALESCE(SUM(bs.quantity), 0)) * m.sell_price as stock_value_at_selling
FROM medicine m
LEFT JOIN counter_stock cs ON m.id = cs.medicine_id AND cs.is_active = TRUE
LEFT JOIN backup_stock bs ON m.id = bs.medicine_id AND bs.is_active = TRUE
GROUP BY m.id;

-- Profit/Loss Report View
CREATE OR REPLACE VIEW v_profit_loss_report AS
SELECT 
    DATE(created_at) as report_date,
    'SALES' as transaction_type,
    SUM(net_amount) as amount,
    'INCOME' as category
FROM sales_invoice
WHERE payment_status = 'PAID'
GROUP BY DATE(created_at)
UNION ALL
SELECT 
    DATE(invoice_date) as report_date,
    'PURCHASE' as transaction_type,
    SUM(net_amount) as amount,
    'EXPENSE' as category
FROM purchase_invoice
GROUP BY DATE(invoice_date)
UNION ALL
SELECT 
    expense_date as report_date,
    'EXPENSE' as transaction_type,
    SUM(amount) as amount,
    expense_category as category
FROM pharmacy_expense
GROUP BY expense_date, expense_category
UNION ALL
SELECT 
    income_date as report_date,
    'INCOME' as transaction_type,
    SUM(amount) as amount,
    income_category as category
FROM pharmacy_income
GROUP BY income_date, income_category;

-- Customer Outstanding Balance View
CREATE OR REPLACE VIEW v_customer_outstanding AS
SELECT 
    c.id as customer_id,
    c.customer_name,
    c.phone,
    c.credit_limit,
    COALESCE(SUM(si.balance_amount), 0) as outstanding_amount,
    COUNT(si.id) as pending_bills,
    c.credit_limit - COALESCE(SUM(si.balance_amount), 0) as available_credit
FROM pharmacy_customer c
LEFT JOIN sales_invoice si ON c.id = si.pharmacy_customer_id 
    AND si.payment_status IN ('PENDING', 'PARTIAL')
WHERE c.is_active = TRUE
GROUP BY c.id;

-- GST Report View
CREATE OR REPLACE VIEW v_gst_report AS
SELECT 
    DATE(bill_date) as transaction_date,
    'SALES' as transaction_type,
    bill_number as document_number,
    customer_name as party_name,
    total_amount as taxable_amount,
    gst_amount as gst_amount,
    net_amount as total_amount
FROM sales_invoice
UNION ALL
SELECT 
    invoice_date as transaction_date,
    'PURCHASE' as transaction_type,
    invoice_number as document_number,
    (SELECT vendor_name FROM vendor WHERE id = purchase_invoice.vendor_id) as party_name,
    total_amount as taxable_amount,
    gst_amount as gst_amount,
    net_amount as total_amount
FROM purchase_invoice;

-- Expiry Report View (already exists but let's ensure it's comprehensive)
CREATE OR REPLACE VIEW v_expiry_report AS
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    m.category,
    cs.batch_number,
    cs.expiry_date,
    cs.quantity,
    'COUNTER' as location,
    DATEDIFF(cs.expiry_date, CURDATE()) as days_to_expiry,
    CASE 
        WHEN DATEDIFF(cs.expiry_date, CURDATE()) < 0 THEN 'EXPIRED'
        WHEN DATEDIFF(cs.expiry_date, CURDATE()) <= 30 THEN 'CRITICAL'
        WHEN DATEDIFF(cs.expiry_date, CURDATE()) <= 90 THEN 'WARNING'
        ELSE 'NORMAL'
    END as status
FROM medicine m
INNER JOIN counter_stock cs ON m.id = cs.medicine_id
WHERE cs.is_active = TRUE 
  AND cs.expiry_date IS NOT NULL
  AND cs.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 180 DAY)
UNION ALL
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.medicine_code,
    m.category,
    bs.batch_number,
    bs.expiry_date,
    bs.quantity,
    'BACKUP' as location,
    DATEDIFF(bs.expiry_date, CURDATE()) as days_to_expiry,
    CASE 
        WHEN DATEDIFF(bs.expiry_date, CURDATE()) < 0 THEN 'EXPIRED'
        WHEN DATEDIFF(bs.expiry_date, CURDATE()) <= 30 THEN 'CRITICAL'
        WHEN DATEDIFF(bs.expiry_date, CURDATE()) <= 90 THEN 'WARNING'
        ELSE 'NORMAL'
    END as status
FROM medicine m
INNER JOIN backup_stock bs ON m.id = bs.medicine_id
WHERE bs.is_active = TRUE 
  AND bs.expiry_date IS NOT NULL
  AND bs.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 180 DAY)
ORDER BY days_to_expiry ASC;

-- Insert default expense categories
INSERT IGNORE INTO pharmacy_expense (expense_number, expense_category, title, amount, expense_date, created_by)
VALUES ('EXP-INIT-0001', 'SYSTEM', 'Initial Setup', 0.00, CURDATE(), 1);

-- Insert default income categories
INSERT IGNORE INTO pharmacy_income (income_number, income_category, title, amount, income_date, created_by)
VALUES ('INC-INIT-0001', 'SYSTEM', 'Initial Setup', 0.00, CURDATE(), 1);

COMMIT;
