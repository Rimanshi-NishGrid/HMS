package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import com.hospital.hms.module.pharmacy.dto.PharmacySaleItemRequest;
import com.hospital.hms.module.pharmacy.dto.PharmacySaleRequest;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacySaleService {

    private final PharmacySaleRepository pharmacySaleRepository;
    private final PharmacySaleItemRepository pharmacySaleItemRepository;
    private final MedicineRepository medicineRepository;
    private final CounterStockRepository counterStockRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    @Transactional
    public PharmacySale createSale(PharmacySaleRequest request) {
        User currentUser = getCurrentUser();
        
        Patient patient = null;
        if (request.getPatientId() != null) {
            patient = patientRepository.findById(request.getPatientId())
                    .orElseThrow(() -> new RuntimeException("Patient not found"));
        }

        PharmacySale sale = PharmacySale.builder()
                .saleNumber(generateSaleNumber())
                .patient(patient)
                .patientCategory(request.getPatientCategory())
                .patientName(request.getPatientName())
                .patientContact(request.getPatientContact())
                .saleDate(LocalDateTime.now())
                .soldBy(currentUser)
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .paymentMode(request.getPaymentMode())
                .status("COMPLETED")
                .notes(request.getNotes())
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;

        for (PharmacySaleItemRequest itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            // Deduct from counter stock
            CounterStock counterStock = counterStockRepository
                    .findByMedicineIdAndBatchNumberAndIsActiveTrue(itemReq.getMedicineId(), itemReq.getBatchNumber())
                    .orElseThrow(() -> new RuntimeException("Counter stock not found for batch: " + itemReq.getBatchNumber()));

            if (counterStock.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient counter stock for: " + medicine.getMedicineName());
            }

            counterStock.setQuantity(counterStock.getQuantity() - itemReq.getQuantity());
            counterStockRepository.save(counterStock);

            // Calculate amounts
            BigDecimal unitPrice = itemReq.getUnitPrice();
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            
            BigDecimal discountPercent = itemReq.getDiscountPercent() != null ? itemReq.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal discountAmount = itemTotal.multiply(discountPercent).divide(BigDecimal.valueOf(100));
            
            BigDecimal taxPercent = itemReq.getTaxPercent() != null ? itemReq.getTaxPercent() : BigDecimal.ZERO;
            BigDecimal itemTaxAmount = itemTotal.subtract(discountAmount).multiply(taxPercent).divide(BigDecimal.valueOf(100));
            
            BigDecimal itemTotalAmount = itemTotal.subtract(discountAmount).add(itemTaxAmount);

            PharmacySaleItem saleItem = PharmacySaleItem.builder()
                    .sale(sale)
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

            sale.getItems().add(saleItem);
            totalAmount = totalAmount.add(itemTotalAmount);
            taxAmount = taxAmount.add(itemTaxAmount);
        }

        sale.setTotalAmount(totalAmount);
        sale.setTaxAmount(taxAmount);
        sale.setNetAmount(totalAmount);

        return pharmacySaleRepository.save(sale);
    }

    public List<PharmacySale> getAllSales() {
        return pharmacySaleRepository.findAll();
    }

    public PharmacySale getSaleById(Long id) {
        return pharmacySaleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sale not found"));
    }

    public List<PharmacySale> getSalesByPatientCategory(String category) {
        return pharmacySaleRepository.findByPatientCategoryOrderBySaleDateDesc(category);
    }

    public List<PharmacySale> getSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return pharmacySaleRepository.findBySaleDateBetween(startDate, endDate);
    }

    private String generateSaleNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "PS" + timestamp;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
