-- Fix Super Admin Permissions
-- This script assigns OPD READ and UPDATE permissions to a super admin user

-- First, let's see what we have
SELECT '=== Current Permissions ===' AS '';
SELECT id, module, action FROM permissions WHERE module = 'OPD';

SELECT '=== Super Admin Users ===' AS '';
SELECT id, username FROM users WHERE JSON_CONTAINS(roles, '"SUPER_ADMIN"');

-- You need to replace USER_ID with the actual user ID from above
-- For example, if user ID is 29:
-- SET @USER_ID = 29;

-- Uncomment and set your user ID here:
-- SET @USER_ID = 29;

-- Get permission IDs
SET @OPD_READ_ID = (SELECT id FROM permissions WHERE module = 'OPD' AND action = 'READ');
SET @OPD_UPDATE_ID = (SELECT id FROM permissions WHERE module = 'OPD' AND action = 'UPDATE');

SELECT CONCAT('OPD READ Permission ID: ', @OPD_READ_ID) AS '';
SELECT CONCAT('OPD UPDATE Permission ID: ', @OPD_UPDATE_ID) AS '';

-- Uncomment these lines after setting @USER_ID above:
/*
-- Delete existing permissions for this user (if any)
DELETE FROM super_admin_permissions WHERE user_id = @USER_ID;

-- Insert OPD READ permission
INSERT INTO super_admin_permissions (user_id, permission_id, department_id, is_active, granted_by_id, granted_at)
VALUES (@USER_ID, @OPD_READ_ID, NULL, true, 1, NOW());

-- Insert OPD UPDATE permission  
INSERT INTO super_admin_permissions (user_id, permission_id, department_id, is_active, granted_by_id, granted_at)
VALUES (@USER_ID, @OPD_UPDATE_ID, NULL, true, 1, NOW());

SELECT '=== Permissions Inserted ===' AS '';
SELECT * FROM super_admin_permissions WHERE user_id = @USER_ID;
*/

SELECT '=== INSTRUCTIONS ===' AS '';
SELECT 'Uncomment the lines above and set @USER_ID to your super admin user ID' AS 'Step 1';
SELECT 'Then run this script again' AS 'Step 2';
SELECT 'Hard refresh browser (Ctrl+Shift+R) and check sidebar' AS 'Step 3';
