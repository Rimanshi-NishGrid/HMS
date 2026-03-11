package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import com.hospital.hms.module.pharmacy.dto.DispensingRequest;
import com.hospital.hms.module.pharmacy.dto.DispensingItemDto;
import com.hospital.hms.module.pharmacy.dto.DispensingResponse;
import com.hospital.hms.module.pharmacy.dto.DispensingItemResponseDto;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import com.hospital.hms.module.opd.entity.Prescription;
import com.hospital.hms.module.opd.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DispensingService {

    private final DispensingRepository dispensingRepository;
    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final UserRepository userRepository;
    private final StockService stockService;
    private final AuthorizationService authorizationService;

    @Transactional
    public DispensingResponse createDispensing(Long userId, DispensingRequest request) {
        log.info("Creating dispensing record for customer: {}", request.getCustomerName());

        // Validate access
        authorizationService.validateAccess(userId, "CREATE", "PHARMACY");

        // Validate patient (optional now)
        Patient patient = null;
        if (request.getPatientId() != null) {
            patient = patientRepository.findById(request.getPatientId())
                    .orElseThrow(() -> new RuntimeException("Patient not found"));
        }

        User dispensedBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Optional: Validate prescription
        Prescription prescription = null;
        if (request.getPrescriptionId() != null) {
            prescription = prescriptionRepository.findById(request.getPrescriptionId())
                    .orElseThrow(() -> new RuntimeException("Prescription not found"));
        }

        // Validate stock availability
        for (DispensingItemDto itemDto : request.getItems()) {
            MedicineBatch batch = medicineBatchRepository.findById(itemDto.getBatchId())
                    .orElseThrow(() -> new RuntimeException("Batch not found"));

            if (batch.getQuantityAvailable() < itemDto.getQuantityDispensed()) {
                throw new RuntimeException("Insufficient stock in batch: " + batch.getBatchNumber());
            }

            if (batch.getIsExpired()) {
                throw new RuntimeException("Cannot dispense expired batch: " + batch.getBatchNumber());
            }
        }

        // Generate dispensing number
        String dispensingNumber = generateDispensingNumber();

        // Create dispensing record
        Dispensing dispensing = Dispensing.builder()
                .dispensingNumber(dispensingNumber)
                .billNumber(request.getBillNumber())
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .patient(patient)
                .prescription(prescription)
                .dispensingDate(request.getDispensingDate())
                .dispensedAt(LocalDateTime.now())
                .dispensedBy(dispensedBy)
                .paymentMode(request.getPaymentMode())
                .discountAmount(request.getDiscountAmount())
                .gstAmount(request.getGstAmount())
                .totalAmount(request.getTotalAmount())
                .status("DISPENSED")
                .notes(request.getNotes())
                .build();

        Dispensing savedDispensing = dispensingRepository.save(dispensing);

        // Create dispensing items and update stock
        List<DispensingItem> items = new ArrayList<>();
        BigDecimal calculatedTotal = BigDecimal.ZERO;

        for (DispensingItemDto itemDto : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemDto.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            MedicineBatch batch = medicineBatchRepository.findById(itemDto.getBatchId())
                    .orElseThrow(() -> new RuntimeException("Batch not found"));

            DispensingItem item = DispensingItem.builder()
                    .dispensing(savedDispensing)
                    .medicine(medicine)
                    .batch(batch)
                    .quantityDispensed(itemDto.getQuantityDispensed())
                    .unitPrice(itemDto.getSellPrice())
                    .mrp(itemDto.getMrp())
                    .sellPrice(itemDto.getSellPrice())
                    .discount(itemDto.getDiscount())
                    .gstPercentage(itemDto.getGstPercentage())
                    .gstAmount(itemDto.getGstAmount())
                    .totalPrice(itemDto.getTotalAmount())
                    .dosageInstructions(itemDto.getDosageInstructions())
                    .build();

            items.add(item);
            calculatedTotal = calculatedTotal.add(itemDto.getTotalAmount());

            // Update stock
            medicine.setAvailableQuantity(medicine.getAvailableQuantity() - itemDto.getQuantityDispensed());
            batch.setQuantityAvailable(batch.getQuantityAvailable() - itemDto.getQuantityDispensed());

            medicineRepository.save(medicine);
            medicineBatchRepository.save(batch);
        }

        savedDispensing.setItems(items);
        savedDispensing.setNetAmount(savedDispensing.getTotalAmount().subtract(savedDispensing.getDiscountAmount()));

        Dispensing finalDispensing = dispensingRepository.save(savedDispensing);

        log.info("Dispensing record created: {} for customer: {}", dispensingNumber, request.getCustomerName());

        return mapToResponse(finalDispensing);
    }

    @Transactional(readOnly = true)
    public DispensingResponse getDispensingById(Long id) {
        Dispensing dispensing = dispensingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dispensing record not found"));
        return mapToResponse(dispensing);
    }

    @Transactional(readOnly = true)
    public DispensingResponse getDispensingByNumber(String dispensingNumber) {
        Dispensing dispensing = dispensingRepository.findByDispensingNumber(dispensingNumber)
                .orElseThrow(() -> new RuntimeException("Dispensing record not found"));
        return mapToResponse(dispensing);
    }

    @Transactional(readOnly = true)
    public List<DispensingResponse> getDispensingsByPatient(Long patientId) {
        return dispensingRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DispensingResponse> getDispensingsByDateRange(LocalDate startDate, LocalDate endDate) {
        return dispensingRepository.findByDispensingDateBetween(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal getDailyRevenue(LocalDate date) {
        return dispensingRepository.getTotalRevenueByDate(date);
    }

    private String generateDispensingNumber() {
        Long count = dispensingRepository.countAll();
        return String.format("DISP-%06d", count + 1);
    }

    private DispensingResponse mapToResponse(Dispensing dispensing) {
        Patient patient = dispensing.getPatient();

        List<DispensingItemResponseDto> itemDtos = dispensing.getItems().stream()
                .map(item -> DispensingItemResponseDto.builder()
                        .id(item.getId())
                        .medicineName(item.getMedicine().getMedicineName())
                        .batchNumber(item.getBatch().getBatchNumber())
                        .quantityDispensed(item.getQuantityDispensed())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .dosageInstructions(item.getDosageInstructions())
                        .build())
                .collect(Collectors.toList());

        return DispensingResponse.builder()
                .id(dispensing.getId())
                .dispensingNumber(dispensing.getDispensingNumber())
                .patientId(patient.getId())
                .patientName(patient.getFirstName() + " " + patient.getLastName())
                .patientUhid(patient.getUhid())
                .prescriptionId(dispensing.getPrescription() != null ?
                        dispensing.getPrescription().getId() : null)
                .prescriptionNumber(dispensing.getPrescription() != null ?
                        dispensing.getPrescription().getPrescriptionNumber() : null)
                .dispensingDate(dispensing.getDispensingDate())
                .dispensedAt(dispensing.getDispensedAt())
                .dispensedByName(dispensing.getDispensedBy().getFirstName() + " " +
                        dispensing.getDispensedBy().getLastName())
                .totalAmount(dispensing.getTotalAmount())
                .discountAmount(dispensing.getDiscountAmount())
                .netAmount(dispensing.getNetAmount())
                .status(dispensing.getStatus())
                .notes(dispensing.getNotes())
                .items(itemDtos)
                .build();
    }
}