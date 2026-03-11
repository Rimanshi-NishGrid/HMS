-- Create OPD visits for Dr. Tanya Singh (doctor_id = 1) for today
-- This will make patients appear in the doctor's queue

-- First, let's check today's date
SELECT CURRENT_DATE as today;

-- Create OPD visits for some patients with Dr. Tanya for today
INSERT INTO opd_visits (
    patient_id,
    doctor_id,
    visit_date,
    visit_type,
    status,
    chief_complaint,
    created_at,
    updated_at
) VALUES
-- Visit 1: Patient1 Pat
(
    6,  -- patient_id for Patient1 Pat
    1,  -- doctor_id for Dr. Tanya Singh
    CURRENT_DATE,
    'CONSULTATION',
    'SCHEDULED',
    'Fever and headache for 2 days',
    NOW(),
    NOW()
),
-- Visit 2: Prince Kumar
(
    8,  -- patient_id for Prince Kumar
    1,  -- doctor_id for Dr. Tanya Singh
    CURRENT_DATE,
    'FOLLOW_UP',
    'SCHEDULED',
    'Follow-up for previous treatment',
    NOW(),
    NOW()
),
-- Visit 3: Test Patient
(
    9,  -- patient_id for Test Patient
    1,  -- doctor_id for Dr. Tanya Singh
    CURRENT_DATE,
    'CONSULTATION',
    'IN_PROGRESS',
    'Chest pain and breathing difficulty',
    NOW(),
    NOW()
);

-- Verify the visits were created
SELECT 
    v.id as visit_id,
    p.uhid,
    p.first_name || ' ' || p.last_name as patient_name,
    v.visit_date,
    v.visit_type,
    v.status,
    v.chief_complaint
FROM opd_visits v
JOIN patients p ON v.patient_id = p.id
WHERE v.doctor_id = 1 
  AND v.visit_date = CURRENT_DATE
ORDER BY v.id;
