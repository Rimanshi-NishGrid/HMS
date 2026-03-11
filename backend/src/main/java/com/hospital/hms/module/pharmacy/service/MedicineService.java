package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.common.service.CodeGenerationService;
import com.hospital.hms.common.service.FileUploadService;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.entity.BackupStock;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import com.hospital.hms.module.pharmacy.repository.BackupStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final BackupStockRepository backupStockRepository;
    private final CodeGenerationService codeGenerationService;
    private final FileUploadService fileUploadService;

    public List<Medicine> searchMedicines(String search) {
        if (search == null || search.trim().isEmpty()) {
            return medicineRepository.findByIsActive(true);
        }
        return medicineRepository.searchMedicines(search);
    }

    public List<Medicine> getAllActiveMedicines() {
        return medicineRepository.findByIsActive(true);
    }

    public Medicine getMedicineById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));
    }

    public List<Medicine> getLowStockMedicines() {
        // Return empty list for now since we don't have stock tracking in Medicine entity
        // This would need to be implemented with inventory management
        return List.of();
    }

    public List<Medicine> getBackupStock() {
        // Return medicines that are newly added and considered as backup stock
        // For now, return all active medicines with quantity > 0
        return medicineRepository.findByIsActiveAndAvailableQuantityGreaterThan(true, 0);
    }

    @Transactional
    public Medicine createMedicine(Long hospitalId, Medicine medicine) {
        // Auto-generate medicine code
        String medicineCode = codeGenerationService.generateMedicineCode(hospitalId);
        medicine.setMedicineCode(medicineCode);
        
        // Set default values if not provided
        if (medicine.getIsActive() == null) {
            medicine.setIsActive(true);
        }
        if (medicine.getAvailableQuantity() == null) {
            medicine.setAvailableQuantity(0);
        }
        if (medicine.getReservedQuantity() == null) {
            medicine.setReservedQuantity(0);
        }
        if (medicine.getPaymentStatus() == null) {
            medicine.setPaymentStatus("PENDING");
        }
        if (medicine.getPatientCategory() == null) {
            medicine.setPatientCategory("WALKING_CUSTOMER");
        }
        
        log.info("Creating new medicine: {} with code: {} - Available quantity: {}", 
                medicine.getMedicineName(), medicineCode, medicine.getAvailableQuantity());
        
        // Save the medicine first
        Medicine savedMedicine = medicineRepository.save(medicine);
        
        // Automatically create backup stock entry
        createBackupStockEntry(savedMedicine);
        
        return savedMedicine;
    }

    @Transactional
    public Medicine createMedicineWithDocument(Long hospitalId, Medicine medicine, MultipartFile document) throws IOException {
        // Handle document upload if provided
        if (document != null && !document.isEmpty()) {
            String filePath = fileUploadService.uploadFile(document, "medicine-documents");
            medicine.setInvoiceDocumentPath(filePath);
            medicine.setInvoiceDocumentName(document.getOriginalFilename());
            medicine.setInvoiceDocumentType(document.getContentType());
            medicine.setInvoiceDocumentSize(document.getSize());
        }
        
        return createMedicine(hospitalId, medicine);
    }

    public Medicine updateMedicine(Long id, Medicine medicine) {
        Medicine existing = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found with id: " + id));
        
        // Update fields
        existing.setMedicineCode(medicine.getMedicineCode());
        existing.setMedicineName(medicine.getMedicineName());
        existing.setGenericName(medicine.getGenericName());
        existing.setCategory(medicine.getCategory());
        existing.setManufacturer(medicine.getManufacturer());
        existing.setUnitPrice(medicine.getUnitPrice());
        existing.setAvailableQuantity(medicine.getAvailableQuantity());
        existing.setComposition(medicine.getComposition());
        existing.setStorageConditions(medicine.getStorageConditions());
        existing.setManufacturingDate(medicine.getManufacturingDate());
        existing.setExpiryDate(medicine.getExpiryDate());
        existing.setPaymentStatus(medicine.getPaymentStatus());
        existing.setPaymentReference(medicine.getPaymentReference());
        existing.setPatientCategory(medicine.getPatientCategory());
        
        if (medicine.getIsActive() != null) {
            existing.setIsActive(medicine.getIsActive());
        }
        
        log.info("Updating medicine: {}", existing.getMedicineName());
        return medicineRepository.save(existing);
    }

    public Medicine updateMedicineWithDocument(Long id, Medicine medicine, MultipartFile document) throws IOException {
        Medicine existing = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found with id: " + id));
        
        // Handle document upload if provided
        if (document != null && !document.isEmpty()) {
            // Delete old document if exists
            if (existing.getInvoiceDocumentPath() != null) {
                fileUploadService.deleteFile(existing.getInvoiceDocumentPath());
            }
            
            // Upload new document
            String filePath = fileUploadService.uploadFile(document, "medicine-documents");
            existing.setInvoiceDocumentPath(filePath);
            existing.setInvoiceDocumentName(document.getOriginalFilename());
            existing.setInvoiceDocumentType(document.getContentType());
            existing.setInvoiceDocumentSize(document.getSize());
        }
        
        // Update other fields
        return updateMedicine(id, medicine);
    }

    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found with id: " + id));
        
        // Delete associated document if exists
        if (medicine.getInvoiceDocumentPath() != null) {
            fileUploadService.deleteFile(medicine.getInvoiceDocumentPath());
        }
        
        // Soft delete by setting isActive to false
        medicine.setIsActive(false);
        medicineRepository.save(medicine);
        log.info("Deleted medicine: {}", medicine.getMedicineName());
    }

    public String getNextMedicineCode(Long hospitalId) {
        return codeGenerationService.generateMedicineCode(hospitalId);
    }
    
    /**
     * Creates backup stock entries for all existing medicines that don't have backup stock
     */
    @Transactional
    public void createBackupStockForAllMedicines() {
        log.info("Starting to create backup stock for all existing medicines...");
        
        List<Medicine> allMedicines = medicineRepository.findByIsActive(true);
        log.info("Found {} active medicines to process", allMedicines.size());
        
        int processed = 0;
        int created = 0;
        int skipped = 0;
        
        for (Medicine medicine : allMedicines) {
            try {
                log.debug("Processing medicine: {} (ID: {})", medicine.getMedicineName(), medicine.getId());
                
                // Check if backup stock already exists for this medicine
                boolean backupExists = backupStockRepository.existsByMedicineIdAndIsActiveTrue(medicine.getId());
                
                if (!backupExists) {
                    log.info("Creating backup stock for medicine: {} (ID: {})", medicine.getMedicineName(), medicine.getId());
                    createBackupStockEntry(medicine);
                    created++;
                } else {
                    log.debug("Backup stock already exists for medicine: {} (ID: {})", medicine.getMedicineName(), medicine.getId());
                    skipped++;
                }
                processed++;
            } catch (Exception e) {
                log.error("Failed to process medicine: {} (ID: {}) - Error: {}", 
                         medicine.getMedicineName(), medicine.getId(), e.getMessage(), e);
            }
        }
        
        log.info("Completed backup stock creation. Total processed: {}, Created: {} new backup stock entries, Skipped: {} existing entries", 
                processed, created, skipped);
    }
    
    /**
     * Automatically creates a backup stock entry when a medicine is added
     */
    private void createBackupStockEntry(Medicine medicine) {
        try {
            log.info("Creating backup stock entry for medicine: {} (ID: {})", medicine.getMedicineName(), medicine.getId());
            
            // Generate batch number if not provided
            String batchNumber = medicine.getBatchNumber();
            if (batchNumber == null || batchNumber.trim().isEmpty()) {
                batchNumber = "BATCH-" + medicine.getId() + "-" + System.currentTimeMillis();
                log.info("Generated batch number: {}", batchNumber);
            }
            
            // Set expiry date if not provided (default to 2 years from now)
            LocalDate expiryDate = medicine.getExpiryDate();
            if (expiryDate == null) {
                expiryDate = LocalDate.now().plusYears(2);
                log.info("Generated expiry date: {}", expiryDate);
            }
            
            // Get quantity from medicine
            Integer quantity = medicine.getAvailableQuantity() != null ? medicine.getAvailableQuantity() : 0;
            log.info("Using quantity: {}", quantity);
            
            // Create backup stock entry
            BackupStock backupStock = BackupStock.builder()
                    .medicine(medicine)
                    .batchNumber(batchNumber)
                    .quantity(quantity)
                    .expiryDate(expiryDate)
                    .purchasePrice(medicine.getPurchasePrice())
                    .sellingPrice(medicine.getSellPrice())
                    .mrp(medicine.getMrp())
                    .isActive(true)
                    .notes("Auto-created from medicine entry")
                    .build();
            
            BackupStock savedBackupStock = backupStockRepository.save(backupStock);
            
            log.info("Successfully created backup stock entry with ID: {} for medicine: {} with batch: {} and quantity: {}", 
                    savedBackupStock.getId(), medicine.getMedicineName(), batchNumber, quantity);
                    
        } catch (Exception e) {
            log.error("Failed to create backup stock entry for medicine: {} (ID: {}) - Error: {}", 
                    medicine.getMedicineName(), medicine.getId(), e.getMessage(), e);
            // Don't throw exception to avoid breaking medicine creation
        }
    }
}