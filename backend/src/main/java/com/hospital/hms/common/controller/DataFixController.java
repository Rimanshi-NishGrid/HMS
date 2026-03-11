package com.hospital.hms.common.controller;

import com.hospital.hms.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/data-fix")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class DataFixController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/fix-hospital-associations")
    public ApiResponse<Map<String, Object>> fixHospitalAssociations() {
        try {
            Map<String, Object> result = new HashMap<>();

            // Count users without hospital before fix
            Integer usersWithoutHospital = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.users WHERE hospital_id IS NULL",
                Integer.class
            );
            result.put("usersWithoutHospitalBefore", usersWithoutHospital);

            // Fix users without hospital
            int updatedUsers = jdbcTemplate.update(
                "UPDATE hms.users SET hospital_id = 1 WHERE hospital_id IS NULL"
            );
            result.put("usersUpdated", updatedUsers);

            // Count users without hospital after fix
            Integer usersWithoutHospitalAfter = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.users WHERE hospital_id IS NULL",
                Integer.class
            );
            result.put("usersWithoutHospitalAfter", usersWithoutHospitalAfter);

            // Count doctors with hospital
            Integer doctorsWithHospital = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.doctors d JOIN hms.users u ON d.user_id = u.id WHERE u.hospital_id = 1",
                Integer.class
            );
            result.put("doctorsWithHospital", doctorsWithHospital);

            // Count patients with hospital
            Integer patientsWithHospital = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.patients WHERE hospital_id = 1",
                Integer.class
            );
            result.put("patientsWithHospital", patientsWithHospital);

            log.info("Hospital associations fixed: {} users updated", updatedUsers);

            return ApiResponse.success("Hospital associations fixed successfully", result);
        } catch (Exception e) {
            log.error("Failed to fix hospital associations", e);
            return ApiResponse.error("Failed to fix hospital associations: " + e.getMessage());
        }
    }

    @GetMapping("/verify-data")
    public ApiResponse<Map<String, Object>> verifyData() {
        try {
            Map<String, Object> result = new HashMap<>();

            // Count users without hospital
            Integer usersWithoutHospital = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.users WHERE hospital_id IS NULL",
                Integer.class
            );
            result.put("usersWithoutHospital", usersWithoutHospital);

            // Count total users
            Integer totalUsers = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.users",
                Integer.class
            );
            result.put("totalUsers", totalUsers);

            // Count doctors
            Integer totalDoctors = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.doctors d JOIN hms.users u ON d.user_id = u.id WHERE u.hospital_id = 1",
                Integer.class
            );
            result.put("totalDoctors", totalDoctors);

            // Count patients
            Integer totalPatients = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hms.patients",
                Integer.class
            );
            result.put("totalPatients", totalPatients);

            // Count SuperAdmins
            Integer totalSuperAdmins = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT u.id) FROM hms.users u " +
                "JOIN hms.user_roles ur ON u.id = ur.user_id " +
                "JOIN hms.roles r ON ur.role_id = r.id " +
                "WHERE r.role_name = 'SUPER_ADMIN' AND u.hospital_id = 1",
                Integer.class
            );
            result.put("totalSuperAdmins", totalSuperAdmins);

            return ApiResponse.success("Data verification completed", result);
        } catch (Exception e) {
            log.error("Failed to verify data", e);
            return ApiResponse.error("Failed to verify data: " + e.getMessage());
        }
    }

    @GetMapping("/test-doctors")
    public ApiResponse<List<Map<String, Object>>> testDoctors() {
        try {
            List<Map<String, Object>> doctors = jdbcTemplate.query(
                "SELECT d.id, u.first_name, u.last_name, d.specialization, d.registration_number, " +
                "d.consultation_fee, d.experience_years, u.hospital_id " +
                "FROM hms.doctors d " +
                "JOIN hms.users u ON d.user_id = u.id " +
                "WHERE u.hospital_id = 1",
                (rs, rowNum) -> {
                    Map<String, Object> doctor = new HashMap<>();
                    doctor.put("id", rs.getLong("id"));
                    doctor.put("firstName", rs.getString("first_name"));
                    doctor.put("lastName", rs.getString("last_name"));
                    doctor.put("specialization", rs.getString("specialization"));
                    doctor.put("registrationNumber", rs.getString("registration_number"));
                    doctor.put("consultationFee", rs.getBigDecimal("consultation_fee"));
                    doctor.put("experienceYears", rs.getInt("experience_years"));
                    doctor.put("hospitalId", rs.getLong("hospital_id"));
                    return doctor;
                }
            );

            return ApiResponse.success("Doctors retrieved successfully", doctors);
        } catch (Exception e) {
            log.error("Failed to retrieve doctors", e);
            return ApiResponse.error("Failed to retrieve doctors: " + e.getMessage());
        }
    }

    @GetMapping("/test-appointments")
    public ApiResponse<List<Map<String, Object>>> testAppointments() {
        try {
            List<Map<String, Object>> appointments = jdbcTemplate.query(
                "SELECT a.id, a.appointment_date, a.appointment_time, a.appointment_type, " +
                "a.status, a.token_number, a.chief_complaint, " +
                "p.first_name as patient_first, p.last_name as patient_last, " +
                "u.first_name as doctor_first, u.last_name as doctor_last " +
                "FROM hms.appointments a " +
                "JOIN hms.patients p ON a.patient_id = p.id " +
                "JOIN hms.doctors d ON a.doctor_id = d.id " +
                "JOIN hms.users u ON d.user_id = u.id " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC",
                (rs, rowNum) -> {
                    Map<String, Object> appointment = new HashMap<>();
                    appointment.put("id", rs.getLong("id"));
                    appointment.put("appointmentDate", rs.getDate("appointment_date"));
                    appointment.put("appointmentTime", rs.getTime("appointment_time"));
                    appointment.put("appointmentType", rs.getString("appointment_type"));
                    appointment.put("status", rs.getString("status"));
                    appointment.put("consultationNumber", rs.getString("consultation_number"));
                    appointment.put("chiefComplaint", rs.getString("chief_complaint"));
                    appointment.put("patientName", rs.getString("patient_first") + " " + rs.getString("patient_last"));
                    appointment.put("doctorName", rs.getString("doctor_first") + " " + rs.getString("doctor_last"));
                    return appointment;
                }
            );

            return ApiResponse.success("Appointments retrieved successfully", appointments);
        } catch (Exception e) {
            log.error("Failed to retrieve appointments", e);
            return ApiResponse.error("Failed to retrieve appointments: " + e.getMessage());
        }
    }
}
