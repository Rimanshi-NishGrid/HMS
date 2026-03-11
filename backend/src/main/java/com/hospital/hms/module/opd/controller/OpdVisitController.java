package com.hospital.hms.module.opd.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.opd.dto.OpdVisitRequest;
import com.hospital.hms.module.opd.dto.OpdVisitResponse;
import com.hospital.hms.module.opd.service.OpdVisitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/opd/visits")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class OpdVisitController {

    private final OpdVisitService opdVisitService;

    @PostMapping
    public ResponseEntity<ApiResponse<OpdVisitResponse>> createVisit(
            @Valid @RequestBody OpdVisitRequest request) {
        try {
            OpdVisitResponse response = opdVisitService.createVisit(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("OPD visit created successfully", response));
        } catch (RuntimeException e) {
            log.error("Failed to create OPD visit: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/from-appointment/{appointmentId}")
    public ResponseEntity<ApiResponse<OpdVisitResponse>> createVisitFromAppointment(
            @PathVariable Long appointmentId) {
        try {
            OpdVisitResponse response = opdVisitService.createVisitFromAppointment(appointmentId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("OPD visit created from appointment", response));
        } catch (RuntimeException e) {
            log.error("Failed to create OPD visit from appointment: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<OpdVisitResponse>>> getAllVisits(
            @RequestParam Long hospitalId) {
        List<OpdVisitResponse> visits = opdVisitService.getAllVisitsByHospital(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Visits retrieved", visits));
    }

    @GetMapping("/queue")
    public ResponseEntity<ApiResponse<List<OpdVisitResponse>>> getOpdQueue(
            @RequestParam Long hospitalId) {
        List<OpdVisitResponse> queue = opdVisitService.getOpdQueue(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("OPD queue retrieved successfully", queue));
    }



    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OpdVisitResponse>> getVisitById(@PathVariable Long id) {
        try {
            OpdVisitResponse response = opdVisitService.getVisitById(id);
            return ResponseEntity.ok(ApiResponse.success("Visit found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<OpdVisitResponse>>> getVisitsByPatient(
            @PathVariable Long patientId) {
        List<OpdVisitResponse> visits = opdVisitService.getVisitsByPatient(patientId);
        return ResponseEntity.ok(ApiResponse.success("Visits retrieved", visits));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<OpdVisitResponse>>> getVisitsByDoctorAndDate(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<OpdVisitResponse> visits = opdVisitService.getVisitsByDoctorAndDate(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success("Visits retrieved", visits));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OpdVisitResponse>> updateVisit(
            @PathVariable Long id,
            @Valid @RequestBody OpdVisitRequest request) {
        try {
            OpdVisitResponse response = opdVisitService.updateVisit(id, request);
            return ResponseEntity.ok(ApiResponse.success("Visit updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Void>> completeVisit(@PathVariable Long id) {
        try {
            opdVisitService.completeVisit(id);
            return ResponseEntity.ok(ApiResponse.success("Visit completed successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OpdVisitResponse>> updateVisitStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            OpdVisitResponse response = opdVisitService.updateVisitStatus(id, status);
            return ResponseEntity.ok(ApiResponse.success("Status updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}