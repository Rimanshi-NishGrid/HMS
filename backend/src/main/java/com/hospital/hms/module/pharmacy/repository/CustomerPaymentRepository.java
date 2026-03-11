package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.CustomerPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerPaymentRepository extends JpaRepository<CustomerPayment, Long> {
    
    Optional<CustomerPayment> findByPaymentNumber(String paymentNumber);
    
    List<CustomerPayment> findByCustomerIdOrderByPaymentDateDesc(Long customerId);
    
    List<CustomerPayment> findBySalesInvoiceIdOrderByPaymentDateDesc(Long salesInvoiceId);
    
    List<CustomerPayment> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDate startDate, LocalDate endDate);
    
    List<CustomerPayment> findAllByOrderByPaymentDateDesc();
    
    @Query("SELECT COALESCE(SUM(cp.amount), 0) FROM CustomerPayment cp WHERE cp.customer.id = :customerId")
    BigDecimal getTotalPaymentsByCustomer(Long customerId);
}
