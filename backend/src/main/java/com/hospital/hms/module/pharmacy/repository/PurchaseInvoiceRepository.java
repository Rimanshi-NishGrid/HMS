package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PurchaseInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseInvoiceRepository extends JpaRepository<PurchaseInvoice, Long> {
    
    Optional<PurchaseInvoice> findByInvoiceNumber(String invoiceNumber);
    
    List<PurchaseInvoice> findByVendorIdOrderByInvoiceDateDesc(Long vendorId);
    
    List<PurchaseInvoice> findByPaymentStatusOrderByInvoiceDateDesc(String paymentStatus);
    
    List<PurchaseInvoice> findByInvoiceDateBetweenOrderByInvoiceDateDesc(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(p.netAmount) FROM PurchaseInvoice p WHERE p.invoiceDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalPurchaseByDateRange(LocalDate startDate, LocalDate endDate);
}
