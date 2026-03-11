package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.pharmacy.dto.PharmacySummaryDto;
import com.hospital.hms.module.pharmacy.dto.StockAlertDto;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.entity.MedicineBatch;
import com.hospital.hms.module.pharmacy.repository.DispensingRepository;
import com.hospital.hms.module.pharmacy.repository.MedicineBatchRepository;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import com.hospital.hms.module.pharmacy.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockAlertService {

    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final DispensingRepository dispensingRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public List<StockAlertDto> getLowStockAlerts() {
        List<StockAlertDto> alerts = new ArrayList<>();
        List<Medicine> allMedicines = medicineRepository.findAll();

        for (Medicine medicine : allMedicines) {
            // Add null checks for nullable fields
            Integer availableQty = medicine.getAvailableQuantity() != null ? medicine.getAvailableQuantity() : 0;
            Integer minStockLevel = medicine.getMinimumStockLevel() != null ? medicine.getMinimumStockLevel() : 0;
            Integer reorderLevel = medicine.getReorderLevel() != null ? medicine.getReorderLevel() : 0;
            
            if (availableQty < minStockLevel) {
                StockAlertDto alert = StockAlertDto.builder()
                        .alertType(availableQty == 0 ? "OUT_OF_STOCK" : "LOW_STOCK")
                        .medicineId(medicine.getId())
                        .medicineName(medicine.getMedicineName())
                        .medicineCode(medicine.getMedicineCode())
                        .currentStock(availableQty)
                        .minimumLevel(minStockLevel)
                        .reorderLevel(reorderLevel)
                        .build();

                alerts.add(alert);
            }
        }

        return alerts;
    }

    public List<StockAlertDto> getExpiryAlerts(Integer daysAhead) {
        List<StockAlertDto> alerts = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(daysAhead);

        List<MedicineBatch> expiringBatches = medicineBatchRepository.findExpiringBatches(today, futureDate);

        for (MedicineBatch batch : expiringBatches) {
            long daysUntilExpiry = ChronoUnit.DAYS.between(today, batch.getExpiryDate());

            StockAlertDto alert = StockAlertDto.builder()
                    .alertType(daysUntilExpiry <= 0 ? "EXPIRED" : "EXPIRING_SOON")
                    .medicineId(batch.getMedicine().getId())
                    .medicineName(batch.getMedicine().getMedicineName())
                    .medicineCode(batch.getMedicine().getMedicineCode())
                    .batchNumber(batch.getBatchNumber())
                    .expiryDate(batch.getExpiryDate())
                    .quantityInBatch(batch.getQuantityAvailable())
                    .daysUntilExpiry((int) daysUntilExpiry)
                    .build();

            alerts.add(alert);
        }

        return alerts;
    }

    public List<StockAlertDto> getAllAlerts() {
        List<StockAlertDto> allAlerts = new ArrayList<>();
        allAlerts.addAll(getLowStockAlerts());
        allAlerts.addAll(getExpiryAlerts(90));  // Next 90 days
        return allAlerts;
    }

    public PharmacySummaryDto getPharmacySummary(LocalDate date) {
        Long totalMedicines = medicineRepository.count();

        List<StockAlertDto> stockAlerts = getLowStockAlerts();
        Long lowStockMedicines = stockAlerts.stream()
                .filter(a -> a.getAlertType().equals("LOW_STOCK"))
                .count();
        Long outOfStockMedicines = stockAlerts.stream()
                .filter(a -> a.getAlertType().equals("OUT_OF_STOCK"))
                .count();

        List<StockAlertDto> expiryAlerts = getExpiryAlerts(90);
        Long expiringSoonCount = expiryAlerts.stream()
                .filter(a -> a.getAlertType().equals("EXPIRING_SOON"))
                .count();
        Long expiredCount = expiryAlerts.stream()
                .filter(a -> a.getAlertType().equals("EXPIRED"))
                .count();

        Long totalDispensings = (long) dispensingRepository.findByDispensingDateBetween(date, date).size();
        java.math.BigDecimal totalRevenue = dispensingRepository.getTotalRevenueByDate(date);

        // ✅ CORRECT
        Long pendingPOs = (long) purchaseOrderRepository.findByStatus("PENDING").size();
        Long approvedPOs = (long) purchaseOrderRepository.findByStatus("APPROVED").size();

        return PharmacySummaryDto.builder()
                .date(date)
                .totalMedicines(totalMedicines)
                .lowStockMedicines(lowStockMedicines)
                .outOfStockMedicines(outOfStockMedicines)
                .expiringSoonCount(expiringSoonCount)
                .expiredCount(expiredCount)
                .totalDispensings(totalDispensings)
                .totalRevenue(totalRevenue)
                .pendingPOs(pendingPOs)
                .approvedPOs(approvedPOs)
                .build();
    }
}