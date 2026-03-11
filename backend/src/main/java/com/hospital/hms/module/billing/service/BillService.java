package com.hospital.hms.module.billing.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.appointment.entity.Appointment;
import com.hospital.hms.module.appointment.repository.AppointmentRepository;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.billing.dto.BillItemDto;
import com.hospital.hms.module.billing.dto.BillRequest;
import com.hospital.hms.module.billing.dto.BillResponse;
import com.hospital.hms.module.billing.dto.BillingSummaryDto;
import com.hospital.hms.module.billing.entity.Bill;
import com.hospital.hms.module.billing.entity.BillItem;
import com.hospital.hms.module.billing.repository.BillItemRepository;
import com.hospital.hms.module.billing.repository.BillRepository;
import com.hospital.hms.module.opd.entity.OpdVisit;
import com.hospital.hms.module.opd.repository.OpdVisitRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillService {

    private final BillRepository billRepository;
    private final BillItemRepository billItemRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final OpdVisitRepository opdVisitRepository;
    private final AuthorizationService authorizationService;

    @Transactional
    public BillResponse createBill(BillRequest request, Long userId) {
        log.info("Creating bill for patient: {}", request.getPatientId());

        // Validate access
        authorizationService.validateAccess(userId, "CREATE", "BILLING");

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        User generatedBy = userRepository.findById(request.getGeneratedBy())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get appointment if provided
        Appointment appointment = null;
        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElse(null);
        }

        // Get OPD visit if provided
        OpdVisit opdVisit = null;
        if (request.getOpdVisitId() != null) {
            opdVisit = opdVisitRepository.findById(request.getOpdVisitId())
                    .orElse(null);
        }

        // Calculate amounts
        BigDecimal subtotal = request.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discountAmount = request.getDiscountAmount() != null 
                ? request.getDiscountAmount() 
                : BigDecimal.ZERO;

        if (request.getDiscountPercentage() != null && request.getDiscountPercentage().compareTo(BigDecimal.ZERO) > 0) {
            discountAmount = subtotal.multiply(request.getDiscountPercentage())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        BigDecimal taxAmount = request.getTaxAmount() != null 
                ? request.getTaxAmount() 
                : BigDecimal.ZERO;

        BigDecimal totalAmount = subtotal.subtract(discountAmount).add(taxAmount);

        // Generate bill number
        String billNumber = generateBillNumber();

        Bill bill = Bill.builder()
                .billNumber(billNumber)
                .patient(patient)
                .appointment(appointment)
                .opdVisit(opdVisit)
                .billDate(request.getBillDate())
                .subtotal(subtotal)
                .discountAmount(discountAmount)
                .discountPercentage(request.getDiscountPercentage() != null ? request.getDiscountPercentage() : BigDecimal.ZERO)
                .taxAmount(taxAmount)
                .totalAmount(totalAmount)
                .paidAmount(BigDecimal.ZERO)
                .balanceAmount(totalAmount)
                .status("UNPAID")
                .paymentStatus("PENDING")
                .generatedBy(generatedBy)
                .notes(request.getNotes())
                .build();

        Bill savedBill = billRepository.save(bill);

        // Create bill items
        for (BillItemDto itemDto : request.getItems()) {
            BigDecimal itemTotal = itemDto.getUnitPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            BigDecimal itemDiscount = itemDto.getDiscountAmount() != null ? itemDto.getDiscountAmount() : BigDecimal.ZERO;
            BigDecimal itemTax = itemDto.getTaxAmount() != null ? itemDto.getTaxAmount() : BigDecimal.ZERO;
            BigDecimal itemNet = itemTotal.subtract(itemDiscount).add(itemTax);

            BillItem billItem = BillItem.builder()
                    .bill(savedBill)
                    .itemType(itemDto.getItemType())
                    .itemName(itemDto.getItemName())
                    .description(itemDto.getDescription())
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .totalPrice(itemTotal)
                    .discountAmount(itemDiscount)
                    .taxAmount(itemTax)
                    .netAmount(itemNet)
                    .build();

            billItemRepository.save(billItem);
        }

        log.info("Bill created: {}", savedBill.getBillNumber());
        return mapToResponse(savedBill);
    }

    @Transactional(readOnly = true)
    public BillResponse getBillById(Long id, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found"));
        return mapToResponse(bill);
    }
    
    @Transactional(readOnly = true)
    public List<BillResponse> getAllBillsByHospital(Long hospitalId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Bill> bills = billRepository.findByPatient_Hospital_IdOrderByBillDateDesc(hospitalId);
        return bills.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BillResponse getBillByNumber(String billNumber, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        Bill bill = billRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new RuntimeException("Bill not found"));
        return mapToResponse(bill);
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBillsByPatient(Long patientId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Bill> bills = billRepository.findByPatientIdOrderByBillDateDesc(patientId);
        return bills.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBillsByDate(LocalDate date, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Bill> bills = billRepository.findByBillDate(date);
        return bills.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBillsByStatus(String status, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Bill> bills = billRepository.findByStatus(status);
        return bills.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BillingSummaryDto getDailyRevenue(LocalDate date, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        Long totalBills = billRepository.countByBillDate(date);
        BigDecimal totalRevenue = billRepository.getTotalRevenueByDate(date);
        BigDecimal totalPaid = billRepository.getTotalPaidByDate(date);
        BigDecimal totalOutstanding = billRepository.getTotalOutstanding();

        // Get bills by status for the date
        List<Bill> bills = billRepository.findByBillDate(date);
        Long unpaidBills = bills.stream().filter(b -> "UNPAID".equals(b.getStatus())).count();
        Long partialBills = bills.stream().filter(b -> "PARTIAL".equals(b.getStatus())).count();
        Long paidBills = bills.stream().filter(b -> "PAID".equals(b.getStatus())).count();

        return BillingSummaryDto.builder()
                .date(date)
                .totalBills(totalBills)
                .totalRevenue(totalRevenue)
                .totalOutstanding(totalOutstanding)
                .unpaidBills(unpaidBills)
                .partialBills(partialBills)
                .paidBills(paidBills)
                .build();
    }

    @Transactional
    public void updateBillPaymentStatus(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        if (bill.getPaidAmount().compareTo(BigDecimal.ZERO) == 0) {
            bill.setStatus("UNPAID");
            bill.setPaymentStatus("PENDING");
        } else if (bill.getPaidAmount().compareTo(bill.getTotalAmount()) >= 0) {
            bill.setStatus("PAID");
            bill.setPaymentStatus("COMPLETED");
            bill.setBalanceAmount(BigDecimal.ZERO);
        } else {
            bill.setStatus("PARTIAL");
            bill.setPaymentStatus("PENDING");
        }

        bill.setBalanceAmount(bill.getTotalAmount().subtract(bill.getPaidAmount()));
        billRepository.save(bill);
    }

    private String generateBillNumber() {
        LocalDate today = LocalDate.now();
        Long count = billRepository.countByBillDate(today);
        return String.format("INV-%06d", count + 1);
    }

    private BillResponse mapToResponse(Bill bill) {
        List<BillItem> items = billItemRepository.findByBillId(bill.getId());

        List<BillItemDto> itemDtos = items.stream()
                .map(item -> BillItemDto.builder()
                        .id(item.getId())
                        .itemType(item.getItemType())
                        .itemName(item.getItemName())
                        .description(item.getDescription())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .discountAmount(item.getDiscountAmount())
                        .taxAmount(item.getTaxAmount())
                        .build())
                .collect(Collectors.toList());

        return BillResponse.builder()
                .id(bill.getId())
                .billNumber(bill.getBillNumber())
                .patientId(bill.getPatient().getId())
                .patientName(bill.getPatient().getFirstName() + " " + bill.getPatient().getLastName())
                .patientUhid(bill.getPatient().getUhid())
                .appointmentId(bill.getAppointment() != null ? bill.getAppointment().getId() : null)
                .opdVisitId(bill.getOpdVisit() != null ? bill.getOpdVisit().getId() : null)
                .billDate(bill.getBillDate())
                .items(itemDtos)
                .subtotal(bill.getSubtotal())
                .discountAmount(bill.getDiscountAmount())
                .discountPercentage(bill.getDiscountPercentage())
                .taxAmount(bill.getTaxAmount())
                .totalAmount(bill.getTotalAmount())
                .paidAmount(bill.getPaidAmount())
                .balanceAmount(bill.getBalanceAmount())
                .status(bill.getStatus())
                .paymentStatus(bill.getPaymentStatus())
                .generatedBy(bill.getGeneratedBy().getId())
                .generatedByName(bill.getGeneratedBy().getFirstName() + " " + bill.getGeneratedBy().getLastName())
                .notes(bill.getNotes())
                .createdAt(bill.getCreatedAt())
                .updatedAt(bill.getUpdatedAt())
                .build();
    }
}
