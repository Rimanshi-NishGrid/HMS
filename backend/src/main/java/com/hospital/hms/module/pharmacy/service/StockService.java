package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.MedicineBatchDto;
import com.hospital.hms.module.pharmacy.dto.StockTransactionRequest;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.entity.MedicineBatch;
import com.hospital.hms.module.pharmacy.entity.StockTransaction;
import com.hospital.hms.module.pharmacy.repository.MedicineBatchRepository;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import com.hospital.hms.module.pharmacy.repository.StockTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final StockTransactionRepository stockTransactionRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;

    @Transactional
    public MedicineBatchDto createBatch(Long userId, MedicineBatchDto dto) {
        log.info("Creating medicine batch: {}", dto.getBatchNumber());

        // Validate access
        authorizationService.validateAccess(userId, "CREATE", "PHARMACY");

        // Validate medicine
        Medicine medicine = medicineRepository.findById(dto.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        // Check if batch already exists
        if (medicineBatchRepository.findByBatchNumber(dto.getBatchNumber()).isPresent()) {
            throw new RuntimeException("Batch number already exists");
        }

        MedicineBatch batch = MedicineBatch.builder()
                .medicine(medicine)
                .batchNumber(dto.getBatchNumber())
                .manufacturingDate(dto.getManufacturingDate())
                .expiryDate(dto.getExpiryDate())
                .quantityReceived(dto.getQuantityReceived())
                .quantityAvailable(dto.getQuantityReceived())
                .purchasePrice(dto.getPurchasePrice())
                .sellingPrice(dto.getSellingPrice())
                .supplierName(dto.getSupplierName())
                .isExpired(false)
                .isActive(true)
                .notes(dto.getNotes())
                .build();

        MedicineBatch saved = medicineBatchRepository.save(batch);

        // Update medicine stock
        medicine.setAvailableQuantity(medicine.getAvailableQuantity() + dto.getQuantityReceived());
        medicineRepository.save(medicine);

        log.info("Medicine batch created: {}", saved.getBatchNumber());

        return mapBatchToDto(saved);
    }

    @Transactional
    public void recordStockTransaction(Long userId, StockTransactionRequest request) {
        log.info("Recording stock transaction: {} - {}", request.getTransactionType(),
                request.getTransactionCategory());

        // Validate access
        authorizationService.validateAccess(userId, "CREATE", "PHARMACY");

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        MedicineBatch batch = null;
        if (request.getBatchId() != null) {
            batch = medicineBatchRepository.findById(request.getBatchId())
                    .orElseThrow(() -> new RuntimeException("Batch not found"));
        }

        User performedBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Calculate total amount
        BigDecimal unitPrice = request.getUnitPrice() != null ?
                request.getUnitPrice() : medicine.getUnitPrice();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        // Generate transaction number
        String transactionNumber = generateTransactionNumber();

        // Create transaction
        StockTransaction transaction = StockTransaction.builder()
                .transactionNumber(transactionNumber)
                .medicine(medicine)
                .batch(batch)
                .transactionType(request.getTransactionType())
                .transactionCategory(request.getTransactionCategory())
                .quantity(request.getQuantity())
                .unitPrice(unitPrice)
                .totalAmount(totalAmount)
                .transactionDate(request.getTransactionDate())
                .performedBy(performedBy)
                .referenceType(request.getReferenceType())
                .referenceId(request.getReferenceId())
                .remarks(request.getRemarks())
                .build();

        stockTransactionRepository.save(transaction);

        // Update stock levels
        if (request.getTransactionType().equals("IN")) {
            medicine.setAvailableQuantity(medicine.getAvailableQuantity() + request.getQuantity());
            if (batch != null) {
                batch.setQuantityAvailable(batch.getQuantityAvailable() + request.getQuantity());
            }
        } else if (request.getTransactionType().equals("OUT")) {
            if (medicine.getAvailableQuantity() < request.getQuantity()) {
                throw new RuntimeException("Insufficient stock available");
            }
            medicine.setAvailableQuantity(medicine.getAvailableQuantity() - request.getQuantity());
            if (batch != null) {
                if (batch.getQuantityAvailable() < request.getQuantity()) {
                    throw new RuntimeException("Insufficient stock in batch");
                }
                batch.setQuantityAvailable(batch.getQuantityAvailable() - request.getQuantity());
            }
        }

        medicineRepository.save(medicine);
        if (batch != null) {
            medicineBatchRepository.save(batch);
        }

        log.info("Stock transaction recorded: {}", transactionNumber);
    }

    public List<MedicineBatchDto> getBatchesByMedicine(Long medicineId) {
        return medicineBatchRepository.findByMedicineIdAndIsActiveTrue(medicineId).stream()
                .map(this::mapBatchToDto)
                .collect(Collectors.toList());
    }

    public List<MedicineBatchDto> getExpiringBatches(Integer daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(daysAhead);

        return medicineBatchRepository.findExpiringBatches(today, futureDate).stream()
                .map(this::mapBatchToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markExpiredBatches() {
        LocalDate today = LocalDate.now();
        List<MedicineBatch> expiredBatches = medicineBatchRepository.findExpiredBatches(today);

        for (MedicineBatch batch : expiredBatches) {
            batch.setIsExpired(true);
            batch.setIsActive(false);
            medicineBatchRepository.save(batch);

            // Update medicine stock
            Medicine medicine = batch.getMedicine();
            medicine.setAvailableQuantity(medicine.getAvailableQuantity() - batch.getQuantityAvailable());
            medicineRepository.save(medicine);

            log.info("Batch marked as expired: {}", batch.getBatchNumber());
        }
    }

    private String generateTransactionNumber() {
        Long count = stockTransactionRepository.countAll();
        return String.format("STK-%06d", count + 1);
    }

    private MedicineBatchDto mapBatchToDto(MedicineBatch batch) {
        return MedicineBatchDto.builder()
                .id(batch.getId())
                .medicineId(batch.getMedicine().getId())
                .medicineName(batch.getMedicine().getMedicineName())
                .batchNumber(batch.getBatchNumber())
                .manufacturingDate(batch.getManufacturingDate())
                .expiryDate(batch.getExpiryDate())
                .quantityReceived(batch.getQuantityReceived())
                .quantityAvailable(batch.getQuantityAvailable())
                .purchasePrice(batch.getPurchasePrice())
                .sellingPrice(batch.getSellingPrice())
                .supplierName(batch.getSupplierName())
                .isExpired(batch.getIsExpired())
                .isActive(batch.getIsActive())
                .notes(batch.getNotes())
                .build();
    }
}