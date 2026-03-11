package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.SupplierPaymentRequest;
import com.hospital.hms.module.pharmacy.entity.PurchaseInvoice;
import com.hospital.hms.module.pharmacy.entity.SupplierPayment;
import com.hospital.hms.module.pharmacy.entity.Vendor;
import com.hospital.hms.module.pharmacy.repository.PurchaseInvoiceRepository;
import com.hospital.hms.module.pharmacy.repository.SupplierPaymentRepository;
import com.hospital.hms.module.pharmacy.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierPaymentService {

    private final SupplierPaymentRepository supplierPaymentRepository;
    private final VendorRepository vendorRepository;
    private final PurchaseInvoiceRepository purchaseInvoiceRepository;
    private final UserRepository userRepository;

    @Transactional
    public SupplierPayment createPayment(SupplierPaymentRequest request) {
        User currentUser = getCurrentUser();

        // Validate vendor
        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        // Validate purchase invoice if provided
        PurchaseInvoice purchaseInvoice = null;
        if (request.getPurchaseInvoiceId() != null) {
            purchaseInvoice = purchaseInvoiceRepository.findById(request.getPurchaseInvoiceId())
                    .orElseThrow(() -> new RuntimeException("Purchase invoice not found"));
            
            // Verify invoice belongs to the vendor
            if (!purchaseInvoice.getVendor().getId().equals(request.getVendorId())) {
                throw new RuntimeException("Purchase invoice does not belong to the selected vendor");
            }
        }

        // Generate payment number
        String paymentNumber = generatePaymentNumber();

        // Create payment record
        SupplierPayment payment = SupplierPayment.builder()
                .paymentNumber(paymentNumber)
                .vendor(vendor)
                .purchaseInvoice(purchaseInvoice)
                .paymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .referenceNumber(request.getReferenceNumber())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .build();

        // Update purchase invoice if linked
        if (purchaseInvoice != null) {
            updatePurchaseInvoicePayment(purchaseInvoice, request.getAmount());
        }

        return supplierPaymentRepository.save(payment);
    }

    private void updatePurchaseInvoicePayment(PurchaseInvoice invoice, BigDecimal paymentAmount) {
        BigDecimal currentPaid = invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal newPaidAmount = currentPaid.add(paymentAmount);
        
        invoice.setPaidAmount(newPaidAmount);
        
        BigDecimal netAmount = invoice.getNetAmount();
        BigDecimal newBalance = netAmount.subtract(newPaidAmount);
        invoice.setBalanceAmount(newBalance);
        
        // Update payment status
        if (newBalance.compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setPaymentStatus("PAID");
        } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setPaymentStatus("PARTIAL");
        } else {
            invoice.setPaymentStatus("PENDING");
        }
        
        purchaseInvoiceRepository.save(invoice);
    }

    public List<SupplierPayment> getAllPayments() {
        return supplierPaymentRepository.findAllByOrderByPaymentDateDesc();
    }

    public SupplierPayment getPaymentById(Long id) {
        return supplierPaymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public List<SupplierPayment> getPaymentsByVendor(Long vendorId) {
        return supplierPaymentRepository.findByVendorIdOrderByPaymentDateDesc(vendorId);
    }

    public List<SupplierPayment> getPaymentsByPurchaseInvoice(Long purchaseInvoiceId) {
        return supplierPaymentRepository.findByPurchaseInvoiceIdOrderByPaymentDateDesc(purchaseInvoiceId);
    }

    public List<SupplierPayment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return supplierPaymentRepository.findByPaymentDateBetweenOrderByPaymentDateDesc(startDate, endDate);
    }

    public BigDecimal getTotalPaymentsByVendor(Long vendorId) {
        return supplierPaymentRepository.getTotalPaymentsByVendor(vendorId);
    }

    private String generatePaymentNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = supplierPaymentRepository.count() + 1;
        return "PAY-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
