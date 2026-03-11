package com.hospital.hms.module.ipd.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.ipd.dto.IPDBillDto;
import com.hospital.hms.module.ipd.dto.IPDBillingItemDto;
import com.hospital.hms.module.ipd.entity.*;
import com.hospital.hms.module.ipd.repository.AdmissionRepository;
import com.hospital.hms.module.ipd.repository.IPDBillingRepository;
import com.hospital.hms.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class IPDBillingService {

    private final IPDBillingRepository billingRepository;
    private final AdmissionRepository admissionRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    @Transactional
    public IPDBillDto generateBill(Long admissionId, Long userId, LocalDate fromDate, LocalDate toDate) {
        Admission admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String billNumber = generateBillNumber();
        long days = ChronoUnit.DAYS.between(fromDate, toDate) + 1;

        IPDBilling billing = IPDBilling.builder()
                .billNumber(billNumber)
                .admission(admission)
                .patient(admission.getPatient())
                .billDate(LocalDate.now())
                .fromDate(fromDate)
                .toDate(toDate)
                .status("UNPAID")
                .generatedBy(user)
                .build();

        // Calculate room charges
        BigDecimal roomChargePerDay = getRoomChargeByWardType(admission.getBed().getWard().getWardType());
        BigDecimal totalRoomCharge = roomChargePerDay.multiply(BigDecimal.valueOf(days));

        IPDBillingItem roomItem = IPDBillingItem.builder()
                .ipdBilling(billing)
                .itemType("ROOM_CHARGE")
                .itemName("Room Charges (" + admission.getBed().getWard().getWardType() + " Ward)")
                .quantity((int) days)
                .unitPrice(roomChargePerDay)
                .totalPrice(totalRoomCharge)
                .description(days + " days")
                .build();

        billing.getItems().add(roomItem);

        // Calculate totals
        BigDecimal subtotal = totalRoomCharge;
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05)); // 5% tax
        BigDecimal total = subtotal.add(tax);

        billing.setSubtotal(subtotal);
        billing.setTaxAmount(tax);
        billing.setTotalAmount(total);
        billing.setBalanceAmount(total);

        IPDBilling saved = billingRepository.save(billing);
        log.info("IPD bill generated: {}", billNumber);

        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public List<IPDBillDto> getBillsByAdmission(Long admissionId) {
        return billingRepository.findByAdmissionId(admissionId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private BigDecimal getRoomChargeByWardType(String wardType) {
        return switch (wardType) {
            case "GENERAL" -> new BigDecimal("500");
            case "PRIVATE" -> new BigDecimal("1500");
            case "ICU" -> new BigDecimal("3000");
            case "NICU" -> new BigDecimal("4000");
            case "PICU" -> new BigDecimal("3500");
            case "CCU" -> new BigDecimal("2500");
            default -> new BigDecimal("1000");
        };
    }

    private String generateBillNumber() {
        Long count = billingRepository.countAll();
        return String.format("IPD%06d", count + 1);
    }

    private IPDBillDto mapToDto(IPDBilling billing) {
        List<IPDBillingItemDto> items = billing.getItems().stream()
                .map(item -> IPDBillingItemDto.builder()
                        .itemType(item.getItemType())
                        .itemName(item.getItemName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .description(item.getDescription())
                        .build())
                .collect(Collectors.toList());

        return IPDBillDto.builder()
                .id(billing.getId())
                .billNumber(billing.getBillNumber())
                .admissionId(billing.getAdmission().getId())
                .admissionNumber(billing.getAdmission().getAdmissionNumber())
                .patientId(billing.getPatient().getId())
                .patientName(billing.getPatient().getFirstName() + " " + billing.getPatient().getLastName())
                .billDate(billing.getBillDate())
                .fromDate(billing.getFromDate())
                .toDate(billing.getToDate())
                .subtotal(billing.getSubtotal())
                .discountAmount(billing.getDiscountAmount())
                .taxAmount(billing.getTaxAmount())
                .totalAmount(billing.getTotalAmount())
                .paidAmount(billing.getPaidAmount())
                .balanceAmount(billing.getBalanceAmount())
                .status(billing.getStatus())
                .items(items)
                .build();
    }
}