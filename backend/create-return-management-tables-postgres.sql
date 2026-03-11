-- Return Management Tables for PostgreSQL
-- Run this script to create Sales Return and Purchase Return tables

SET search_path TO hms;

-- Sales Return Table
CREATE TABLE IF NOT EXISTS sales_return (
    id BIGSERIAL PRIMARY KEY,
    return_number VARCHAR(50) UNIQUE NOT NULL,
    sales_invoice_id BIGINT NOT NULL,
    customer_id BIGINT,
    return_date DATE NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    refund_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    refund_mode VARCHAR(20), -- CASH, CARD, UPI, CREDIT
    reason TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sales_return_invoice FOREIGN KEY (sales_invoice_id) REFERENCES sales_invoice(id),
    CONSTRAINT fk_sales_return_customer FOREIGN KEY (customer_id) REFERENCES pharmacy_customer(id),
    CONSTRAINT fk_sales_return_user FOREIGN KEY (created_by) REFERENCES "user"(id)
);

-- Sales Return Items Table
CREATE TABLE IF NOT EXISTS sales_return_item (
    id BIGSERIAL PRIMARY KEY,
    sales_return_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    batch_number VARCHAR(50),
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sales_return_item_return FOREIGN KEY (sales_return_id) REFERENCES sales_return(id) ON DELETE CASCADE,
    CONSTRAINT fk_sales_return_item_medicine FOREIGN KEY (medicine_id) REFERENCES medicine(id)
);

-- Purchase Return Table
CREATE TABLE IF NOT EXISTS purchase_return (
    id BIGSERIAL PRIMARY KEY,
    return_number VARCHAR(50) UNIQUE NOT NULL,
    purchase_invoice_id BIGINT NOT NULL,
    vendor_id BIGINT NOT NULL,
    return_date DATE NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    refund_amount DECIMAL(10, 2) DEFAULT 0.00,
    refund_mode VARCHAR(20), -- CASH, BANK_TRANSFER, CHEQUE, CREDIT_NOTE
    reason TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_purchase_return_invoice FOREIGN KEY (purchase_invoice_id) REFERENCES purchase_invoice(id),
    CONSTRAINT fk_purchase_return_vendor FOREIGN KEY (vendor_id) REFERENCES vendor(id),
    CONSTRAINT fk_purchase_return_user FOREIGN KEY (created_by) REFERENCES "user"(id)
);

-- Purchase Return Items Table
CREATE TABLE IF NOT EXISTS purchase_return_item (
    id BIGSERIAL PRIMARY KEY,
    purchase_return_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    batch_number VARCHAR(50),
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_purchase_return_item_return FOREIGN KEY (purchase_return_id) REFERENCES purchase_return(id) ON DELETE CASCADE,
    CONSTRAINT fk_purchase_return_item_medicine FOREIGN KEY (medicine_id) REFERENCES medicine(id)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_sales_return_date ON sales_return(return_date);
CREATE INDEX IF NOT EXISTS idx_sales_return_invoice ON sales_return(sales_invoice_id);
CREATE INDEX IF NOT EXISTS idx_sales_return_customer ON sales_return(customer_id);
CREATE INDEX IF NOT EXISTS idx_purchase_return_date ON purchase_return(return_date);
CREATE INDEX IF NOT EXISTS idx_purchase_return_invoice ON purchase_return(purchase_invoice_id);
CREATE INDEX IF NOT EXISTS idx_purchase_return_vendor ON purchase_return(vendor_id);

COMMIT;
