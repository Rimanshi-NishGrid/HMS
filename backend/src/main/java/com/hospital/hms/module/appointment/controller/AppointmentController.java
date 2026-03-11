package com.hospital.hms.module.appointment.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.appointment.dto.AppointmentRequest;
import com.hospital.hms.module.appointment.dto.AppointmentResponse;
import com.hospital.hms.module.appointment.dto.TimeSlotDto;
import com.hospital.hms.module.appointment.service.AppointmentService;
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
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @Valid @RequestBody AppointmentRequest request) {
        try {
            AppointmentResponse response = appointmentService.bookAppointment(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Appointment booked successfully", response));
        } catch (RuntimeException e) {
            log.error("Appointment booking failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAllAppointments(
            @RequestParam Long hospitalId) {
        List<AppointmentResponse> appointments = appointmentService.getAllAppointmentsByHospital(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Appointments retrieved successfully", appointments));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointmentById(@PathVariable Long id) {
        try {
            AppointmentResponse response = appointmentService.getAppointmentById(id);
            return ResponseEntity.ok(ApiResponse.success("Appointment found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointmentsByDoctor(
            @PathVariable Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AppointmentResponse> appointments = appointmentService.getAppointmentsByDoctor(
                doctorId, date);
        return ResponseEntity.ok(ApiResponse.success("Appointments retrieved", appointments));
    }

    @GetMapping("/doctor/{doctorId}/patients")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getPatientsByDoctor(
            @PathVariable Long doctorId) {
        List<AppointmentResponse> patients = appointmentService.getPatientsByDoctor(doctorId);
        return ResponseEntity.ok(ApiResponse.success("Patients retrieved", patients));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointmentsByPatient(
            @PathVariable Long patientId) {
        List<AppointmentResponse> appointments = appointmentService.getAppointmentsByPatient(patientId);
        return ResponseEntity.ok(ApiResponse.success("Appointments retrieved", appointments));
    }

    @GetMapping("/available-slots")
    public ResponseEntity<ApiResponse<List<TimeSlotDto>>> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<TimeSlotDto> slots = appointmentService.getAvailableSlots(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success("Available slots", slots));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            AppointmentResponse response = appointmentService.updateAppointmentStatus(id, status);
            return ResponseEntity.ok(ApiResponse.success("Status updated", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "") String reason) {
        try {
            appointmentService.cancelAppointment(id, reason);
            return ResponseEntity.ok(ApiResponse.success("Appointment cancelled", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }


    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<com.hospital.hms.module.appointment.dto.AppointmentStatsResponse>> getAppointmentStats(
            @RequestParam Long hospitalId) {
        com.hospital.hms.module.appointment.dto.AppointmentStatsResponse stats =
            appointmentService.getAppointmentStats(hospitalId);
        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", stats));
    }

}
