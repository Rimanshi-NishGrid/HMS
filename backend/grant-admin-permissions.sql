-- Grant admin user full permissions to all departments
-- This allows the admin user to access LAB and BILLING modules

-- Get admin user ID and department IDs
DO $$
DECLARE
    admin_user_id BIGINT;
    lab_dept_id BIGINT;
    billing_dept_id BIGINT;
    pharmacy_dept_id BIGINT;
    opd_dept_id BIGINT;
    admin_dept_id BIGINT;
BEGIN
    -- Get admin user ID
    SELECT id INTO admin_user_id FROM users WHERE username = 'admin';
    
    -- Get department IDs
    SELECT id INTO lab_dept_id FROM departments WHERE department_code = 'LAB';
    SELECT id INTO billing_dept_id FROM departments WHERE department_code = 'BILLING';
    SELECT id INTO pharmacy_dept_id FROM departments WHERE department_code = 'PHARMACY';
    SELECT id INTO opd_dept_id FROM departments WHERE department_code = 'OPD';
    SELECT id INTO admin_dept_id FROM departments WHERE department_code = 'ADMIN';
    
    -- Delete existing permissions for admin user to avoid duplicates
    DELETE FROM user_departments WHERE user_id = admin_user_id;
    
    -- Grant full permissions to LAB department
    IF lab_dept_id IS NOT NULL THEN
        INSERT INTO user_departments (user_id, department_id, can_create, can_update, can_delete, created_at, updated_at)
        VALUES (admin_user_id, lab_dept_id, true, true, true, NOW(), NOW());
        RAISE NOTICE 'Granted LAB permissions to admin';
    END IF;
    
    -- Grant full permissions to BILLING department
    IF billing_dept_id IS NOT NULL THEN
        INSERT INTO user_departments (user_id, department_id, can_create, can_update, can_delete, created_at, updated_at)
        VALUES (admin_user_id, billing_dept_id, true, true, true, NOW(), NOW());
        RAISE NOTICE 'Granted BILLING permissions to admin';
    END IF;
    
    -- Grant full permissions to PHARMACY department
    IF pharmacy_dept_id IS NOT NULL THEN
        INSERT INTO user_departments (user_id, department_id, can_create, can_update, can_delete, created_at, updated_at)
        VALUES (admin_user_id, pharmacy_dept_id, true, true, true, NOW(), NOW());
        RAISE NOTICE 'Granted PHARMACY permissions to admin';
    END IF;
    
    -- Grant full permissions to OPD department
    IF opd_dept_id IS NOT NULL THEN
        INSERT INTO user_departments (user_id, department_id, can_create, can_update, can_delete, created_at, updated_at)
        VALUES (admin_user_id, opd_dept_id, true, true, true, NOW(), NOW());
        RAISE NOTICE 'Granted OPD permissions to admin';
    END IF;
    
    -- Grant full permissions to ADMIN department
    IF admin_dept_id IS NOT NULL THEN
        INSERT INTO user_departments (user_id, department_id, can_create, can_update, can_delete, created_at, updated_at)
        VALUES (admin_user_id, admin_dept_id, true, true, true, NOW(), NOW());
        RAISE NOTICE 'Granted ADMIN permissions to admin';
    END IF;
    
    RAISE NOTICE 'Successfully granted all department permissions to admin user';
END $$;

-- Verify permissions
SELECT 
    u.username,
    d.department_name,
    ud.can_create,
    ud.can_update,
    ud.can_delete
FROM user_departments ud
JOIN users u ON ud.user_id = u.id
JOIN departments d ON ud.department_id = d.id
WHERE u.username = 'admin'
ORDER BY d.department_name;
