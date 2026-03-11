package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.pharmacy.dto.PharmacyDashboardResponse;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacyDashboardService {

    private final PharmacySaleRepository pharmacySaleRepository;
    private final VendorBillingRepository vendorBillingRepository;
    private final MedicineRepository medicineRepository;
    private final CounterStockRepository counterStockRepository;
    private final BackupStockRepository backupStockRepository;

    public PharmacyDashboardResponse getDashboardMetrics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        LocalDate today = LocalDate.now();
        LocalDate expiryThreshold = today.plusDays(90); // 90 days ahead

        // Today's sales
        List<PharmacySale> todaySales = pharmacySaleRepository.findBySaleDateBetween(startOfDay, endOfDay);
        BigDecimal todaySalesAmount = todaySales.stream()
                .map(PharmacySale::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Today's credit sales (paid only)
        BigDecimal todayCreditSales = todaySales.stream()
                .filter(sale -> "PAID".equals(sale.getStatus()))
                .map(PharmacySale::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Today's purchases (vendor billings)
        List<VendorBilling> todayPurchases = vendorBillingRepository.findByBillDateBetween(today, today);
        BigDecimal todayPurchasesAmount = todayPurchases.stream()
                .map(VendorBilling::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Total stock (counter + backup)
        Long counterStock = counterStockRepository.findAll().stream()
                .mapToLong(CounterStock::getQuantity)
                .sum();
        Long backupStock = backupStockRepository.findAll().stream()
                .mapToLong(BackupStock::getQuantity)
                .sum();
        Long totalStock = counterStock + backupStock;

        // Low stock alerts (medicines with quantity < 10)
        Long lowStockAlerts = medicineRepository.findAll().stream()
                .filter(med -> med.getAvailableQuantity() != null && med.getAvailableQuantity() < 10)
                .count();

        // Expiry alerts (medicines expiring in next 90 days)
        Long expiryAlerts = counterStockRepository.findAll().stream()
                .filter(stock -> stock.getExpiryDate() != null && 
                        stock.getExpiryDate().isAfter(today) && 
                        stock.getExpiryDate().isBefore(expiryThreshold))
                .count();
        
        expiryAlerts += backupStockRepository.findAll().stream()
                .filter(stock -> stock.getExpiryDate() != null && 
                        stock.getExpiryDate().isAfter(today) && 
                        stock.getExpiryDate().isBefore(expiryThreshold))
                .count();

        // Total profit (from all medicines with profit field)
        BigDecimal totalProfit = medicineRepository.findAll().stream()
                .filter(med -> med.getProfit() != null && med.getAvailableQuantity() != null)
                .map(med -> med.getProfit().multiply(BigDecimal.valueOf(med.getAvailableQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Total medicines count
        Long totalMedicines = medicineRepository.count();

        return PharmacyDashboardResponse.builder()
                .todaySales(todaySalesAmount)
                .todayPurchases(todayPurchasesAmount)
                .totalStock(totalStock)
                .lowStockAlerts(lowStockAlerts)
                .expiryAlerts(expiryAlerts)
                .totalProfit(totalProfit)
                .todayCreditSales(todayCreditSales)
                .totalMedicines(totalMedicines)
                .todaySalesCount((long) todaySales.size())
                .todayPurchasesCount((long) todayPurchases.size())
                .build();
    }
}
