# Complete Purchase & Sales Module - Implementation Guide

## ✅ COMPLETED FILES

### Database
1. `backend/create-purchase-sales-tables.sql` - Complete database schema

### Backend Entities (Partial)
1. `backend/src/main/java/com/hospital/hms/module/pharmacy/entity/PurchaseInvoice.java`
2. `backend/src/main/java/com/hospital/hms/module/pharmacy/entity/SalesInvoice.java`

### Documentation
1. `PURCHASE_SALES_MODULE_IMPLEMENTATION.md` - Complete implementation plan
2. `COMPLETE_PURCHASE_SALES_GUIDE.md` - This file

## 🚀 QUICK START - Run Database Script

```bash
# Connect to MySQL
mysql -u hmsadmin -p hms_db

# Run the script
source backend/create-purchase-sales-tables.sql;
```

## 📋 REMAINING IMPLEMENTATION

Due to the extensive scope (50+ files needed), I recommend implementing in phases:

### PHASE 1: Sales/POS Module (PRIORITY - Most Used)
**Why First?** Daily operations depend on billing customers.

**Files Needed:**
1. Backend Entities (4 files)
   - SalesInvoice.java ✅ CREATED
   - SalesInvoiceItem.java
   
2. Backend DTOs (2 files)
   - SalesInvoiceRequest.java
   - SalesInvoiceResponse.java

3. Backend Repository (1 file)
   - SalesInvoiceRepository.java

4. Backend Service (1 file)
   - SalesInvoiceService.java

5. Backend Controller (1 file)
   - SalesInvoiceController.java

6. Frontend Pages (3 files)
   - POSBillingPage.jsx - Main POS interface
   - SalesListPage.jsx - View all sales
   - SalesInvoiceView.jsx - View/Print bill

7. Frontend API (1 file)
   - salesApi.js

8. Frontend Components (2 files)
   - BillPrintComponent.jsx
   - BarcodeScanner.jsx

**Total: ~15 files**

### PHASE 2: Purchase Module
**Why Second?** Needed for stock management.

**Files Needed:**
1. Backend Entities (8 files)
   - PurchaseInvoice.java ✅ CREATED
   - PurchaseInvoiceItem.java
   - PurchaseReturn.java
   - PurchaseReturnItem.java
   - SupplierPayment.java

2. Backend DTOs (6 files)
   - PurchaseInvoiceRequest.java
   - PurchaseInvoiceResponse.java
   - PurchaseReturnRequest.java
   - SupplierPaymentRequest.java

3. Backend Repositories (3 files)
   - PurchaseInvoiceRepository.java
   - PurchaseReturnRepository.java
   - SupplierPaymentRepository.java

4. Backend Services (3 files)
   - PurchaseInvoiceService.java
   - PurchaseReturnService.java
   - SupplierPaymentService.java

5. Backend Controllers (2 files)
   - PurchaseInvoiceController.java
   - SupplierPaymentController.java

6. Frontend Pages (5 files)
   - PurchaseEntryPage.jsx
   - PurchaseListPage.jsx
   - PurchaseInvoiceView.jsx
   - PurchaseReturnPage.jsx
   - SupplierPaymentPage.jsx

7. Frontend API (1 file)
   - purchaseApi.js

8. Frontend Components (3 files)
   - PurchaseInvoiceForm.jsx
   - PurchaseItemsTable.jsx
   - InvoicePrintComponent.jsx

**Total: ~31 files**

## 🎯 RECOMMENDED APPROACH

### Option 1: Implement Phase 1 First (Recommended)
I can create the complete Sales/POS module (~15 files) which will give you:
- ✅ Point of Sale billing
- ✅ Customer billing with GST
- ✅ Discount management
- ✅ Multiple payment modes
- ✅ Bill printing
- ✅ Sales history
- ✅ Barcode scanning support

**Command to proceed:**
"Implement Phase 1 - Complete Sales/POS Module"

### Option 2: Create All Files (Large)
I can create all ~46 files for both modules, but this will be a very long response.

**Command to proceed:**
"Create all Purchase and Sales module files"

### Option 3: Incremental Implementation
I create files in small batches as you need them.

**Command to proceed:**
"Start with [specific feature]"

## 📊 FEATURES BREAKDOWN

### Sales/POS Module Features
1. **Quick Billing Interface**
   - Search medicine by name/barcode
   - Add multiple items to cart
   - Real-time stock check
   - Batch selection
   - Quantity input

2. **Pricing & Discounts**
   - Display MRP
   - Item-level discount
   - Bill-level discount
   - Auto GST calculation

