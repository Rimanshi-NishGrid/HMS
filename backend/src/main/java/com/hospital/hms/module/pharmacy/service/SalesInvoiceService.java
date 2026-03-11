package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.SalesInvoiceRequest;
import com.hospital.hms.module.pharmacy.dto.SalesInvoiceResponse;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesInvoiceService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final MedicineRepository medicineRepository;
    private final CounterStockRepository counterStockRepository;
    private final UserRepository userRepository;

    @Transactional
    public SalesInvoiceResponse createSalesInvoice(SalesInvoiceRequest request) {
        User currentUser = getCurrentUser();

        // Generate bill number
        String billNumber = generateBillNumber();

        // Create sales invoice
        SalesInvoice invoice = SalesInvoice.builder()
                .billNumber(billNumber)
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .billDate(LocalDateTime.now())
                .discountPercent(request.getDiscountPercent() != null ? request.getDiscountPercent() : BigDecimal.ZERO)
                .paymentMode(request.getPaymentMode())
                .paymentStatus(request.getPaymentStatus() != null ? request.getPaymentStatus() : "PAID")
                .paidAmount(request.getPaidAmount() != null ? request.getPaidAmount() : BigDecimal.ZERO)
                .createdBy(currentUser)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;

        // Process each item
        for (var itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found: " + itemReq.getMedicineId()));

            // Check stock availability
            List<CounterStock> stocks = counterStockRepository.findByMedicineIdAndIsActiveTrue(medicine.getId());
            int availableStock = stocks.stream().mapToInt(CounterStock::getQuantity).sum();
            
            if (availableStock < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for medicine: " + medicine.getMedicineName());
            }

            // Calculate amounts
            BigDecimal sellingPrice = itemReq.getSellingPrice() != null ? itemReq.getSellingPrice() : medicine.getSellPrice();
            BigDecimal itemTotal = sellingPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            
            // Item discount
            BigDecimal itemDiscountPercent = itemReq.getDiscountPercent() != null ? itemReq.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal itemDiscountAmount = itemTotal.multiply(itemDiscountPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            
            BigDecimal itemAfterDiscount = itemTotal.subtract(itemDiscountAmount);
            
            // GST calculation
            BigDecimal gstPercent = itemReq.getGstPercent() != null ? itemReq.getGstPercent() : medicine.getGstPercentage();
            if (gstPercent == null) gstPercent = BigDecimal.ZERO;
            
            BigDecimal itemGst = itemAfterDiscount.multiply(gstPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal itemTotalAmount = itemAfterDiscount.add(itemGst);

            // Create invoice item
            SalesInvoiceItem invoiceItem = SalesInvoiceItem.builder()
                    .salesInvoice(invoice)
                    .medicine(medicine)
                    .batchNumber(itemReq.getBatchNumber())
                    .barcode(itemReq.getBarcode())
                    .quantity(itemReq.getQuantity())
                    .mrp(itemReq.getMrp() != null ? itemReq.getMrp() : medicine.getMrp())
                    .sellingPrice(sellingPrice)
                    .discountPercent(itemDiscountPercent)
                    .discountAmount(itemDiscountAmount)
                    .gstPercent(gstPercent)
                    .gstAmount(itemGst)
                    .totalAmount(itemTotalAmount)
                    .build();

            invoice.getItems().add(invoiceItem);
            totalAmount = totalAmount.add(itemTotal);
            totalGst = totalGst.add(itemGst);

            // Deduct stock
            deductStock(medicine.getId(), itemReq.getQuantity(), itemReq.getBatchNumber());
        }

        // Apply bill-level discount
        BigDecimal billDiscountAmount = totalAmount.multiply(invoice.getDiscountPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        BigDecimal netAmount = totalAmount.subtract(billDiscountAmount).add(totalGst);

        invoice.setTotalAmount(totalAmount);
        invoice.setDiscountAmount(billDiscountAmount);
        invoice.setGstAmount(totalGst);
        invoice.setNetAmount(netAmount);
        invoice.setBalanceAmount(netAmount.subtract(invoice.getPaidAmount()));

        // Save invoice
        SalesInvoice savedInvoice = salesInvoiceRepository.save(invoice);

        return mapToResponse(savedInvoice);
    }

    private void deductStock(Long medicineId, Integer quantity, String batchNumber) {
        List<CounterStock> stocks;
        
        if (batchNumber != null && !batchNumber.isEmpty()) {
            Optional<CounterStock> stockOpt = counterStockRepository.findByMedicineIdAndBatchNumberAndIsActiveTrue(medicineId, batchNumber);
            stocks = stockOpt.map(List::of).orElse(List.of());
        } else {
            stocks = counterStockRepository.findByMedicineIdAndIsActiveTrue(medicineId);
        }

        if (stocks.isEmpty()) {
            throw new RuntimeException("No stock available for medicine ID: " + medicineId);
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
            throw new RuntimeException("Insufficient stock to fulfill order");
        }
    }

    public List<SalesInvoiceResponse> getAllSalesInvoices() {
        return salesInvoiceRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SalesInvoiceResponse getSalesInvoiceById(Long id) {
        SalesInvoice invoice = salesInvoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sales invoice not found"));
        return mapToResponse(invoice);
    }

    public SalesInvoiceResponse getSalesInvoiceByBillNumber(String billNumber) {
        SalesInvoice invoice = salesInvoiceRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new RuntimeException("Sales invoice not found"));
        return mapToResponse(invoice);
    }

    public List<SalesInvoiceResponse> getTodaySales() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return salesInvoiceRepository.findTodaySales(startOfDay).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<SalesInvoiceResponse> getSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return salesInvoiceRepository.findByBillDateBetweenOrderByBillDateDesc(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private SalesInvoiceResponse mapToResponse(SalesInvoice invoice) {
        List<SalesInvoiceResponse.SalesInvoiceItemResponse> itemResponses = invoice.getItems().stream()
                .map(item -> SalesInvoiceResponse.SalesInvoiceItemResponse.builder()
                        .id(item.getId())
                        .medicineId(item.getMedicine().getId())
                        .medicineName(item.getMedicine().getMedicineName())
                        .batchNumber(item.getBatchNumber())
                        .barcode(item.getBarcode())
                        .quantity(item.getQuantity())
                        .mrp(item.getMrp())
                        .sellingPrice(item.getSellingPrice())
                        .discountPercent(item.getDiscountPercent())
                        .discountAmount(item.getDiscountAmount())
                        .gstPercent(item.getGstPercent())
                        .gstAmount(item.getGstAmount())
                        .totalAmount(item.getTotalAmount())
                        .build())
                .collect(Collectors.toList());

        return SalesInvoiceResponse.builder()
                .id(invoice.getId())
                .billNumber(invoice.getBillNumber())
                .customerName(invoice.getCustomerName())
                .customerPhone(invoice.getCustomerPhone())
                .patientId(invoice.getPatient() != null ? invoice.getPatient().getId() : null)
                .billDate(invoice.getBillDate())
                .totalAmount(invoice.getTotalAmount())
                .discountPercent(invoice.getDiscountPercent())
                .discountAmount(invoice.getDiscountAmount())
                .gstAmount(invoice.getGstAmount())
                .netAmount(invoice.getNetAmount())
                .paymentStatus(invoice.getPaymentStatus())
                .paymentMode(invoice.getPaymentMode())
                .paidAmount(invoice.getPaidAmount())
                .balanceAmount(invoice.getBalanceAmount())
                .createdByName(invoice.getCreatedBy() != null ? invoice.getCreatedBy().getUsername() : null)
                .items(itemResponses)
                .build();
    }

    private String generateBillNumber() {
        String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = salesInvoiceRepository.count() + 1;
        return "BILL-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
