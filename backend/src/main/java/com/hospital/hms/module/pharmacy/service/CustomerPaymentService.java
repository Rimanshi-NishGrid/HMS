package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.CustomerPaymentRequest;
import com.hospital.hms.module.pharmacy.entity.CustomerPayment;
import com.hospital.hms.module.pharmacy.entity.PharmacyCustomer;
import com.hospital.hms.module.pharmacy.entity.SalesInvoice;
import com.hospital.hms.module.pharmacy.repository.CustomerPaymentRepository;
import com.hospital.hms.module.pharmacy.repository.PharmacyCustomerRepository;
import com.hospital.hms.module.pharmacy.repository.SalesInvoiceRepository;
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
public class CustomerPaymentService {

    private final CustomerPaymentRepository paymentRepository;
    private final PharmacyCustomerRepository customerRepository;
    private final SalesInvoiceRepository salesInvoiceRepository;
    private final UserRepository userRepository;

    @Transactional
    public CustomerPayment createPayment(CustomerPaymentRequest request) {
        User currentUser = getCurrentUser();

        // Validate customer
        PharmacyCustomer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Validate sales invoice if provided
        SalesInvoice salesInvoice = null;
        if (request.getSalesInvoiceId() != null) {
            salesInvoice = salesInvoiceRepository.findById(request.getSalesInvoiceId())
                    .orElseThrow(() -> new RuntimeException("Sales invoice not found"));
        }

        // Generate payment number
        String paymentNumber = generatePaymentNumber();

        // Create payment record
        CustomerPayment payment = CustomerPayment.builder()
                .paymentNumber(paymentNumber)
                .customer(customer)
                .salesInvoice(salesInvoice)
                .paymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .referenceNumber(request.getReferenceNumber())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .build();

        // Update customer balance
        BigDecimal currentBalance = customer.getBalance();
        customer.setBalance(currentBalance.subtract(request.getAmount()));
        customerRepository.save(customer);

        // Update sales invoice if linked
        if (salesInvoice != null) {
            updateSalesInvoicePayment(salesInvoice, request.getAmount());
        }

        return paymentRepository.save(payment);
    }

    private void updateSalesInvoicePayment(SalesInvoice invoice, BigDecimal paymentAmount) {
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
        
        salesInvoiceRepository.save(invoice);
    }

    public List<CustomerPayment> getAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc();
    }

    public CustomerPayment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public List<CustomerPayment> getPaymentsByCustomer(Long customerId) {
        return paymentRepository.findByCustomerIdOrderByPaymentDateDesc(customerId);
    }

    public List<CustomerPayment> getPaymentsBySalesInvoice(Long salesInvoiceId) {
        return paymentRepository.findBySalesInvoiceIdOrderByPaymentDateDesc(salesInvoiceId);
    }

    public List<CustomerPayment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByPaymentDateBetweenOrderByPaymentDateDesc(startDate, endDate);
    }

    public BigDecimal getTotalPaymentsByCustomer(Long customerId) {
        return paymentRepository.getTotalPaymentsByCustomer(customerId);
    }

    private String generatePaymentNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = paymentRepository.count() + 1;
        return "CPAY-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
