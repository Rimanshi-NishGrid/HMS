package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.common.service.FileUploadService;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175"})
public class MedicineController {

    private final MedicineService medicineService;
    private final FileUploadService fileUploadService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Medicine>>> searchMedicines(
            @RequestParam(required = false) String query) {
        List<Medicine> medicines = medicineService.searchMedicines(query);
        return ResponseEntity.ok(ApiResponse.success("Medicines retrieved", medicines));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Medicine>>> getAllMedicines() {
        List<Medicine> medicines = medicineService.getAllActiveMedicines();
        return ResponseEntity.ok(ApiResponse.success("Medicines retrieved", medicines));
    }

    @GetMapping("/next-code")
    public ResponseEntity<ApiResponse<String>> getNextMedicineCode(@RequestParam Long hospitalId) {
        try {
            String nextCode = medicineService.getNextMedicineCode(hospitalId);
            return ResponseEntity.ok(ApiResponse.success("Next code generated", nextCode));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<Medicine>>> getLowStockMedicines() {
        List<Medicine> medicines = medicineService.getLowStockMedicines();
        return ResponseEntity.ok(ApiResponse.success("Low stock medicines retrieved", medicines));
    }

    @GetMapping("/backup-stock")
    public ResponseEntity<ApiResponse<List<Medicine>>> getBackupStock() {
        List<Medicine> medicines = medicineService.getBackupStock();
        return ResponseEntity.ok(ApiResponse.success("Backup stock retrieved", medicines));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Medicine>> createMedicine(
            @RequestParam Long hospitalId,
            @RequestBody Medicine medicine) {
        try {
            Medicine created = medicineService.createMedicine(hospitalId, medicine);
            return ResponseEntity.ok(ApiResponse.success("Medicine created successfully", created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping(value = "/with-document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Medicine>> createMedicineWithDocument(
            @RequestParam Long hospitalId,
            @RequestParam String medicineName,
            @RequestParam String genericName,
            @RequestParam String brand,
            @RequestParam String category,
            @RequestParam String manufacturer,
            @RequestParam String batchNumber,
            @RequestParam String manufacturingDate,
            @RequestParam String expiryDate,
            @RequestParam Double purchasePrice,
            @RequestParam Double mrp,
            @RequestParam Double sellPrice,
            @RequestParam Double gstPercentage,
            @RequestParam Integer availableQuantity,
            @RequestParam String rackNumber,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String paymentReference,
            @RequestParam(required = false) String patientCategory,
            @RequestParam(required = false) MultipartFile document) {
        try {
            Medicine medicine = Medicine.builder()
                    .medicineName(medicineName)
                    .genericName(genericName)
                    .brand(brand)
                    .category(category)
                    .manufacturer(manufacturer)
                    .batchNumber(batchNumber)
                    .manufacturingDate(java.time.LocalDate.parse(manufacturingDate))
                    .expiryDate(java.time.LocalDate.parse(expiryDate))
                    .purchasePrice(java.math.BigDecimal.valueOf(purchasePrice))
                    .mrp(java.math.BigDecimal.valueOf(mrp))
                    .sellPrice(java.math.BigDecimal.valueOf(sellPrice))
                    .gstPercentage(java.math.BigDecimal.valueOf(gstPercentage))
                    .availableQuantity(availableQuantity)
                    .rackNumber(rackNumber)
                    .paymentStatus(paymentStatus != null ? paymentStatus : "PENDING")
                    .paymentReference(paymentReference)
                    .patientCategory(patientCategory != null ? patientCategory : "WALKING_CUSTOMER")
                    .isActive(true)
                    .build();

            Medicine created = medicineService.createMedicineWithDocument(hospitalId, medicine, document);
            return ResponseEntity.ok(ApiResponse.success("Medicine created successfully", created));
        } catch (IOException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File upload failed: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Medicine>> updateMedicine(
            @PathVariable Long id,
            @RequestBody Medicine medicine) {
        try {
            Medicine updated = medicineService.updateMedicine(id, medicine);
            return ResponseEntity.ok(ApiResponse.success("Medicine updated successfully", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping(value = "/{id}/with-document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Medicine>> updateMedicineWithDocument(
            @PathVariable Long id,
            @RequestParam String medicineName,
            @RequestParam String genericName,
            @RequestParam String brand,
            @RequestParam String category,
            @RequestParam String manufacturer,
            @RequestParam String batchNumber,
            @RequestParam String manufacturingDate,
            @RequestParam String expiryDate,
            @RequestParam Double purchasePrice,
            @RequestParam Double mrp,
            @RequestParam Double sellPrice,
            @RequestParam Double gstPercentage,
            @RequestParam Integer availableQuantity,
            @RequestParam String rackNumber,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String paymentReference,
            @RequestParam(required = false) String patientCategory,
            @RequestParam(required = false) MultipartFile document) {
        try {
            Medicine medicine = Medicine.builder()
                    .medicineName(medicineName)
                    .genericName(genericName)
                    .brand(brand)
                    .category(category)
                    .manufacturer(manufacturer)
                    .batchNumber(batchNumber)
                    .manufacturingDate(java.time.LocalDate.parse(manufacturingDate))
                    .expiryDate(java.time.LocalDate.parse(expiryDate))
                    .purchasePrice(java.math.BigDecimal.valueOf(purchasePrice))
                    .mrp(java.math.BigDecimal.valueOf(mrp))
                    .sellPrice(java.math.BigDecimal.valueOf(sellPrice))
                    .gstPercentage(java.math.BigDecimal.valueOf(gstPercentage))
                    .availableQuantity(availableQuantity)
                    .rackNumber(rackNumber)
                    .paymentStatus(paymentStatus != null ? paymentStatus : "PENDING")
                    .paymentReference(paymentReference)
                    .patientCategory(patientCategory != null ? patientCategory : "WALKING_CUSTOMER")
                    .build();

            Medicine updated = medicineService.updateMedicineWithDocument(id, medicine, document);
            return ResponseEntity.ok(ApiResponse.success("Medicine updated successfully", updated));
        } catch (IOException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File upload failed: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/document/{medicineId}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long medicineId) {
        try {
            Medicine medicine = medicineService.getMedicineById(medicineId);
            if (medicine.getInvoiceDocumentPath() == null) {
                return ResponseEntity.notFound().build();
            }

            Path filePath = fileUploadService.getFilePath(medicine.getInvoiceDocumentPath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = fileUploadService.getContentType(medicine.getInvoiceDocumentName());
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                                "attachment; filename=\"" + medicine.getInvoiceDocumentName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMedicine(@PathVariable Long id) {
        try {
            medicineService.deleteMedicine(id);
            return ResponseEntity.ok(ApiResponse.success("Medicine deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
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