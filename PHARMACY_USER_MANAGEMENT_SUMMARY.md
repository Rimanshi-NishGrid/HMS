# Pharmacy User Management - Summary

## Current Status

### Existing User Management System
The HMS already has a comprehensive user management system with:
- User entity with roles and permissions
- Authentication and authorization
- Role-based access control (RBAC)
- Existing roles: ADMIN, DOCTOR, NURSE, RECEPTION, SUPER_ADMIN, SUB_ADMIN
- UserManagement page at `/admin/users`
- User API services

### What's Already Implemented
1. ✅ User Entity (backend/src/main/java/com/hospital/hms/module/auth/entity/User.java)
2. ✅ Role Entity and UserRole mapping
3. ✅ Permission system
4. ✅ Authentication (login/logout)
5. ✅ Authorization (role-based access)
6. ✅ User CRUD operations
7. ✅ UserManagement frontend page
8. ✅ User API service

## Pharmacy-Specific Requirements

Based on the user requirements, pharmacy needs:

### Roles
1. **Admin** - Full access to all pharmacy modules
2. **Pharmacist** - Access to billing, sales, inventory
3. **Staff** - Limited access to specific functions

### Permissions
1. **Billing Access** - Can create sales, process payments
2. **Purchase Access** - Can create purchase orders, manage vendors
3. **Report Access** - Can view and generate reports

## Implementation Approach

Since the core user management system already exists, we need to:

### 1. Add Pharmacy-Specific Roles (if not exists)
- PHARMACIST role
- PHARMACY_STAFF role

### 2. Add Pharmacy-Specific Permissions
- PHARMACY_BILLING
- PHARMACY_PURCHASE
- PHARMACY_REPORTS
- PHARMACY_INVENTORY
- PHARMACY_SALES

### 3. Update Route Protection
All pharmacy routes are already protected with:
```jsx
<ProtectedRoute allowedRoles={['ADMIN', 'PHARMACIST']}>
```

### 4. Create Pharmacy User Management Page (Optional)
A simplified pharmacy-specific user management page that:
- Shows only pharmacy staff
- Allows assigning pharmacy-specific roles
- Manages pharmacy permissions

## Current Implementation Status

### Backend
- ✅ User entity exists
- ✅ Role system exists
- ✅ Permission system exists
- ✅ User CRUD APIs exist
- ⚠️ Need to verify PHARMACIST role exists
- ⚠️ Need to add pharmacy-specific permissions

### Frontend
- ✅ UserManagement page exists
- ✅ User API service exists
- ✅ All pharmacy routes protected with role checks
- ⚠️ May need pharmacy-specific user management page

## Recommendations

### Option 1: Use Existing System (Recommended)
- The existing user management system already supports everything needed
- PHARMACIST role can be added to existing roles
- Pharmacy permissions can be assigned through existing permission system
- All pharmacy routes are already protected with `allowedRoles={['ADMIN', 'PHARMACIST']}`

### Option 2: Create Pharmacy-Specific Page
- Create a simplified pharmacy user management page
- Focus only on pharmacy staff
- Easier for pharmacy managers to use
- Still uses the same backend APIs

## What We'll Implement

Since the core system exists, I'll create:

1. **Pharmacy Staff Management Page** - A simplified interface for managing pharmacy users
2. **Role Assignment Component** - Easy role assignment for pharmacy staff
3. **Permission Management** - Pharmacy-specific permission toggles
4. **Staff Activity Log** - Track pharmacy staff actions (optional)

This will complement the existing system without duplicating functionality.

## Files to Check/Create

### Backend (Check if exists)
- User entity - EXISTS
- Role entity - EXISTS
- Permission entity - EXISTS
- UserController - EXISTS
- Need to verify PHARMACIST role in database

### Frontend (Create New)
- PharmacyStaffManagementPage.jsx - NEW
- PharmacyStaffModal.jsx - NEW (for adding/editing staff)
- Route: /pharmacy/staff - NEW

### Database
- Check if PHARMACIST role exists in roles table
- Add pharmacy-specific permissions if needed
