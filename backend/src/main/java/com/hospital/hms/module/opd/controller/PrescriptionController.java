package com.hospital.hms.module.opd.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.opd.dto.PrescriptionRequest;
import com.hospital.hms.module.opd.dto.PrescriptionResponse;
import com.hospital.hms.module.opd.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(
            @Valid @RequestBody PrescriptionRequest request) {
        try {
            PrescriptionResponse response = prescriptionService.createPrescription(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Prescription created successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to create prescription: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getAllPrescriptions(
            @RequestParam Long hospitalId) {
        List<PrescriptionResponse> prescriptions = prescriptionService.getAllPrescriptionsByHospital(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Prescriptions retrieved", prescriptions));
    }



    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> getPrescriptionById(
            @PathVariable Long id) {
        try {
            PrescriptionResponse response = prescriptionService.getPrescriptionById(id);
            return ResponseEntity.ok(ApiResponse.success("Prescription found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/number/{prescriptionNumber}")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> getPrescriptionByNumber(
            @PathVariable String prescriptionNumber) {
        try {
            PrescriptionResponse response = prescriptionService.getPrescriptionByNumber(prescriptionNumber);
            return ResponseEntity.ok(ApiResponse.success("Prescription found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getPrescriptionsByPatient(
            @PathVariable Long patientId) {
        List<PrescriptionResponse> prescriptions = prescriptionService.getPrescriptionsByPatient(patientId);
        return ResponseEntity.ok(ApiResponse.success("Prescriptions retrieved", prescriptions));
    }

    @GetMapping("/visit/{opdVisitId}")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getPrescriptionsByVisit(
            @PathVariable Long opdVisitId) {
        List<PrescriptionResponse> prescriptions = prescriptionService.getPrescriptionsByVisit(opdVisitId);
        return ResponseEntity.ok(ApiResponse.success("Prescriptions retrieved", prescriptions));
    }
}