package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.StockAdjustmentRequest;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StockAdjustmentService {

    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final MedicineRepository medicineRepository;
    private final CounterStockRepository counterStockRepository;
    private final BackupStockRepository backupStockRepository;
    private final UserRepository userRepository;

    @Transactional
    public StockAdjustment createAdjustment(StockAdjustmentRequest request) {
        User currentUser = getCurrentUser();

        // Validate medicine
        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        // Generate adjustment number
        String adjustmentNumber = generateAdjustmentNumber();

        // Create adjustment record
        StockAdjustment adjustment = StockAdjustment.builder()
                .adjustmentNumber(adjustmentNumber)
                .medicine(medicine)
                .adjustmentType(request.getAdjustmentType())
                .quantity(request.getQuantity())
                .reason(request.getReason())
                .batchNumber(request.getBatchNumber())
                .stockLocation(request.getStockLocation())
                .adjustedBy(currentUser)
                .notes(request.getNotes())
                .build();

        // Apply stock adjustment
        applyStockAdjustment(request);

        return stockAdjustmentRepository.save(adjustment);
    }

    private void applyStockAdjustment(StockAdjustmentRequest request) {
        String location = request.getStockLocation();
        String type = request.getAdjustmentType();
        Integer quantity = request.getQuantity();
        Long medicineId = request.getMedicineId();
        String batchNumber = request.getBatchNumber();

        if ("COUNTER".equals(location)) {
            applyCounterStockAdjustment(medicineId, batchNumber, type, quantity);
        } else if ("BACKUP".equals(location)) {
            applyBackupStockAdjustment(medicineId, batchNumber, type, quantity);
        }
    }

    private void applyCounterStockAdjustment(Long medicineId, String batchNumber, String type, Integer quantity) {
        List<CounterStock> stocks;
        
        if (batchNumber != null && !batchNumber.isEmpty()) {
            Optional<CounterStock> stockOpt = counterStockRepository.findByMedicineIdAndBatchNumberAndIsActiveTrue(medicineId, batchNumber);
            stocks = stockOpt.map(List::of).orElse(List.of());
        } else {
            stocks = counterStockRepository.findByMedicineIdAndIsActiveTrue(medicineId);
        }

        if ("ADD".equals(type) || "CORRECTION".equals(type)) {
            // Add stock
            if (stocks.isEmpty()) {
                // Create new stock entry
                Medicine medicine = medicineRepository.findById(medicineId)
                        .orElseThrow(() -> new RuntimeException("Medicine not found"));
                CounterStock newStock = CounterStock.builder()
                        .medicine(medicine)
                        .batchNumber(batchNumber)
                        .quantity(quantity)
                        .isActive(true)
                        .build();
                counterStockRepository.save(newStock);
            } else {
                // Add to existing stock
                CounterStock stock = stocks.get(0);
                stock.setQuantity(stock.getQuantity() + quantity);
                counterStockRepository.save(stock);
            }
        } else if ("REMOVE".equals(type) || "DAMAGE".equals(type) || "EXPIRED".equals(type)) {
            // Remove stock
            if (stocks.isEmpty()) {
                throw new RuntimeException("No stock available to remove");
            }
            
            int remainingQty = quantity;
            for (CounterStock stock : stocks) {
                if (remainingQty <= 0) break;

                int deductQty = Math.min(stock.getQuantity(), remainingQty);
                stock.setQuantity(stock.getQuantity() - deductQty);
                
                if (stock.getQuantity() == 0) {
                    stock.setIsActive(false);
                }
                
                counterStockRepository.save(stock);
                remainingQty -= deductQty;
            }

            if (remainingQty > 0) {
                throw new RuntimeException("Insufficient stock to remove");
            }
        }
    }

    private void applyBackupStockAdjustment(Long medicineId, String batchNumber, String type, Integer quantity) {
        List<BackupStock> stocks;
        
        if (batchNumber != null && !batchNumber.isEmpty()) {
            Optional<BackupStock> stockOpt = backupStockRepository.findByMedicineIdAndBatchNumberAndIsActiveTrue(medicineId, batchNumber);
            stocks = stockOpt.map(List::of).orElse(List.of());
        } else {
            stocks = backupStockRepository.findByMedicineIdAndIsActiveTrue(medicineId);
        }

        if ("ADD".equals(type) || "CORRECTION".equals(type)) {
            // Add stock
            if (stocks.isEmpty()) {
                // Create new stock entry
                Medicine medicine = medicineRepository.findById(medicineId)
                        .orElseThrow(() -> new RuntimeException("Medicine not found"));
                BackupStock newStock = BackupStock.builder()
                        .medicine(medicine)
                        .batchNumber(batchNumber)
                        .quantity(quantity)
                        .isActive(true)
                        .build();
                backupStockRepository.save(newStock);
            } else {
                // Add to existing stock
                BackupStock stock = stocks.get(0);
                stock.setQuantity(stock.getQuantity() + quantity);
                backupStockRepository.save(stock);
            }
        } else if ("REMOVE".equals(type) || "DAMAGE".equals(type) || "EXPIRED".equals(type)) {
            // Remove stock
            if (stocks.isEmpty()) {
                throw new RuntimeException("No stock available to remove");
            }
            
            int remainingQty = quantity;
            for (BackupStock stock : stocks) {
                if (remainingQty <= 0) break;

                int deductQty = Math.min(stock.getQuantity(), remainingQty);
                stock.setQuantity(stock.getQuantity() - deductQty);
                
                if (stock.getQuantity() == 0) {
                    stock.setIsActive(false);
                }
                
                backupStockRepository.save(stock);
                remainingQty -= deductQty;
            }

            if (remainingQty > 0) {
                throw new RuntimeException("Insufficient stock to remove");
            }
        }
    }

    public List<StockAdjustment> getAllAdjustments() {
        return stockAdjustmentRepository.findAllByOrderByAdjustmentDateDesc();
    }

    public StockAdjustment getAdjustmentById(Long id) {
        return stockAdjustmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock adjustment not found"));
    }

    public List<StockAdjustment> getAdjustmentsByMedicine(Long medicineId) {
        return stockAdjustmentRepository.findByMedicineIdOrderByAdjustmentDateDesc(medicineId);
    }

    public List<StockAdjustment> getAdjustmentsByType(String adjustmentType) {
        return stockAdjustmentRepository.findByAdjustmentTypeOrderByAdjustmentDateDesc(adjustmentType);
    }

    public List<StockAdjustment> getAdjustmentsByLocation(String stockLocation) {
        return stockAdjustmentRepository.findByStockLocationOrderByAdjustmentDateDesc(stockLocation);
    }

    public List<StockAdjustment> getAdjustmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return stockAdjustmentRepository.findByAdjustmentDateBetweenOrderByAdjustmentDateDesc(startDate, endDate);
    }

    private String generateAdjustmentNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = stockAdjustmentRepository.count() + 1;
        return "ADJ-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
