package com.hospital.hms.module.daycare.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisRequest {
    private String chiefComplaint;
    private String medicalHistory;
    private String drugHistory;
    private String onExamination;
    private String diagnosis;
    private String treatmentGiven;
    private String advice;
    private String prescription;
}
