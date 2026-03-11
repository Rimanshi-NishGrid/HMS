-- Query to retrieve all doctor information including user credentials
-- This joins the doctors table with the users table to get complete information

SELECT 
    d.id as doctor_id,
    d.user_id,
    d.specialization,
    d.qualification,
    d.experience_years,
    d.consultation_fee,
    d.registration_number,
    d.is_available,
    d.max_appointments_per_day,
    d.created_at as doctor_created_at,
    d.updated_at as doctor_updated_at,
    u.username,
    u.email,
    u.password as encrypted_password,
    u.first_name,
    u.last_name,
    u.mobile,
    u.status,
    u.created_at as user_created_at,
    u.updated_at as user_updated_at,
    u.hospital_id,
    -- Concatenate full name
    CONCAT(u.first_name, ' ', u.last_name) as full_name
FROM 
    hms.doctors d
INNER JOIN 
    hms.users u ON d.user_id = u.id
ORDER BY 
    d.id;

-- Alternative: If you want to see roles as well
SELECT 
    d.id as doctor_id,
    d.user_id,
    d.specialization,
    d.qualification,
    d.experience_years,
    d.consultation_fee,
    d.registration_number,
    d.is_available,
    d.max_appointments_per_day,
    u.username,
    u.email,
    u.password as encrypted_password,
    u.first_name,
    u.last_name,
    u.mobile,
    u.status,
    u.hospital_id,
    CONCAT(u.first_name, ' ', u.last_name) as full_name,
    STRING_AGG(r.name, ', ') as roles
FROM 
    hms.doctors d
INNER JOIN 
    hms.users u ON d.user_id = u.id
LEFT JOIN 
    hms.user_roles ur ON u.id = ur.user_id
LEFT JOIN 
    hms.roles r ON ur.role_id = r.id
GROUP BY 
    d.id, d.user_id, d.specialization, d.qualification, d.experience_years,
    d.consultation_fee, d.registration_number, d.is_available, 
    d.max_appointments_per_day, u.username, u.email, u.password,
    u.first_name, u.last_name, u.mobile, u.status, u.hospital_id
ORDER BY 
    d.id;

-- Export to CSV format (if you want to save to file)
-- Run this in psql with: \copy (SELECT ...) TO '/path/to/doctors_export.csv' CSV HEADER
\copy (SELECT d.id as doctor_id, d.user_id, d.specialization, d.qualification, d.experience_years, d.consultation_fee, d.registration_number, d.is_available, d.max_appointments_per_day, u.username, u.email, u.first_name, u.last_name, u.mobile, u.status, u.hospital_id, CONCAT(u.first_name, ' ', u.last_name) as full_name FROM hms.doctors d INNER JOIN hms.users u ON d.user_id = u.id ORDER BY d.id) TO 'doctors_complete_data.csv' CSV HEADER;
