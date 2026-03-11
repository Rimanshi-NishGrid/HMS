package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.pharmacy.dto.PharmacyAnalyticsResponse;
import com.hospital.hms.module.pharmacy.dto.PharmacyDashboardResponse;
import com.hospital.hms.module.pharmacy.entity.PharmacySale;
import com.hospital.hms.module.pharmacy.entity.PharmacySaleItem;
import com.hospital.hms.module.pharmacy.repository.PharmacySaleItemRepository;
import com.hospital.hms.module.pharmacy.repository.PharmacySaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PharmacyAnalyticsService {

    private final PharmacySaleRepository pharmacySaleRepository;
    private final PharmacySaleItemRepository pharmacySaleItemRepository;

    public PharmacyAnalyticsResponse getAnalytics(LocalDateTime startDate, LocalDateTime endDate) {
        List<PharmacySale> sales = pharmacySaleRepository.findBySaleDateBetween(startDate, endDate);
        List<PharmacySaleItem> saleItems = pharmacySaleItemRepository.findBySaleDateBetween(startDate, endDate);

        // Calculate totals
        Long totalSales = (long) sales.size();
        BigDecimal totalRevenue = sales.stream()
                .map(PharmacySale::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate profit/loss
        BigDecimal totalProfit = BigDecimal.ZERO;
        BigDecimal totalLoss = BigDecimal.ZERO;

        for (PharmacySaleItem item : saleItems) {
            BigDecimal sellingPrice = item.getTotalAmount();
            BigDecimal costPrice = item.getMedicine().getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal profit = sellingPrice.subtract(costPrice);

            if (profit.compareTo(BigDecimal.ZERO) > 0) {
                totalProfit = totalProfit.add(profit);
            } else {
                totalLoss = totalLoss.add(profit.abs());
            }
        }

        // Top selling medicines
        Map<Long, PharmacyAnalyticsResponse.MedicineAnalytics> medicineMap = new HashMap<>();
        for (PharmacySaleItem item : saleItems) {
            Long medicineId = item.getMedicine().getId();
            medicineMap.putIfAbsent(medicineId, PharmacyAnalyticsResponse.MedicineAnalytics.builder()
                    .medicineId(medicineId)
                    .medicineName(item.getMedicine().getMedicineName())
                    .quantitySold(0L)
                    .revenue(BigDecimal.ZERO)
                    .profit(BigDecimal.ZERO)
                    .build());

            PharmacyAnalyticsResponse.MedicineAnalytics analytics = medicineMap.get(medicineId);
            analytics.setQuantitySold(analytics.getQuantitySold() + item.getQuantity());
            analytics.setRevenue(analytics.getRevenue().add(item.getTotalAmount()));

            BigDecimal itemProfit = item.getTotalAmount().subtract(
                    item.getMedicine().getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
            analytics.setProfit(analytics.getProfit().add(itemProfit));
        }

        List<PharmacyAnalyticsResponse.MedicineAnalytics> topSelling = medicineMap.values().stream()
                .sorted(Comparator.comparing(PharmacyAnalyticsResponse.MedicineAnalytics::getQuantitySold).reversed())
                .limit(10)
                .collect(Collectors.toList());

        List<PharmacyAnalyticsResponse.MedicineAnalytics> leastSelling = medicineMap.values().stream()
                .sorted(Comparator.comparing(PharmacyAnalyticsResponse.MedicineAnalytics::getQuantitySold))
                .limit(10)
                .collect(Collectors.toList());

        // Daily sales records
        Map<LocalDate, PharmacyAnalyticsResponse.DailySalesRecord> dailyMap = new HashMap<>();
        for (PharmacySale sale : sales) {
            LocalDate date = sale.getSaleDate().toLocalDate();
            dailyMap.putIfAbsent(date, PharmacyAnalyticsResponse.DailySalesRecord.builder()
                    .date(date.toString())
                    .salesCount(0L)
                    .revenue(BigDecimal.ZERO)
                    .profit(BigDecimal.ZERO)
                    .build());

            PharmacyAnalyticsResponse.DailySalesRecord record = dailyMap.get(date);
            record.setSalesCount(record.getSalesCount() + 1);
            record.setRevenue(record.getRevenue().add(sale.getNetAmount()));
        }

        List<PharmacyAnalyticsResponse.DailySalesRecord> dailySalesRecords = new ArrayList<>(dailyMap.values());
        dailySalesRecords.sort(Comparator.comparing(PharmacyAnalyticsResponse.DailySalesRecord::getDate));

        return PharmacyAnalyticsResponse.builder()
                .totalSales(totalSales)
                .totalRevenue(totalRevenue)
                .totalProfit(totalProfit)
                .totalLoss(totalLoss)
                .topSellingMedicines(topSelling)
                .leastSellingMedicines(leastSelling)
                .dailySalesRecords(dailySalesRecords)
                .build();
    }

    public PharmacyAnalyticsResponse getDailyAnalytics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        return getAnalytics(startOfDay, endOfDay);
    }

    public PharmacyAnalyticsResponse getMonthlyAnalytics() {
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).atTime(23, 59, 59);
        return getAnalytics(startOfMonth, endOfMonth);
    }


    public PharmacyDashboardResponse getDashboardMetrics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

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

        // Calculate total profit from today's sales
        List<PharmacySaleItem> todaySaleItems = pharmacySaleItemRepository.findBySaleDateBetween(startOfDay, endOfDay);
        BigDecimal todayProfit = BigDecimal.ZERO;
        for (PharmacySaleItem item : todaySaleItems) {
            if (item.getMedicine().getPurchasePrice() != null && item.getMedicine().getSellPrice() != null) {
                BigDecimal itemProfit = item.getMedicine().getSellPrice()
                        .subtract(item.getMedicine().getPurchasePrice())
                        .multiply(BigDecimal.valueOf(item.getQuantity()));
                todayProfit = todayProfit.add(itemProfit);
            }
        }

        return PharmacyDashboardResponse.builder()
                .todaySales(todaySalesAmount)
                .todayPurchases(BigDecimal.ZERO) // Will be calculated from vendor billings
                .totalStock(0L) // Will be calculated from stock
                .lowStockAlerts(0L) // Will be calculated from alerts
                .expiryAlerts(0L) // Will be calculated from alerts
                .totalProfit(todayProfit)
                .todayCreditSales(todayCreditSales)
                .totalMedicines(0L)
                .todaySalesCount((long) todaySales.size())
                .todayPurchasesCount(0L)
                .build();
    }

}
