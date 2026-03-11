package com.hospital.hms.module.ipd.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.ipd.dto.*;
import com.hospital.hms.module.ipd.service.AdmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ipd/admissions")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class AdmissionController {

    private final AdmissionService admissionService;

    @PostMapping
    public ResponseEntity<ApiResponse<AdmissionResponse>> admitPatient(
            @RequestParam Long userId,
            @Valid @RequestBody AdmissionRequest request) {
        AdmissionResponse response = admissionService.admitPatient(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Patient admitted successfully", response));
    }

    @PatchMapping("/{admissionId}/transfer")
    public ResponseEntity<ApiResponse<AdmissionResponse>> transferBed(
            @PathVariable Long admissionId,
            @Valid @RequestBody TransferRequest request) {
        AdmissionResponse response = admissionService.transferBed(admissionId, request);
        return ResponseEntity.ok(ApiResponse.success("Bed transferred successfully", response));
    }

    @PatchMapping("/{admissionId}/discharge")
    public ResponseEntity<ApiResponse<AdmissionResponse>> dischargePatient(
            @PathVariable Long admissionId,
            @RequestParam Long userId,
            @Valid @RequestBody DischargeRequest request) {
        AdmissionResponse response = admissionService.dischargePatient(admissionId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Patient discharged successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AdmissionResponse>>> getActiveAdmissions() {
        List<AdmissionResponse> admissions = admissionService.getActiveAdmissions();
        return ResponseEntity.ok(ApiResponse.success("Active admissions retrieved", admissions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdmissionResponse>> getAdmissionById(@PathVariable Long id) {
        AdmissionResponse admission = admissionService.getAdmissionById(id);
        return ResponseEntity.ok(ApiResponse.success("Admission found", admission));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<AdmissionResponse>>> getAdmissionsByPatient(@PathVariable Long patientId) {
        List<AdmissionResponse> admissions = admissionService.getAdmissionsByPatient(patientId);
        return ResponseEntity.ok(ApiResponse.success("Admissions retrieved", admissions));
    }
}