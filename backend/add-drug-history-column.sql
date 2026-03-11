-- Add drug_history column to opd_visits table (PostgreSQL)
ALTER TABLE hms.opd_visits ADD COLUMN IF NOT EXISTS drug_history TEXT;
