# Accounts & Reports Module Access Guide

## Overview
Both the Accounts and Reports modules have been fully implemented and are now accessible from the Pharmacy Dashboard with dedicated buttons.

## How to Access

### 1. Accounts Module
**Location**: Pharmacy Dashboard → Quick Actions → "Accounts" button (Green)

**Available Pages**:
- **Accounts Dashboard**: `/pharmacy/accounts`
  - Overview of income, expenses, and profit/loss
  - Date range selection for reports
  - Summary cards with key metrics
  - Income and expense breakdown by category

- **Expenses Management**: `/pharmacy/expenses`
  - Add, edit, delete expenses
  - Multiple expense categories (RENT, SALARY, UTILITIES, etc.)
  - Auto-generated expense numbers
  - Payment mode tracking

- **Income Management**: `/pharmacy/income`
  - Add, edit, delete income entries
  - Multiple income categories (SALES, CONSULTATION_FEE, etc.)
  - Auto-generated income numbers
  - Payment mode tracking

### 2. Reports Module
**Location**: Pharmacy Dashboard → Quick Actions → "Reports" dropdown (Blue)

**Available Reports**:
- **Sales Report**: `/pharmacy/reports/sales`
  - Date range selection
  - Total bills, amount, discount, GST analysis
  - Daily sales breakdown
  - Export to CSV

- **Stock Report**: `/pharmacy/reports/stock`
  - Real-time stock status
  - Low stock and out of stock alerts
  - Stock value calculations
  - Filter by status
  - Export to CSV

- **Expiry Report**: `/pharmacy/reports/expiry`
  - Expiry monitoring for next 6 months
  - Critical, warning, and expired items
  - Financial impact of expired stock
  - Filter by expiry status
  - Export to CSV

## Dashboard Enhancements Made

### Quick Actions Section
- **Expanded Grid**: Changed from 4 columns to 6 columns to accommodate new buttons
- **Accounts Button**: Green-themed button with direct access to accounts dashboard
- **Reports Dropdown**: Blue-themed dropdown with access to all 3 report types

### Reports Dropdown Features
- **Hover Effects**: Smooth hover transitions
- **Click Outside**: Closes dropdown when clicking elsewhere
- **Direct Navigation**: Each option navigates to specific report page
- **Visual Feedback**: Clear hover states for better UX

## Navigation Paths

### From Pharmacy Dashboard:
1. **Accounts**: Click "Accounts" button → Accounts Dashboard
2. **Sales Report**: Click "Reports" → Select "Sales Report"
3. **Stock Report**: Click "Reports" → Select "Stock Report"
4. **Expiry Report**: Click "Reports" → Select "Expiry Report"

### Direct URLs:
- Accounts Dashboard: `http://localhost:5175/pharmacy/accounts`
- Expenses: `http://localhost:5175/pharmacy/expenses`
- Income: `http://localhost:5175/pharmacy/income`
- Sales Report: `http://localhost:5175/pharmacy/reports/sales`
- Stock Report: `http://localhost:5175/pharmacy/reports/stock`
- Expiry Report: `http://localhost:5175/pharmacy/reports/expiry`

## Features Available

### Accounts Module Features
✅ **Expense Tracking**
- Multiple categories and payment modes
- Auto-generated expense numbers (EXP-YYYYMMDD-XXXX)
- Date range filtering

✅ **Income Tracking**
- Multiple income sources
- Auto-generated income numbers (INC-YYYYMMDD-XXXX)
- Category-wise analysis

✅ **Profit & Loss Reporting**
- Comprehensive P&L with date ranges
- Gross and net profit calculations
- Daily profit/loss breakdown

### Reports Module Features
✅ **Sales Analytics**
- Revenue tracking and trends
- Daily sales breakdown
- Discount and GST analysis

✅ **Stock Management**
- Real-time stock levels
- Low stock alerts
- Stock value calculations

✅ **Expiry Monitoring**
- 6-month expiry tracking
- Critical item alerts
- Financial impact analysis

## Color Coding & Visual Indicators

### Accounts Button
- **Color**: Green theme (bg-green-50, text-green-700)
- **Indicates**: Financial/money-related functionality

### Reports Dropdown
- **Color**: Blue theme (bg-blue-50, text-blue-700)
- **Indicates**: Analytics and reporting functionality

### Status Indicators in Reports
- 🔴 **Red**: Critical items (expired, out of stock)
- 🟠 **Orange**: Warning items (low stock, expiring soon)
- 🟡 **Yellow**: Caution items (moderate warning)
- 🟢 **Green**: Normal/healthy status

## Export Functionality
All reports include CSV export with:
- Report title and generation date
- Summary metrics
- Detailed data tables
- Proper formatting for Excel/Google Sheets

## Files Modified
- `frontend-admin/src/pages/pharmacy/PharmacyDashboardPage.jsx`
  - Added Accounts button
  - Added Reports dropdown with 3 options
  - Enhanced Quick Actions grid layout
  - Added click outside handler for dropdown

## Status
✅ **Accounts Module**: Fully accessible from dashboard
✅ **Reports Module**: Fully accessible from dashboard with dropdown menu
✅ **Navigation**: All routes properly configured
✅ **UI/UX**: Enhanced dashboard with clear access points

Both modules are now easily accessible from the main Pharmacy Dashboard with intuitive navigation and clear visual indicators.