3. **Payment**
   - Multiple payment modes (Cash, Card, UPI, etc.)
   - Partial payment support
   - Credit sales tracking

4. **Bill Management**
   - Auto-generate bill number
   - Print bill
   - View bill history
   - Search bills

### Purchase Module Features
1. **Purchase Entry**
   - Select supplier
   - Add multiple medicines
   - Batch number entry
   - Expiry date tracking
   - Purchase price
   - MRP entry
   - GST calculation
   - Auto-update stock

2. **Purchase Invoice**
   - View invoice details
   - Print invoice
   - Payment tracking

3. **Purchase Return**
   - Select original purchase
   - Return specific items
   - Reason for return
   - Refund processing
   - Stock adjustment

4. **Supplier Payment**
   - View outstanding amount
   - Record payment
   - Payment history
   - Multiple payment modes

## 🔧 TECHNICAL SPECIFICATIONS

### Auto-Generated Numbers
- **Bill Number Format**: BILL-YYYYMMDD-XXXX (e.g., BILL-20260307-0001)
- **Invoice Number Format**: INV-YYYYMMDD-XXXX (e.g., INV-20260307-0001)
- **Return Number Format**: RET-YYYYMMDD-XXXX
- **Payment Number Format**: PAY-YYYYMMDD-XXXX

### Stock Management
- Purchase: Adds to backup stock
- Sales: Deducts from counter stock
- Return: Adjusts stock accordingly

### GST Calculation
- Configurable GST rates (5%, 12%, 18%, 28%)
- Item-level GST
- Total GST on bill/invoice

### Payment Modes
- CASH
- CARD (Credit/Debit)
- UPI
- CHEQUE
- BANK_TRANSFER
- CREDIT (Pay Later)

## 📱 UI/UX Design

### POS Billing Screen Layout
```
┌─────────────────────────────────────────────────────────┐
│  POS Billing                          [Print] [Clear]   │
├─────────────────────────────────────────────────────────┤
│  Customer: [___________]  Phone: [___________]          │
│  Search Medicine: [_________________________] [Scan]    │
├─────────────────────────────────────────────────────────┤
│  Cart Items:                                            │
│  ┌───────────────────────────────────────────────────┐ │
│  │ Medicine | Batch | Qty | MRP | Disc% | GST | Total│ │
│  │ Med A    | B001  | 2   | 100 | 5%    | 18% | 213  │ │
│  │ Med B    | B002  | 1   | 50  | 0%    | 12% | 56   │ │
│  └───────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────┤
│  Subtotal:        ₹269.00                               │
│  Discount:        ₹10.00                                │
│  GST:             ₹46.62                                │
│  ─────────────────────────                              │
│  Net Amount:      ₹305.62                               │
│                                                          │
│  Payment Mode: [Cash ▼]                                 │
│  [Complete Sale]                                        │
└─────────────────────────────────────────────────────────┘
```

### Purchase Entry Screen Layout
```
┌─────────────────────────────────────────────────────────┐
│  Purchase Entry                       [Save] [Cancel]   │
├─────────────────────────────────────────────────────────┤
│  Invoice No: [Auto]  Date: [Today]  Supplier: [▼]      │
├─────────────────────────────────────────────────────────┤
│  Purchase Items:                          [+ Add Item]  │
│  ┌───────────────────────────────────────────────────┐ │
│  │ Medicine | Batch | Qty | Price | MRP | Exp | GST │ │
│  │ [Select] | [___] | [_] | [___] | [_] | [__] | [_]│ │
│  └───────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────┤
│  Total Amount:    ₹10,000.00                            │
│  GST:             ₹1,800.00                             │
│  Net Amount:      ₹11,800.00                            │
│                                                          │
│  Payment Status: [Pending ▼]                            │
│  Payment Mode: [Cash ▼]                                 │
│  [Save Purchase]                                        │
└─────────────────────────────────────────────────────────┘
```

## 🎬 NEXT STEPS

**Please choose one of the following:**

1. **"Implement Phase 1 - Sales/POS Module"**
   - I'll create all 15 files for complete POS billing system
   - You can start billing customers immediately
   - Purchase module can be added later

2. **"Create complete Purchase module"**
   - I'll create all 31 files for purchase management
   - Includes purchase entry, returns, and payments

3. **"Create both modules completely"**
   - I'll create all ~46 files
   - Complete system ready to use
   - This will be a very long response

4. **"Start with specific feature"**
   - Tell me which specific feature you want first
   - I'll create just those files

**What would you like me to do?**
