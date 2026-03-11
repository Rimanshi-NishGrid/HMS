package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.pharmacy.dto.*;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PharmacyReportsService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final PurchaseInvoiceRepository purchaseInvoiceRepository;
    private final MedicineRepository medicineRepository;
    private final CounterStockRepository counterStockRepository;
    private final BackupStockRepository backupStockRepository;

    public SalesReportResponse getSalesReport(LocalDate startDate, LocalDate endDate) {
        // Get all sales in date range
        List<SalesInvoice> sales = salesInvoiceRepository.findByBillDateBetweenOrderByBillDateDesc(
                startDate.atStartOfDay(), endDate.atTime(23, 59, 59));

        Integer totalBills = sales.size();
        BigDecimal totalAmount = sales.stream()
                .map(SalesInvoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDiscount = sales.stream()
                .map(SalesInvoice::getDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGst = sales.stream()
                .map(SalesInvoice::getGstAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netAmount = sales.stream()
                .map(SalesInvoice::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Daily sales breakdown
        Map<LocalDate, List<SalesInvoice>> salesByDate = sales.stream()
                .collect(Collectors.groupingBy(s -> s.getBillDate().toLocalDate()));

        List<SalesReportResponse.DailySales> dailySales = salesByDate.entrySet().stream()
                .map(entry -> SalesReportResponse.DailySales.builder()
                        .date(entry.getKey())
                        .billCount(entry.getValue().size())
                        .amount(entry.getValue().stream()
                                .map(SalesInvoice::getNetAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .build())
                .sorted(Comparator.comparing(SalesReportResponse.DailySales::getDate))
                .collect(Collectors.toList());

        // Top medicines (placeholder - would need to query items)
        List<SalesReportResponse.TopMedicine> topMedicines = new ArrayList<>();

        return SalesReportResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalBills(totalBills)
                .totalAmount(totalAmount)
                .totalDiscount(totalDiscount)
                .totalGst(totalGst)
                .netAmount(netAmount)
                .dailySales(dailySales)
                .topMedicines(topMedicines)
                .build();
    }

    public ProfitLossResponse.DailyProfitLoss getPurchaseReport(LocalDate startDate, LocalDate endDate) {
        // Get all purchases in date range
        List<PurchaseInvoice> purchases = purchaseInvoiceRepository
                .findByInvoiceDateBetweenOrderByInvoiceDateDesc(startDate, endDate);

        // Similar structure to sales report
        // Implementation would be similar to getSalesReport
        return null; // Placeholder
    }

    public StockReportResponse getStockReport() {
        List<Medicine> medicines = medicineRepository.findAll();
        
        List<StockReportResponse.StockItem> stockItems = new ArrayList<>();
        int lowStockCount = 0;
        int outOfStockCount = 0;
        BigDecimal totalStockValue = BigDecimal.ZERO;

        for (Medicine medicine : medicines) {
            // Get counter stock
            List<CounterStock> counterStocks = counterStockRepository
                    .findByMedicineIdAndIsActiveTrue(medicine.getId());
            int counterQty = counterStocks.stream()
                    .mapToInt(CounterStock::getQuantity)
                    .sum();

            // Get backup stock
            List<BackupStock> backupStocks = backupStockRepository
                    .findByMedicineIdAndIsActiveTrue(medicine.getId());
            int backupQty = backupStocks.stream()
                    .mapToInt(BackupStock::getQuantity)
                    .sum();

            int totalStock = counterQty + backupQty;
            BigDecimal stockValue = medicine.getPurchasePrice()
                    .multiply(BigDecimal.valueOf(totalStock));
            totalStockValue = totalStockValue.add(stockValue);

            String status = "IN_STOCK";
            if (totalStock == 0) {
                status = "OUT_OF_STOCK";
                outOfStockCount++;
            } else if (totalStock <= medicine.getReorderLevel()) {
                status = "LOW_STOCK";
                lowStockCount++;
            }

            stockItems.add(StockReportResponse.StockItem.builder()
                    .medicineId(medicine.getId())
                    .medicineCode(medicine.getMedicineCode())
                    .medicineName(medicine.getMedicineName())
                    .category(medicine.getCategory())
                    .counterStock(counterQty)
                    .backupStock(backupQty)
                    .totalStock(totalStock)
                    .reorderLevel(medicine.getReorderLevel())
                    .purchasePrice(medicine.getPurchasePrice())
                    .sellPrice(medicine.getSellPrice())
                    .stockValue(stockValue)
                    .status(status)
                    .build());
        }

        return StockReportResponse.builder()
                .totalMedicines(medicines.size())
                .lowStockCount(lowStockCount)
                .outOfStockCount(outOfStockCount)
                .totalStockValue(totalStockValue)
                .stockItems(stockItems)
                .build();
    }

    public ExpiryReportResponse getExpiryReport() {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusMonths(6);

        List<ExpiryReportResponse.ExpiryItem> expiryItems = new ArrayList<>();
        int expiredCount = 0;
        int criticalCount = 0;
        int warningCount = 0;
        BigDecimal expiredValue = BigDecimal.ZERO;

        // Check counter stock
        List<CounterStock> counterStocks = counterStockRepository.findAll();
        for (CounterStock stock : counterStocks) {
            if (stock.getExpiryDate() != null && !stock.getExpiryDate().isAfter(futureDate)) {
                ExpiryReportResponse.ExpiryItem item = createExpiryItem(
                        stock.getMedicine(), stock.getBatchNumber(), stock.getExpiryDate(),
                        stock.getQuantity(), "COUNTER", today);
                expiryItems.add(item);

                if ("EXPIRED".equals(item.getStatus())) {
                    expiredCount++;
                    expiredValue = expiredValue.add(item.getValue());
                } else if ("CRITICAL".equals(item.getStatus())) {
                    criticalCount++;
                } else if ("WARNING".equals(item.getStatus())) {
                    warningCount++;
                }
            }
        }

        // Check backup stock
        List<BackupStock> backupStocks = backupStockRepository.findAll();
        for (BackupStock stock : backupStocks) {
            if (stock.getExpiryDate() != null && !stock.getExpiryDate().isAfter(futureDate)) {
                ExpiryReportResponse.ExpiryItem item = createExpiryItem(
                        stock.getMedicine(), stock.getBatchNumber(), stock.getExpiryDate(),
                        stock.getQuantity(), "BACKUP", today);
                expiryItems.add(item);

                if ("EXPIRED".equals(item.getStatus())) {
                    expiredCount++;
                    expiredValue = expiredValue.add(item.getValue());
                } else if ("CRITICAL".equals(item.getStatus())) {
                    criticalCount++;
                } else if ("WARNING".equals(item.getStatus())) {
                    warningCount++;
                }
            }
        }

        // Sort by days to expiry
        expiryItems.sort(Comparator.comparing(ExpiryReportResponse.ExpiryItem::getDaysToExpiry));

        return ExpiryReportResponse.builder()
                .expiredCount(expiredCount)
                .criticalCount(criticalCount)
                .warningCount(warningCount)
                .expiredValue(expiredValue)
                .expiryItems(expiryItems)
                .build();
    }

    private ExpiryReportResponse.ExpiryItem createExpiryItem(
            Medicine medicine, String batchNumber, LocalDate expiryDate,
            Integer quantity, String location, LocalDate today) {

        long daysToExpiry = ChronoUnit.DAYS.between(today, expiryDate);
        String status;
        if (daysToExpiry < 0) {
            status = "EXPIRED";
        } else if (daysToExpiry <= 30) {
            status = "CRITICAL";
        } else if (daysToExpiry <= 90) {
            status = "WARNING";
        } else {
            status = "NORMAL";
        }

        BigDecimal value = medicine.getPurchasePrice().multiply(BigDecimal.valueOf(quantity));

        return ExpiryReportResponse.ExpiryItem.builder()
                .medicineId(medicine.getId())
                .medicineName(medicine.getMedicineName())
                .medicineCode(medicine.getMedicineCode())
                .batchNumber(batchNumber)
                .expiryDate(expiryDate)
                .quantity(quantity)
                .location(location)
                .daysToExpiry((int) daysToExpiry)
                .status(status)
                .value(value)
                .build();
    }
}
