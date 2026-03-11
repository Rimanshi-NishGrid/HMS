-- Create day_care table
CREATE TABLE IF NOT EXISTS hms.day_care (
    id BIGSERIAL PRIMARY KEY,
    day_care_number VARCHAR(50) UNIQUE NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    admission_date DATE NOT NULL,
    admission_time TIMESTAMP NOT NULL,
    discharge_date DATE,
    discharge_time TIMESTAMP,
    procedure_type VARCHAR(50) NOT NULL,
    chief_complaint TEXT,
    medical_history TEXT,
    drug_history TEXT,
    on_examination TEXT,
    diagnosis TEXT,
    treatment_given TEXT,
    advice TEXT,
    prescription TEXT,
    discharge_summary TEXT,
    follow_up_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ADMITTED',
    total_charges DECIMAL(10, 2),
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    admitted_by BIGINT,
    discharged_by BIGINT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_daycare_patient FOREIGN KEY (patient_id) REFERENCES hms.patients(id),
    CONSTRAINT fk_daycare_doctor FOREIGN KEY (doctor_id) REFERENCES hms.doctors(id),
    CONSTRAINT fk_daycare_admitted_by FOREIGN KEY (admitted_by) REFERENCES hms.users(id),
    CONSTRAINT fk_daycare_discharged_by FOREIGN KEY (discharged_by) REFERENCES hms.users(id)
);

-- Create indexes for better query performance
CREATE INDEX idx_daycare_patient ON hms.day_care(patient_id);
CREATE INDEX idx_daycare_doctor ON hms.day_care(doctor_id);
CREATE INDEX idx_daycare_status ON hms.day_care(status);
CREATE INDEX idx_daycare_admission_date ON hms.day_care(admission_date);
CREATE INDEX idx_daycare_number ON hms.day_care(day_care_number);
