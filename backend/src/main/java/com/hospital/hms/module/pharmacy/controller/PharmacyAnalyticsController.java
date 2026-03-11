package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.PharmacyAnalyticsResponse;
import com.hospital.hms.module.pharmacy.dto.PharmacyDashboardResponse;
import com.hospital.hms.module.pharmacy.service.PharmacyAnalyticsService;
import com.hospital.hms.module.pharmacy.service.PharmacyDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/pharmacy/analytics")
@RequiredArgsConstructor
public class PharmacyAnalyticsController {

    private final PharmacyAnalyticsService analyticsService;
    private final PharmacyDashboardService dashboardService;

    @GetMapping("/dashboard")
    public ResponseEntity<PharmacyDashboardResponse> getDashboardMetrics() {
        return ResponseEntity.ok(dashboardService.getDashboardMetrics());
    }

    @GetMapping("/daily")
    public ResponseEntity<PharmacyAnalyticsResponse> getDailyAnalytics() {
        return ResponseEntity.ok(analyticsService.getDailyAnalytics());
    }

    @GetMapping("/monthly")
    public ResponseEntity<PharmacyAnalyticsResponse> getMonthlyAnalytics() {
        return ResponseEntity.ok(analyticsService.getMonthlyAnalytics());
    }

    @GetMapping("/custom")
    public ResponseEntity<PharmacyAnalyticsResponse> getCustomAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(analyticsService.getAnalytics(startDate, endDate));
    }
}
