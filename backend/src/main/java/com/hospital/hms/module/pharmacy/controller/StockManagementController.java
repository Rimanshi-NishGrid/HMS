package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.pharmacy.dto.StockTransferRequest;
import com.hospital.hms.module.pharmacy.entity.BackupStock;
import com.hospital.hms.module.pharmacy.entity.CounterStock;
import com.hospital.hms.module.pharmacy.entity.StockTransfer;
import com.hospital.hms.module.pharmacy.service.StockManagementService;
import com.hospital.hms.module.pharmacy.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/stock-management")
@RequiredArgsConstructor
public class StockManagementController {

    private final StockManagementService stockManagementService;
    private final MedicineService medicineService;

    @PostMapping("/transfer")
    public ResponseEntity<StockTransfer> transferStock(@RequestBody StockTransferRequest request) {
        return ResponseEntity.ok(stockManagementService.transferStock(request));
    }

    @GetMapping("/counter")
    public ResponseEntity<List<CounterStock>> getCounterStock(
            @RequestParam(required = false) Long medicineId) {
        return ResponseEntity.ok(stockManagementService.getCounterStock(medicineId));
    }

    @GetMapping("/backup")
    public ResponseEntity<List<BackupStock>> getBackupStock(
            @RequestParam(required = false) Long medicineId) {
        return ResponseEntity.ok(stockManagementService.getBackupStock(medicineId));
    }

    @GetMapping("/transfers")
    public ResponseEntity<List<StockTransfer>> getStockTransfers(
            @RequestParam(required = false) Long medicineId) {
        return ResponseEntity.ok(stockManagementService.getStockTransfers(medicineId));
    }

    @PostMapping("/create-backup-stock-all")
    public ResponseEntity<ApiResponse<String>> createBackupStockForAllMedicines() {
        try {
            medicineService.createBackupStockForAllMedicines();
            return ResponseEntity.ok(ApiResponse.success("Backup stock created for all medicines", "Process completed successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
