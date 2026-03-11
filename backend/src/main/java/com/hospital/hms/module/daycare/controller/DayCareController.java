package com.hospital.hms.module.daycare.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.daycare.dto.*;
import com.hospital.hms.module.daycare.service.DayCareService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/daycare")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class DayCareController {

    private final DayCareService dayCareService;

    @PostMapping("/admit")
    public ResponseEntity<ApiResponse<DayCareDto>> admitPatient(
            @RequestParam Long userId,
            @Valid @RequestBody DayCareRequest request) {
        DayCareDto response = dayCareService.admitPatient(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Patient admitted for day care successfully", response));
    }

    @PatchMapping("/{dayCareId}/diagnosis")
    public ResponseEntity<ApiResponse<DayCareDto>> enterDiagnosis(
            @PathVariable Long dayCareId,
            @Valid @RequestBody DiagnosisRequest request) {
        DayCareDto response = dayCareService.enterDiagnosis(dayCareId, request);
        return ResponseEntity.ok(ApiResponse.success("Diagnosis entered successfully", response));
    }

    @PatchMapping("/{dayCareId}/discharge")
    public ResponseEntity<ApiResponse<DayCareDto>> dischargePatient(
            @PathVariable Long dayCareId,
            @RequestParam Long userId,
            @Valid @RequestBody DischargeRequest request) {
        DayCareDto response = dayCareService.dischargePatient(dayCareId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Patient discharged successfully", response));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<DayCareDto>>> getActiveAdmissions() {
        List<DayCareDto> admissions = dayCareService.getActiveAdmissions();
        return ResponseEntity.ok(ApiResponse.success("Active admissions retrieved", admissions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DayCareDto>> getById(@PathVariable Long id) {
        DayCareDto dayCare = dayCareService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Day care record found", dayCare));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<DayCareDto>>> getAdmissionsByPatient(
            @PathVariable Long patientId) {
        List<DayCareDto> admissions = dayCareService.getAdmissionsByPatient(patientId);
        return ResponseEntity.ok(ApiResponse.success("Admissions retrieved", admissions));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<DayCareDto>>> getAdmissionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DayCareDto> admissions = dayCareService.getAdmissionsByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Admissions retrieved", admissions));
    }
}
