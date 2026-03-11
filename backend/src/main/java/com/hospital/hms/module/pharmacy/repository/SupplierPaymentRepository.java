package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.SupplierPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierPaymentRepository extends JpaRepository<SupplierPayment, Long> {
    
    Optional<SupplierPayment> findByPaymentNumber(String paymentNumber);
    
    List<SupplierPayment> findByVendorIdOrderByPaymentDateDesc(Long vendorId);
    
    List<SupplierPayment> findByPurchaseInvoiceIdOrderByPaymentDateDesc(Long purchaseInvoiceId);
    
    List<SupplierPayment> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDate startDate, LocalDate endDate);
    
    List<SupplierPayment> findAllByOrderByPaymentDateDesc();
    
    @Query("SELECT COALESCE(SUM(sp.amount), 0) FROM SupplierPayment sp WHERE sp.vendor.id = :vendorId")
    BigDecimal getTotalPaymentsByVendor(Long vendorId);
}
