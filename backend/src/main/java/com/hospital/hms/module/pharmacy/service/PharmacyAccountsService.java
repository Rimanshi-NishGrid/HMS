package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.pharmacy.dto.ProfitLossResponse;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PharmacyAccountsService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final PurchaseInvoiceRepository purchaseInvoiceRepository;
    private final PharmacyExpenseRepository expenseRepository;
    private final PharmacyIncomeRepository incomeRepository;

    public ProfitLossResponse getProfitLossReport(LocalDate startDate, LocalDate endDate) {
        // Get sales income
        BigDecimal salesIncome = getSalesIncome(startDate, endDate);
        
        // Get other income
        BigDecimal otherIncome = incomeRepository.getTotalIncomeByDateRange(startDate, endDate);
        if (otherIncome == null) otherIncome = BigDecimal.ZERO;
        
        BigDecimal totalIncome = salesIncome.add(otherIncome);
        
        // Get purchase expense
        BigDecimal purchaseExpense = getPurchaseExpense(startDate, endDate);
        
        // Get operating expenses
        BigDecimal operatingExpense = expenseRepository.getTotalExpenseByDateRange(startDate, endDate);
        if (operatingExpense == null) operatingExpense = BigDecimal.ZERO;
        
        BigDecimal totalExpense = purchaseExpense.add(operatingExpense);
        
        // Calculate profit
        BigDecimal grossProfit = salesIncome.subtract(purchaseExpense);
        BigDecimal netProfit = totalIncome.subtract(totalExpense);
        
        // Calculate profit margin
        BigDecimal profitMargin = BigDecimal.ZERO;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            profitMargin = netProfit.divide(totalIncome, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        
        // Get category breakdowns
        Map<String, BigDecimal> incomeByCategory = getIncomeByCategoryMap(startDate, endDate);
        Map<String, BigDecimal> expenseByCategory = getExpenseByCategoryMap(startDate, endDate);
        
        // Get daily breakdown
        List<ProfitLossResponse.DailyProfitLoss> dailyBreakdown = getDailyBreakdown(startDate, endDate);
        
        return ProfitLossResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalSalesIncome(salesIncome)
                .totalOtherIncome(otherIncome)
                .totalIncome(totalIncome)
                .totalPurchaseExpense(purchaseExpense)
                .totalOperatingExpense(operatingExpense)
                .totalExpense(totalExpense)
                .grossProfit(grossProfit)
                .netProfit(netProfit)
                .profitMargin(profitMargin)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .dailyBreakdown(dailyBreakdown)
                .build();
    }

    private BigDecimal getSalesIncome(LocalDate startDate, LocalDate endDate) {
        BigDecimal result = salesInvoiceRepository.getTotalSalesByDateRange(startDate, endDate);
        return result != null ? result : BigDecimal.ZERO;
    }

    private BigDecimal getPurchaseExpense(LocalDate startDate, LocalDate endDate) {
        BigDecimal result = purchaseInvoiceRepository.getTotalPurchaseByDateRange(startDate, endDate);
        return result != null ? result : BigDecimal.ZERO;
    }

    private Map<String, BigDecimal> getIncomeByCategoryMap(LocalDate startDate, LocalDate endDate) {
        Map<String, BigDecimal> categoryMap = new HashMap<>();
        
        // Add sales as a category
        BigDecimal salesIncome = getSalesIncome(startDate, endDate);
        if (salesIncome.compareTo(BigDecimal.ZERO) > 0) {
            categoryMap.put("SALES", salesIncome);
        }
        
        // Add other income categories
        List<Object[]> results = incomeRepository.getIncomeByCategoryAndDateRange(startDate, endDate);
        for (Object[] result : results) {
            String category = (String) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            categoryMap.put(category, amount);
        }
        
        return categoryMap;
    }

    private Map<String, BigDecimal> getExpenseByCategoryMap(LocalDate startDate, LocalDate endDate) {
        Map<String, BigDecimal> categoryMap = new HashMap<>();
        
        // Add purchase as a category
        BigDecimal purchaseExpense = getPurchaseExpense(startDate, endDate);
        if (purchaseExpense.compareTo(BigDecimal.ZERO) > 0) {
            categoryMap.put("PURCHASE", purchaseExpense);
        }
        
        // Add other expense categories
        List<Object[]> results = expenseRepository.getExpenseByCategoryAndDateRange(startDate, endDate);
        for (Object[] result : results) {
            String category = (String) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            categoryMap.put(category, amount);
        }
        
        return categoryMap;
    }

    private List<ProfitLossResponse.DailyProfitLoss> getDailyBreakdown(LocalDate startDate, LocalDate endDate) {
        List<ProfitLossResponse.DailyProfitLoss> dailyList = new ArrayList<>();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            BigDecimal dailyIncome = getDailyIncome(currentDate);
            BigDecimal dailyExpense = getDailyExpense(currentDate);
            BigDecimal dailyProfit = dailyIncome.subtract(dailyExpense);
            
            dailyList.add(ProfitLossResponse.DailyProfitLoss.builder()
                    .date(currentDate)
                    .income(dailyIncome)
                    .expense(dailyExpense)
                    .profit(dailyProfit)
                    .build());
            
            currentDate = currentDate.plusDays(1);
        }
        
        return dailyList;
    }

    private BigDecimal getDailyIncome(LocalDate date) {
        BigDecimal salesIncome = getSalesIncome(date, date);
        BigDecimal otherIncome = incomeRepository.getTotalIncomeByDate(date);
        if (otherIncome == null) otherIncome = BigDecimal.ZERO;
        return salesIncome.add(otherIncome);
    }

    private BigDecimal getDailyExpense(LocalDate date) {
        BigDecimal purchaseExpense = getPurchaseExpense(date, date);
        BigDecimal operatingExpense = expenseRepository.getTotalExpenseByDate(date);
        if (operatingExpense == null) operatingExpense = BigDecimal.ZERO;
        return purchaseExpense.add(operatingExpense);
    }

    public Map<String, BigDecimal> getCashBook(LocalDate startDate, LocalDate endDate) {
        Map<String, BigDecimal> cashBook = new LinkedHashMap<>();
        
        // Cash income from sales
        BigDecimal cashSales = getCashSales(startDate, endDate);
        cashBook.put("Cash Sales", cashSales);
        
        // Cash income from other sources
        BigDecimal cashIncome = getCashIncome(startDate, endDate);
        cashBook.put("Other Cash Income", cashIncome);
        
        BigDecimal totalCashIn = cashSales.add(cashIncome);
        cashBook.put("Total Cash In", totalCashIn);
        
        // Cash expenses
        BigDecimal cashExpenses = getCashExpenses(startDate, endDate);
        cashBook.put("Cash Expenses", cashExpenses);
        
        // Cash purchases
        BigDecimal cashPurchases = getCashPurchases(startDate, endDate);
        cashBook.put("Cash Purchases", cashPurchases);
        
        BigDecimal totalCashOut = cashExpenses.add(cashPurchases);
        cashBook.put("Total Cash Out", totalCashOut);
        
        // Net cash
        BigDecimal netCash = totalCashIn.subtract(totalCashOut);
        cashBook.put("Net Cash", netCash);
        
        return cashBook;
    }

    private BigDecimal getCashSales(LocalDate startDate, LocalDate endDate) {
        // Implementation would query sales with payment_mode = 'CASH'
        return BigDecimal.ZERO; // Placeholder
    }

    private BigDecimal getCashIncome(LocalDate startDate, LocalDate endDate) {
        // Query income with payment_mode = 'CASH'
        return BigDecimal.ZERO; // Placeholder
    }

    private BigDecimal getCashExpenses(LocalDate startDate, LocalDate endDate) {
        // Query expenses with payment_mode = 'CASH'
        return BigDecimal.ZERO; // Placeholder
    }

    private BigDecimal getCashPurchases(LocalDate startDate, LocalDate endDate) {
        // Query purchases with payment_mode = 'CASH'
        return BigDecimal.ZERO; // Placeholder
    }
}
