package com.hospital.hms.module.patient.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.patient.dto.PatientRequest;
import com.hospital.hms.module.patient.dto.PatientResponse;
import com.hospital.hms.module.patient.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    public ResponseEntity<ApiResponse<PatientResponse>> registerPatient(
            @RequestParam Long hospitalId,
            @Valid @RequestBody PatientRequest request) {
        try {
            PatientResponse response = patientService.registerPatient(hospitalId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Patient registered successfully", response));
        } catch (RuntimeException e) {
            log.error("Patient registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatientById(@PathVariable Long id) {
        try {
            PatientResponse response = patientService.getPatientById(id);
            return ResponseEntity.ok(ApiResponse.success("Patient found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/uhid/{uhid}")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatientByUhid(@PathVariable String uhid) {
        try {
            PatientResponse response = patientService.getPatientByUhid(uhid);
            return ResponseEntity.ok(ApiResponse.success("Patient found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PatientResponse>>> getAllPatients(
            @RequestParam Long hospitalId) {
        List<PatientResponse> patients = patientService.getAllPatients(hospitalId);
        return ResponseEntity.ok(
                ApiResponse.success("Patients retrieved successfully", patients));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PatientResponse>>> searchPatients(
            @RequestParam Long hospitalId,
            @RequestParam String query) {
        List<PatientResponse> patients = patientService.searchPatients(hospitalId, query);
        return ResponseEntity.ok(
                ApiResponse.success("Search results", patients));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {
        try {
            PatientResponse response = patientService.updatePatient(id, request);
            return ResponseEntity.ok(ApiResponse.success("Patient updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePatient(@PathVariable Long id) {
        try {
            patientService.deletePatient(id);
            return ResponseEntity.ok(ApiResponse.success("Patient deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getPatientCount(@RequestParam Long hospitalId) {
        Long count = patientService.getPatientCount(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Patient count", count));
    }
}