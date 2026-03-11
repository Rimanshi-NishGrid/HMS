package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.PurchaseInvoiceRequest;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseInvoiceService {

    private final PurchaseInvoiceRepository purchaseInvoiceRepository;
    private final MedicineRepository medicineRepository;
    private final VendorRepository vendorRepository;
    private final BackupStockRepository backupStockRepository;
    private final UserRepository userRepository;

    @Transactional
    public PurchaseInvoice createPurchase(PurchaseInvoiceRequest request) {
        User currentUser = getCurrentUser();

        // Validate vendor
        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        // Generate invoice number
        String invoiceNumber = generateInvoiceNumber();

        // Create purchase invoice
        PurchaseInvoice invoice = PurchaseInvoice.builder()
                .invoiceNumber(invoiceNumber)
                .vendor(vendor)
                .invoiceDate(request.getInvoiceDate() != null ? request.getInvoiceDate() : LocalDate.now())
                .paymentMode(request.getPaymentMode())
                .paymentStatus(request.getPaymentStatus() != null ? request.getPaymentStatus() : "PENDING")
                .paidAmount(request.getPaidAmount() != null ? request.getPaidAmount() : BigDecimal.ZERO)
                .notes(request.getNotes())
                .createdBy(currentUser)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;

        // Process each item
        for (var itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found: " + itemReq.getMedicineId()));

            // Calculate amounts
            BigDecimal itemTotal = itemReq.getPurchasePrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            
            // Item discount
            BigDecimal discountPercent = itemReq.getDiscountPercent() != null ? itemReq.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal discountAmount = itemTotal.multiply(discountPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            
            BigDecimal itemAfterDiscount = itemTotal.subtract(discountAmount);
            
            // GST calculation
            BigDecimal gstPercent = itemReq.getGstPercent() != null ? itemReq.getGstPercent() : BigDecimal.ZERO;
            BigDecimal gstAmount = itemAfterDiscount.multiply(gstPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            
            BigDecimal itemTotalAmount = itemAfterDiscount.add(gstAmount);

            // Create purchase invoice item
            PurchaseInvoiceItem invoiceItem = PurchaseInvoiceItem.builder()
                    .purchaseInvoice(invoice)
                    .medicine(medicine)
                    .batchNumber(itemReq.getBatchNumber())
                    .quantity(itemReq.getQuantity())
                    .purchasePrice(itemReq.getPurchasePrice())
                    .mrp(itemReq.getMrp())
                    .expiryDate(itemReq.getExpiryDate())
                    .discountPercent(discountPercent)
                    .discountAmount(discountAmount)
                    .gstPercent(gstPercent)
                    .gstAmount(gstAmount)
                    .totalAmount(itemTotalAmount)
                    .build();

            invoice.getItems().add(invoiceItem);
            totalAmount = totalAmount.add(itemTotal);
            totalDiscount = totalDiscount.add(discountAmount);
            totalGst = totalGst.add(gstAmount);

            // Add stock to backup_stock
            addToBackupStock(medicine, itemReq);
        }

        BigDecimal netAmount = totalAmount.subtract(totalDiscount).add(totalGst);
        BigDecimal balanceAmount = netAmount.subtract(invoice.getPaidAmount());

        invoice.setTotalAmount(totalAmount);
        invoice.setDiscountAmount(totalDiscount);
        invoice.setGstAmount(totalGst);
        invoice.setNetAmount(netAmount);
        invoice.setBalanceAmount(balanceAmount);

        // Save invoice
        return purchaseInvoiceRepository.save(invoice);
    }

    private void addToBackupStock(Medicine medicine, PurchaseInvoiceRequest.PurchaseInvoiceItemRequest itemReq) {
        BackupStock backupStock = BackupStock.builder()
                .medicine(medicine)
                .batchNumber(itemReq.getBatchNumber())
                .quantity(itemReq.getQuantity())
                .purchasePrice(itemReq.getPurchasePrice())
                .mrp(itemReq.getMrp())
                .expiryDate(itemReq.getExpiryDate())
                .isActive(true)
                .build();
        
        backupStockRepository.save(backupStock);
    }

    public List<PurchaseInvoice> getAllPurchases() {
        return purchaseInvoiceRepository.findAll();
    }

    public PurchaseInvoice getPurchaseById(Long id) {
        return purchaseInvoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase invoice not found"));
    }

    public List<PurchaseInvoice> getPurchasesByVendor(Long vendorId) {
        return purchaseInvoiceRepository.findByVendorIdOrderByInvoiceDateDesc(vendorId);
    }

    public List<PurchaseInvoice> getPurchasesByDateRange(LocalDate startDate, LocalDate endDate) {
        return purchaseInvoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(startDate, endDate);
    }

    public List<PurchaseInvoice> getPurchasesByPaymentStatus(String paymentStatus) {
        return purchaseInvoiceRepository.findByPaymentStatusOrderByInvoiceDateDesc(paymentStatus);
    }

    private String generateInvoiceNumber() {
        String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = purchaseInvoiceRepository.count() + 1;
        return "INV-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
