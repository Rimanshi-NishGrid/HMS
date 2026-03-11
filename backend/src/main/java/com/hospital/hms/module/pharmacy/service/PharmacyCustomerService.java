package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.pharmacy.dto.PharmacyCustomerRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacyCustomer;
import com.hospital.hms.module.pharmacy.repository.PharmacyCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacyCustomerService {

    private final PharmacyCustomerRepository customerRepository;

    @Transactional
    public PharmacyCustomer createCustomer(PharmacyCustomerRequest request) {
        // Generate customer code
        String customerCode = generateCustomerCode();

        PharmacyCustomer customer = PharmacyCustomer.builder()
                .customerCode(customerCode)
                .customerName(request.getCustomerName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .creditLimit(request.getCreditLimit() != null ? request.getCreditLimit() : BigDecimal.ZERO)
                .balance(BigDecimal.ZERO)
                .isActive(true)
                .notes(request.getNotes())
                .build();

        return customerRepository.save(customer);
    }

    @Transactional
    public PharmacyCustomer updateCustomer(Long id, PharmacyCustomerRequest request) {
        PharmacyCustomer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        customer.setCustomerName(request.getCustomerName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setPincode(request.getPincode());
        customer.setCreditLimit(request.getCreditLimit() != null ? request.getCreditLimit() : BigDecimal.ZERO);
        customer.setNotes(request.getNotes());

        return customerRepository.save(customer);
    }

    public List<PharmacyCustomer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public List<PharmacyCustomer> getActiveCustomers() {
        return customerRepository.findByIsActiveTrueOrderByCustomerNameAsc();
    }

    public PharmacyCustomer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    public PharmacyCustomer getCustomerByPhone(String phone) {
        return customerRepository.findByPhone(phone)
                .orElse(null);
    }

    public List<PharmacyCustomer> searchCustomers(String searchTerm) {
        return customerRepository.findByCustomerNameContainingIgnoreCaseOrPhoneContaining(searchTerm, searchTerm);
    }

    public List<PharmacyCustomer> getCustomersWithOutstanding() {
        return customerRepository.findCustomersWithOutstanding();
    }

    public List<PharmacyCustomer> getCustomersExceedingCreditLimit() {
        return customerRepository.findCustomersExceedingCreditLimit();
    }

    @Transactional
    public void updateCustomerBalance(Long customerId, BigDecimal amount, boolean isCredit) {
        PharmacyCustomer customer = getCustomerById(customerId);
        BigDecimal currentBalance = customer.getBalance();
        
        if (isCredit) {
            // Add to balance (customer owes more)
            customer.setBalance(currentBalance.add(amount));
        } else {
            // Subtract from balance (customer paid)
            customer.setBalance(currentBalance.subtract(amount));
        }
        
        customerRepository.save(customer);
    }

    @Transactional
    public void deactivateCustomer(Long id) {
        PharmacyCustomer customer = getCustomerById(id);
        customer.setIsActive(false);
        customerRepository.save(customer);
    }

    @Transactional
    public void activateCustomer(Long id) {
        PharmacyCustomer customer = getCustomerById(id);
        customer.setIsActive(true);
        customerRepository.save(customer);
    }

    private String generateCustomerCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        long count = customerRepository.count() + 1;
        return "YAS-CUS-" + timestamp + "-" + String.format("%04d", count);
    }
}
