# Pharmacy Dashboard - Owner Quick Overview

## Features Added:

### Backend Changes:

1. **Created PharmacyDashboardResponse.java** (`backend/src/main/java/com/hospital/hms/module/pharmacy/dto/PharmacyDashboardResponse.java`)
   - DTO with all dashboard metrics

2. **Created PharmacyDashboardService.java** (`backend/src/main/java/com/hospital/hms/module/pharmacy/service/PharmacyDashboardService.java`)
   - Service that calculates all dashboard metrics:
     - Today's Sales (total revenue from sales today)
     - Today's Purchases (total from vendor billings today)
     - Total Stock (counter + backup stock combined)
     - Low Stock Alerts (medicines with quantity < 10)
     - Expiry Alerts (medicines expiring in next 90 days)
     - Total Profit (calculated from profit field in medicines)
     - Today's Credit Sales (only PAID sales, not pending/dues)

3. **Updated PharmacyAnalyticsController.java**
   - Added `/api/pharmacy/analytics/dashboard` endpoint
   - Returns all dashboard metrics in one call

### Frontend Changes:

1. **Updated pharmacyApi.js**
   - Added `getDashboardMetrics()` function

2. **Completely Rewrote PharmacyDashboardPage.jsx**
   - Beautiful card-based layout with icons
   - 7 main metrics displayed:
     - Today's Sales (₹)
     - Today's Purchases (₹)
     - Total Stock (units)
     - Low Stock Alerts (count)
     - Expiry Alerts (90 days, count)
     - Total Profit (₹)
     - Today's Credit Sales - Paid only (₹)
   - Color-coded cards with icons
   - Clickable alert cards that navigate to stock page
   - Quick Actions section
   - Alert banner when there are low stock or expiry issues
   - Summary card with key totals

## Dashboard Metrics Explained:

1. **Today's Sales**: Total revenue from all sales made today
2. **Today's Purchases**: Total amount spent on vendor billings today
3. **Total Stock**: Combined quantity from counter stock + backup stock
4. **Low Stock Alerts**: Count of medicines with available quantity < 10
5. **Expiry Alerts**: Count of medicines expiring in the next 90 days
6. **Total Profit**: Sum of (profit × quantity) for all medicines
7. **Today's Credit Sales (Paid)**: Only sales with payment status = "PAID" (excludes pending/dues)

## How to Test:

### Step 1: Restart Backend
```bash
cd backend
./mvnw spring-boot:run
```

### Step 2: Restart Frontend
```bash
cd frontend-admin
npm run dev
```

### Step 3: Access Dashboard
Navigate to: http://localhost:5173/pharmacy/dashboard

## API Endpoint:
```
GET /api/pharmacy/analytics/dashboard
```

Response:
```json
{
  "todaySales": 5000.00,
  "todayPurchases": 3000.00,
  "totalStock": 1500,
  "lowStockAlerts": 5,
  "expiryAlerts": 3,
  "totalProfit": 15000.00,
  "todayCreditSales": 4500.00,
  "totalMedicines": 50,
  "todaySalesCount": 10,
  "todayPurchasesCount": 2
}
```

## Notes:

- **Credit Sales**: Only includes sales where payment status is "PAID". Pending or partial payments are excluded.
- **Low Stock Threshold**: Currently set to 10 units. Medicines with less than 10 units trigger an alert.
- **Expiry Alert Window**: 90 days. Medicines expiring within 90 days from today will show in alerts.
- **Profit Calculation**: Uses the `profit` field from the medicine table (sell_price - purchase_price).
- **Total Stock**: Combines both counter stock (front desk) and backup stock (warehouse).

## Color Scheme:
- Green: Sales, Revenue, Positive metrics
- Blue: Purchases, Transactions
- Purple: Stock, Inventory
- Red: Low Stock Alerts
- Orange: Expiry Alerts
- Emerald: Profit
- Indigo: Credit Sales

All cards are clickable where appropriate (alerts navigate to stock management page).
