package com.hospital.hms.module.billing.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.billing.dto.BillingSummaryDto;
import com.hospital.hms.module.billing.dto.PaymentRequest;
import com.hospital.hms.module.billing.dto.PaymentResponse;
import com.hospital.hms.module.billing.entity.Bill;
import com.hospital.hms.module.billing.entity.Payment;
import com.hospital.hms.module.billing.repository.BillRepository;
import com.hospital.hms.module.billing.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final UserRepository userRepository;
    private final BillService billService;
    private final AuthorizationService authorizationService;

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest request, Long userId) {
        log.info("Recording payment for bill: {}", request.getBillId());

        // Validate access
        authorizationService.validateAccess(userId, "CREATE", "BILLING");

        Bill bill = billRepository.findById(request.getBillId())
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        User receivedBy = userRepository.findById(request.getReceivedBy())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate payment amount
        if (request.getAmount().compareTo(bill.getBalanceAmount()) > 0) {
            throw new RuntimeException("Payment amount exceeds outstanding balance");
        }

        // Generate payment number
        String paymentNumber = generatePaymentNumber();

        Payment payment = Payment.builder()
                .paymentNumber(paymentNumber)
                .bill(bill)
                .paymentDate(request.getPaymentDate())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .transactionId(request.getTransactionId())
                .referenceNumber(request.getReferenceNumber())
                .status("COMPLETED")
                .receivedBy(receivedBy)
                .notes(request.getNotes())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Update bill paid amount
        bill.setPaidAmount(bill.getPaidAmount().add(request.getAmount()));
        billRepository.save(bill);

        // Update bill payment status
        billService.updateBillPaymentStatus(bill.getId());

        log.info("Payment recorded: {}", savedPayment.getPaymentNumber());
        return mapToResponse(savedPayment);
    }

    public PaymentResponse getPaymentById(Long id, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPaymentsByHospital(Long hospitalId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Payment> payments = paymentRepository.findByBill_Patient_Hospital_IdOrderByPaymentDateDesc(hospitalId);
        return payments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    public PaymentResponse getPaymentByNumber(String paymentNumber, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        Payment payment = paymentRepository.findByPaymentNumber(paymentNumber)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapToResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByBill(Long billId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Payment> payments = paymentRepository.findByBillIdOrderByPaymentDateDesc(billId);
        return payments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PaymentResponse> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Payment> payments = paymentRepository.findByPaymentDateBetween(startDate, endDate);
        return payments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BillingSummaryDto getDailyCollection(LocalDate date, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        Long totalPayments = paymentRepository.countByPaymentDate(date);
        BigDecimal totalCollection = paymentRepository.getTotalCollectionByDate(date);

        // Get payment mode breakdown
        List<Payment> payments = paymentRepository.findByPaymentDateBetween(date, date);
        java.util.Map<String, BigDecimal> collectionByMode = payments.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Payment::getPaymentMode,
                        java.util.stream.Collectors.reducing(
                                BigDecimal.ZERO,
                                Payment::getAmount,
                                BigDecimal::add
                        )
                ));

        return BillingSummaryDto.builder()
                .date(date)
                .totalPayments(totalPayments)
                .totalCollection(totalCollection)
                .collectionByMode(collectionByMode)
                .build();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByMethod(String paymentMode, Long hospitalId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "BILLING");

        List<Payment> payments = paymentRepository.findByPaymentModeAndBill_Patient_Hospital_Id(paymentMode, hospitalId);
        return payments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    private String generatePaymentNumber() {
        LocalDate today = LocalDate.now();
        Long count = paymentRepository.countByPaymentDate(today);
        return String.format("PAY-%06d", count + 1);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentNumber(payment.getPaymentNumber())
                .billId(payment.getBill().getId())
                .billNumber(payment.getBill().getBillNumber())
                .paymentDate(payment.getPaymentDate())
                .amount(payment.getAmount())
                .paymentMode(payment.getPaymentMode())
                .transactionId(payment.getTransactionId())
                .referenceNumber(payment.getReferenceNumber())
                .status(payment.getStatus())
                .receivedBy(payment.getReceivedBy().getId())
                .receivedByName(payment.getReceivedBy().getFirstName() + " " + payment.getReceivedBy().getLastName())
                .notes(payment.getNotes())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
