package com.hospital.hms.module.doctor.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.doctor.dto.DoctorScheduleRequest;
import com.hospital.hms.module.doctor.dto.DoctorScheduleResponse;
import com.hospital.hms.module.doctor.service.DoctorScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors/schedules")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class DoctorScheduleController {

    private final DoctorScheduleService doctorScheduleService;

    @PostMapping
    public ResponseEntity<ApiResponse<DoctorScheduleResponse>> createSchedule(
            @Valid @RequestBody DoctorScheduleRequest request) {
        try {
            DoctorScheduleResponse response = doctorScheduleService.createSchedule(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Schedule created successfully", response));
        } catch (RuntimeException e) {
            log.error("Schedule creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<DoctorScheduleResponse>>> getSchedulesByDoctor(
            @PathVariable Long doctorId) {
        List<DoctorScheduleResponse> schedules = doctorScheduleService.getSchedulesByDoctor(doctorId);
        return ResponseEntity.ok(ApiResponse.success("Schedules retrieved", schedules));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorScheduleResponse>> updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody DoctorScheduleRequest request) {
        try {
            DoctorScheduleResponse response = doctorScheduleService.updateSchedule(id, request);
            return ResponseEntity.ok(ApiResponse.success("Schedule updated", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(@PathVariable Long id) {
        try {
            doctorScheduleService.deleteSchedule(id);
            return ResponseEntity.ok(ApiResponse.success("Schedule deleted", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
