-- Cleanup test data created by comprehensive-api-test.sh
-- This script removes test users and patients to allow tests to run cleanly

-- Delete test patient with phone "9876543210" and all related data
DELETE FROM payments WHERE bill_id IN (SELECT id FROM bills WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210'));
DELETE FROM bill_items WHERE bill_id IN (SELECT id FROM bills WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210'));
DELETE FROM bills WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210');
DELETE FROM lab_results WHERE lab_order_id IN (SELECT id FROM lab_orders WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210'));
DELETE FROM lab_order_tests WHERE lab_order_id IN (SELECT id FROM lab_orders WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210'));
DELETE FROM lab_orders WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210');
DELETE FROM prescription_items WHERE prescription_id IN (SELECT id FROM prescriptions WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210'));
DELETE FROM prescriptions WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210');
DELETE FROM opd_visits WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210');
DELETE FROM appointments WHERE patient_id IN (SELECT id FROM patients WHERE phone = '9876543210');
DELETE FROM patients WHERE phone = '9876543210';

-- Also clean up any test patient with email "test.patient@example.com"
DELETE FROM payments WHERE bill_id IN (SELECT id FROM bills WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com'));
DELETE FROM bill_items WHERE bill_id IN (SELECT id FROM bills WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com'));
DELETE FROM bills WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com');
DELETE FROM lab_results WHERE lab_order_id IN (SELECT id FROM lab_orders WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com'));
DELETE FROM lab_order_tests WHERE lab_order_id IN (SELECT id FROM lab_orders WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com'));
DELETE FROM lab_orders WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com');
DELETE FROM prescription_items WHERE prescription_id IN (SELECT id FROM prescriptions WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com'));
DELETE FROM prescriptions WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com');
DELETE FROM opd_visits WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com');
DELETE FROM appointments WHERE patient_id IN (SELECT id FROM patients WHERE email = 'test.patient@example.com');
DELETE FROM patients WHERE email = 'test.patient@example.com';

-- Delete test user "test.doctor" and related data
DELETE FROM appointments WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor'));
DELETE FROM opd_visits WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor'));
DELETE FROM prescriptions WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor'));
DELETE FROM lab_orders WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor'));
DELETE FROM doctor_schedules WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor'));
DELETE FROM doctors WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor');
DELETE FROM user_roles WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor');
DELETE FROM user_departments WHERE user_id IN (SELECT id FROM users WHERE username = 'test.doctor');
DELETE FROM users WHERE username = 'test.doctor';

-- Clean up any user with email "test.doctor@hospital.com"
DELETE FROM appointments WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com'));
DELETE FROM opd_visits WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com'));
DELETE FROM prescriptions WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com'));
DELETE FROM lab_orders WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com'));
DELETE FROM doctor_schedules WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com'));
DELETE FROM doctors WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com');
DELETE FROM user_roles WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com');
DELETE FROM user_departments WHERE user_id IN (SELECT id FROM users WHERE email = 'test.doctor@hospital.com');
DELETE FROM users WHERE email = 'test.doctor@hospital.com';

-- Clean up any user with mobile "9999999999"
DELETE FROM appointments WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999'));
DELETE FROM opd_visits WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999'));
DELETE FROM prescriptions WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999'));
DELETE FROM lab_orders WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999'));
DELETE FROM doctor_schedules WHERE doctor_id IN (SELECT id FROM doctors WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999'));
DELETE FROM doctors WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999');
DELETE FROM user_roles WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999');
DELETE FROM user_departments WHERE user_id IN (SELECT id FROM users WHERE mobile = '9999999999');
DELETE FROM users WHERE mobile = '9999999999';

-- Display cleanup results
SELECT 'Test data cleanup completed' AS status;
