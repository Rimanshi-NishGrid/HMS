package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.VendorBillingItemRequest;
import com.hospital.hms.module.pharmacy.dto.VendorBillingRequest;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorBillingService {

    private final VendorBillingRepository vendorBillingRepository;
    private final VendorRepository vendorRepository;
    private final MedicineRepository medicineRepository;
    private final BackupStockRepository backupStockRepository;
    private final UserRepository userRepository;

    @Transactional
    public VendorBilling createVendorBilling(VendorBillingRequest request) {
        User currentUser = getCurrentUser();

        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        VendorBilling billing = VendorBilling.builder()
                .billNumber(generateBillNumber())
                .vendor(vendor)
                .billDate(request.getBillDate())
                .dueDate(request.getDueDate())
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .taxAmount(request.getTaxAmount() != null ? request.getTaxAmount() : BigDecimal.ZERO)
                .paymentMode(request.getPaymentMode())
                .paymentStatus("PENDING")
                .createdBy(currentUser)
                .notes(request.getNotes())
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (VendorBillingItemRequest itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            // Add to backup stock
            BackupStock backupStock = backupStockRepository
                    .findByMedicineIdAndBatchNumberAndIsActiveTrue(itemReq.getMedicineId(), itemReq.getBatchNumber())
                    .orElse(null);

            if (backupStock != null) {
                backupStock.setQuantity(backupStock.getQuantity() + itemReq.getQuantity());
                backupStockRepository.save(backupStock);
            } else {
                BackupStock newBackupStock = BackupStock.builder()
                        .medicine(medicine)
                        .batchNumber(itemReq.getBatchNumber())
                        .quantity(itemReq.getQuantity())
                        .expiryDate(LocalDate.now().plusYears(2)) // Default 2 years
                        .purchasePrice(itemReq.getUnitPrice())
                        .sellingPrice(itemReq.getUnitPrice().multiply(BigDecimal.valueOf(1.2))) // 20% markup
                        .mrp(itemReq.getUnitPrice().multiply(BigDecimal.valueOf(1.3))) // 30% markup
                        .isActive(true)
                        .build();
                backupStockRepository.save(newBackupStock);
            }

            // Calculate amounts
            BigDecimal unitPrice = itemReq.getUnitPrice();
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            
            BigDecimal discountPercent = itemReq.getDiscountPercent() != null ? itemReq.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal discountAmount = itemTotal.multiply(discountPercent).divide(BigDecimal.valueOf(100));
            
            BigDecimal taxPercent = itemReq.getTaxPercent() != null ? itemReq.getTaxPercent() : BigDecimal.ZERO;
            BigDecimal itemTaxAmount = itemTotal.subtract(discountAmount).multiply(taxPercent).divide(BigDecimal.valueOf(100));
            
            BigDecimal itemTotalAmount = itemTotal.subtract(discountAmount).add(itemTaxAmount);

            VendorBillingItem billingItem = VendorBillingItem.builder()
                    .vendorBilling(billing)
                    .medicine(medicine)
                    .batchNumber(itemReq.getBatchNumber())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(unitPrice)
                    .discountPercent(discountPercent)
                    .discountAmount(discountAmount)
                    .taxPercent(taxPercent)
                    .taxAmount(itemTaxAmount)
                    .totalAmount(itemTotalAmount)
                    .build();

            billing.getItems().add(billingItem);
            totalAmount = totalAmount.add(itemTotalAmount);
        }

        billing.setTotalAmount(totalAmount);
        billing.setNetAmount(totalAmount);
        billing.setBalanceAmount(totalAmount);

        return vendorBillingRepository.save(billing);
    }

    public List<VendorBilling> getAllVendorBillings() {
        return vendorBillingRepository.findAll();
    }

    public VendorBilling getVendorBillingById(Long id) {
        return vendorBillingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor billing not found"));
    }

    public List<VendorBilling> getVendorBillingsByVendor(Long vendorId) {
        return vendorBillingRepository.findByVendorIdOrderByBillDateDesc(vendorId);
    }

    public List<VendorBilling> getPendingBillings() {
        return vendorBillingRepository.findByPaymentStatusOrderByBillDateDesc("PENDING");
    }

    @Transactional
    public VendorBilling recordPayment(Long billingId, BigDecimal amount, String paymentMode) {
        VendorBilling billing = getVendorBillingById(billingId);
        
        BigDecimal newPaidAmount = billing.getPaidAmount().add(amount);
        billing.setPaidAmount(newPaidAmount);
        billing.setBalanceAmount(billing.getNetAmount().subtract(newPaidAmount));
        billing.setPaymentMode(paymentMode);

        if (billing.getBalanceAmount().compareTo(BigDecimal.ZERO) == 0) {
            billing.setPaymentStatus("PAID");
        } else {
            billing.setPaymentStatus("PARTIAL");
        }

        return vendorBillingRepository.save(billing);
    }

    private String generateBillNumber() {
        String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = vendorBillingRepository.count() + 1;
        return "VB" + timestamp + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
