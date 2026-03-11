package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.StockAdjustmentRequest;
import com.hospital.hms.module.pharmacy.entity.StockAdjustment;
import com.hospital.hms.module.pharmacy.service.StockAdjustmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/stock-adjustment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StockAdjustmentController {

    private final StockAdjustmentService stockAdjustmentService;

    @PostMapping
    public ResponseEntity<StockAdjustment> createAdjustment(@RequestBody StockAdjustmentRequest request) {
        StockAdjustment adjustment = stockAdjustmentService.createAdjustment(request);
        return ResponseEntity.ok(adjustment);
    }

    @GetMapping
    public ResponseEntity<List<StockAdjustment>> getAllAdjustments() {
        return ResponseEntity.ok(stockAdjustmentService.getAllAdjustments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockAdjustment> getAdjustmentById(@PathVariable Long id) {
        return ResponseEntity.ok(stockAdjustmentService.getAdjustmentById(id));
    }

    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<List<StockAdjustment>> getAdjustmentsByMedicine(@PathVariable Long medicineId) {
        return ResponseEntity.ok(stockAdjustmentService.getAdjustmentsByMedicine(medicineId));
    }

    @GetMapping("/type/{adjustmentType}")
    public ResponseEntity<List<StockAdjustment>> getAdjustmentsByType(@PathVariable String adjustmentType) {
        return ResponseEntity.ok(stockAdjustmentService.getAdjustmentsByType(adjustmentType));
    }

    @GetMapping("/location/{stockLocation}")
    public ResponseEntity<List<StockAdjustment>> getAdjustmentsByLocation(@PathVariable String stockLocation) {
        return ResponseEntity.ok(stockAdjustmentService.getAdjustmentsByLocation(stockLocation));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<StockAdjustment>> getAdjustmentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(stockAdjustmentService.getAdjustmentsByDateRange(startDate, endDate));
    }
}
