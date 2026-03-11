# Purchase & Sales Module Implementation Plan

## Overview
Complete implementation of Purchase and Sales/Billing modules for pharmacy management.

## Database Schema ✅ CREATED
File: `backend/create-purchase-sales-tables.sql`

### Purchase Module Tables:
1. `purchase_invoice` - Main purchase entry
2. `purchase_invoice_item` - Line items for each purchase
3. `purchase_return` - Return goods to supplier
4. `purchase_return_item` - Return line items
5. `supplier_payment` - Track payments to suppliers

### Sales Module Tables:
1. `sales_invoice` - Main sales/billing entry
2. `sales_invoice_item` - Line items for each sale
3. Added `barcode` column to `medicine` table

## Backend Implementation

### Entities (Java Classes)
- [ ] PurchaseInvoice.java ✅ STARTED
- [ ] PurchaseInvoiceItem.java
- [ ] PurchaseReturn.java
- [ ] PurchaseReturnItem.java
- [ ] SupplierPayment.java
- [ ] SalesInvoice.java
- [ ] SalesInvoiceItem.java

### DTOs (Data Transfer Objects)
- [ ] PurchaseInvoiceRequest.java
- [ ] PurchaseInvoiceResponse.java
- [ ] PurchaseReturnRequest.java
- [ ] SupplierPaymentRequest.java
- [ ] SalesInvoiceRequest.java
- [ ] SalesInvoiceResponse.java

### Repositories
- [ ] PurchaseInvoiceRepository.java
- [ ] PurchaseReturnRepository.java
- [ ] SupplierPaymentRepository.java
- [ ] SalesInvoiceRepository.java

### Services
- [ ] PurchaseInvoiceService.java
- [ ] PurchaseReturnService.java
- [ ] SupplierPaymentService.java
- [ ] SalesInvoiceService.java (POS Service)

### Controllers
- [ ] PurchaseInvoiceController.java
- [ ] SalesInvoiceController.java

## Frontend Implementation

### Purchase Module Pages
- [ ] PurchaseEntryPage.jsx - Create new purchase
- [ ] PurchaseListPage.jsx - View all purchases
- [ ] PurchaseInvoiceView.jsx - View/Print invoice
- [ ] PurchaseReturnPage.jsx - Return goods
- [ ] SupplierPaymentPage.jsx - Make payments

### Sales Module Pages
- [ ] POSBillingPage.jsx - Point of Sale interface
- [ ] SalesListPage.jsx - View all sales
- [ ] SalesInvoiceView.jsx - View/Print bill

### Components
- [ ] PurchaseInvoiceForm.jsx
- [ ] PurchaseItemsTable.jsx
- [ ] SalesBillingForm.jsx
- [ ] BarcodeScanner.jsx
- [ ] InvoicePrint.jsx
- [ ] BillPrint.jsx

### API Services
- [ ] purchaseApi.js
- [ ] salesApi.js

## Key Features

### Purchase Module
1. **Purchase Entry**
   - Auto-generate invoice number
   - Select supplier from dropdown
   - Add multiple medicines with batch, quantity, price
   - Calculate GST automatically
   - Update stock on purchase

2. **Purchase Invoice**
   - View invoice details
   - Print invoice
   - Track payment status

3. **Purchase Return**
   - Select original purchase
   - Return specific items
   - Adjust stock
   - Process refund

4. **Supplier Payment**
   - View outstanding amount
   - Record payment
   - Multiple payment modes
   - Payment history

### Sales/Billing Module
1. **POS Billing**
   - Quick medicine search
   - Barcode scanning support
   - Add multiple items
   - Apply discount (item-level or bill-level)
   - Auto-calculate GST
   - Multiple payment modes
   - Print bill immediately

2. **Features**
   - Customer name (optional)
   - Real-time stock check
   - Low stock warning
   - Batch selection
   - MRP display
   - Discount calculation
   - GST calculation
   - Total amount calculation

## API Endpoints

### Purchase Module
```
POST   /api/pharmacy/purchase/invoice          - Create purchase
GET    /api/pharmacy/purchase/invoice          - List all purchases
GET    /api/pharmacy/purchase/invoice/{id}     - Get purchase details
PUT    /api/pharmacy/purchase/invoice/{id}     - Update purchase
DELETE /api/pharmacy/purchase/invoice/{id}     - Delete purchase

POST   /api/pharmacy/purchase/return           - Create return
GET    /api/pharmacy/purchase/return           - List returns
GET    /api/pharmacy/purchase/return/{id}      - Get return details

POST   /api/pharmacy/supplier/payment          - Record payment
GET    /api/pharmacy/supplier/payment          - List payments
GET    /api/pharmacy/supplier/{id}/outstanding - Get outstanding amount
```

### Sales Module
```
POST   /api/pharmacy/sales/invoice             - Create sale/bill
GET    /api/pharmacy/sales/invoice             - List all sales
GET    /api/pharmacy/sales/invoice/{id}        - Get sale details
GET    /api/pharmacy/sales/invoice/number/{billNumber} - Get by bill number

GET    /api/pharmacy/sales/today               - Today's sales
GET    /api/pharmacy/sales/date-range          - Sales by date range

POST   /api/pharmacy/medicine/barcode-search   - Search by barcode
```

## Implementation Priority

### Phase 1 (Critical) - Implement First
1. Database tables creation ✅
2. Sales/POS Billing (most used feature)
   - SalesInvoice entity
   - SalesInvoiceService
   - SalesInvoiceController
   - POSBillingPage frontend
   - Bill printing

### Phase 2 (Important)
3. Purchase Entry
   - PurchaseInvoice entity
   - PurchaseInvoiceService
   - PurchaseInvoiceController
   - PurchaseEntryPage frontend

### Phase 3 (Additional)
4. Purchase Return
5. Supplier Payment
6. Reports and Analytics

## Next Steps
1. Run SQL script to create tables
2. Create all entity classes
3. Create repositories
4. Create services with business logic
5. Create controllers with endpoints
6. Create frontend pages
7. Test end-to-end flow

## Notes
- All invoice/bill numbers should be auto-generated
- Stock should be updated automatically on purchase/sale
- GST calculation should be configurable
- Payment status should be tracked
- Print functionality for invoices and bills
- Barcode support for quick billing
