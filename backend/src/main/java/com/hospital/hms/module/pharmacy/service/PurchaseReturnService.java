package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.PurchaseReturnRequest;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseReturnService {

    private final PurchaseReturnRepository purchaseReturnRepository;
    private final VendorRepository vendorRepository;
    private final MedicineRepository medicineRepository;
    private final BackupStockRepository backupStockRepository;
    private final UserRepository userRepository;

    @Transactional
    public PurchaseReturn createPurchaseReturn(PurchaseReturnRequest request) {
        User currentUser = getCurrentUser();

        // Validate vendor
        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        // Generate return number
        String returnNumber = generateReturnNumber();

        // Create purchase return
        PurchaseReturn purchaseReturn = PurchaseReturn.builder()
                .returnNumber(returnNumber)
                .vendor(vendor)
                .returnDate(request.getReturnDate() != null ? request.getReturnDate() : LocalDate.now())
                .creditNoteAmount(request.getCreditNoteAmount() != null ? request.getCreditNoteAmount() : BigDecimal.ZERO)
                .returnReason(request.getReason())
                .notes(request.getNotes())
                .processedBy(currentUser)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Process each item
        for (var itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            BigDecimal itemTotal = itemReq.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            PurchaseReturnItem returnItem = PurchaseReturnItem.builder()
                    .purchaseReturn(purchaseReturn)
                    .medicine(medicine)
                    .returnQuantity(itemReq.getQuantity())
                    .unitPrice(itemReq.getPrice())
                    .returnAmount(itemTotal)
                    .returnReason(itemReq.getReason())
                    .build();

            purchaseReturn.getItems().add(returnItem);
            totalAmount = totalAmount.add(itemTotal);

            // Deduct stock from backup
            deductStockFromBackup(medicine, "BATCH-" + itemReq.getBatchId(), itemReq.getQuantity());
        }

        purchaseReturn.setTotalReturnAmount(totalAmount);

        return purchaseReturnRepository.save(purchaseReturn);
    }

    private void deductStockFromBackup(Medicine medicine, String batchNumber, Integer quantity) {
        // Find existing backup stock with same batch
        Optional<BackupStock> stockOpt = backupStockRepository
                .findByMedicineIdAndBatchNumberAndIsActiveTrue(medicine.getId(), batchNumber);

        if (stockOpt.isPresent()) {
            // Deduct from existing stock
            BackupStock stock = stockOpt.get();
            int newQuantity = stock.getQuantity() - quantity;
            
            if (newQuantity < 0) {
                throw new RuntimeException("Insufficient backup stock for batch: " + batchNumber);
            }
            
            stock.setQuantity(newQuantity);
            
            // Mark as inactive if quantity becomes zero
            if (newQuantity == 0) {
                stock.setIsActive(false);
            }
            
            backupStockRepository.save(stock);
        } else {
            throw new RuntimeException("Backup stock not found for batch: " + batchNumber);
        }
    }

    public List<PurchaseReturn> getAllPurchaseReturns() {
        return purchaseReturnRepository.findAll();
    }

    public PurchaseReturn getPurchaseReturnById(Long id) {
        return purchaseReturnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase return not found"));
    }

    public List<PurchaseReturn> getPurchaseReturnsByPurchaseInvoice(Long purchaseInvoiceId) {
        return purchaseReturnRepository.findAll();
    }

    public List<PurchaseReturn> getPurchaseReturnsByVendor(Long vendorId) {
        return purchaseReturnRepository.findByVendorId(vendorId);
    }

    public List<PurchaseReturn> getPurchaseReturnsByDateRange(LocalDate startDate, LocalDate endDate) {
        return purchaseReturnRepository.findByReturnDateBetween(startDate, endDate);
    }

    private String generateReturnNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = purchaseReturnRepository.countAll() + 1;
        return "PR-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
