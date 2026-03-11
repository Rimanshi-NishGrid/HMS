package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.StockTransferRequest;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockManagementService {

    private final CounterStockRepository counterStockRepository;
    private final BackupStockRepository backupStockRepository;
    private final StockTransferRepository stockTransferRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    @Transactional
    public StockTransfer transferStock(StockTransferRequest request) {
        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        User currentUser = getCurrentUser();

        // Deduct from source
        if ("BACKUP".equals(request.getFromLocation())) {
            BackupStock backupStock = backupStockRepository
                    .findByMedicineIdAndBatchNumberAndIsActiveTrue(request.getMedicineId(), request.getBatchNumber())
                    .orElseThrow(() -> new RuntimeException("Backup stock not found"));

            if (backupStock.getQuantity() < request.getQuantity()) {
                throw new RuntimeException("Insufficient backup stock");
            }

            backupStock.setQuantity(backupStock.getQuantity() - request.getQuantity());
            backupStockRepository.save(backupStock);

        } else if ("COUNTER".equals(request.getFromLocation())) {
            CounterStock counterStock = counterStockRepository
                    .findByMedicineIdAndBatchNumberAndIsActiveTrue(request.getMedicineId(), request.getBatchNumber())
                    .orElseThrow(() -> new RuntimeException("Counter stock not found"));

            if (counterStock.getQuantity() < request.getQuantity()) {
                throw new RuntimeException("Insufficient counter stock");
            }

            counterStock.setQuantity(counterStock.getQuantity() - request.getQuantity());
            counterStockRepository.save(counterStock);
        }

        // Add to destination
        if ("BACKUP".equals(request.getToLocation())) {
            BackupStock backupStock = backupStockRepository
                    .findByMedicineIdAndBatchNumberAndIsActiveTrue(request.getMedicineId(), request.getBatchNumber())
                    .orElse(null);

            if (backupStock != null) {
                backupStock.setQuantity(backupStock.getQuantity() + request.getQuantity());
                backupStockRepository.save(backupStock);
            } else {
                // Create new backup stock entry
                CounterStock sourceStock = counterStockRepository
                        .findByMedicineIdAndBatchNumberAndIsActiveTrue(request.getMedicineId(), request.getBatchNumber())
                        .orElseThrow(() -> new RuntimeException("Source stock not found"));

                BackupStock newBackupStock = BackupStock.builder()
                        .medicine(medicine)
                        .batchNumber(request.getBatchNumber())
                        .quantity(request.getQuantity())
                        .expiryDate(sourceStock.getExpiryDate())
                        .purchasePrice(sourceStock.getPurchasePrice())
                        .sellingPrice(sourceStock.getSellingPrice())
                        .mrp(sourceStock.getMrp())
                        .isActive(true)
                        .build();
                backupStockRepository.save(newBackupStock);
            }

        } else if ("COUNTER".equals(request.getToLocation())) {
            CounterStock counterStock = counterStockRepository
                    .findByMedicineIdAndBatchNumberAndIsActiveTrue(request.getMedicineId(), request.getBatchNumber())
                    .orElse(null);

            if (counterStock != null) {
                counterStock.setQuantity(counterStock.getQuantity() + request.getQuantity());
                counterStockRepository.save(counterStock);
            } else {
                // Create new counter stock entry
                BackupStock sourceStock = backupStockRepository
                        .findByMedicineIdAndBatchNumberAndIsActiveTrue(request.getMedicineId(), request.getBatchNumber())
                        .orElseThrow(() -> new RuntimeException("Source stock not found"));

                CounterStock newCounterStock = CounterStock.builder()
                        .medicine(medicine)
                        .batchNumber(request.getBatchNumber())
                        .quantity(request.getQuantity())
                        .expiryDate(sourceStock.getExpiryDate())
                        .purchasePrice(sourceStock.getPurchasePrice())
                        .sellingPrice(sourceStock.getSellingPrice())
                        .mrp(sourceStock.getMrp())
                        .isActive(true)
                        .build();
                counterStockRepository.save(newCounterStock);
            }
        }

        // Record transfer
        StockTransfer transfer = StockTransfer.builder()
                .medicine(medicine)
                .batchNumber(request.getBatchNumber())
                .quantity(request.getQuantity())
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .transferDate(LocalDateTime.now())
                .transferredBy(currentUser)
                .reason(request.getReason())
                .notes(request.getNotes())
                .build();

        return stockTransferRepository.save(transfer);
    }

    public List<CounterStock> getCounterStock(Long medicineId) {
        if (medicineId != null) {
            return counterStockRepository.findByMedicineIdAndIsActiveTrue(medicineId);
        }
        return counterStockRepository.findAll();
    }

    public List<BackupStock> getBackupStock(Long medicineId) {
        if (medicineId != null) {
            return backupStockRepository.findByMedicineIdAndIsActiveTrue(medicineId);
        }
        return backupStockRepository.findAll();
    }

    public List<StockTransfer> getStockTransfers(Long medicineId) {
        if (medicineId != null) {
            return stockTransferRepository.findByMedicineIdOrderByTransferDateDesc(medicineId);
        }
        return stockTransferRepository.findAll();
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
