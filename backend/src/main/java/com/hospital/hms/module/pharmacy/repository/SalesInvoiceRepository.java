package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.SalesInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {
    
    Optional<SalesInvoice> findByBillNumber(String billNumber);
    
    List<SalesInvoice> findByBillDateBetweenOrderByBillDateDesc(LocalDateTime startDate, LocalDateTime endDate);
    
    List<SalesInvoice> findByCustomerPhoneOrderByBillDateDesc(String customerPhone);
    
    List<SalesInvoice> findByPaymentStatusOrderByBillDateDesc(String paymentStatus);
    
    @Query("SELECT s FROM SalesInvoice s WHERE s.billDate >= :startDate ORDER BY s.billDate DESC")
    List<SalesInvoice> findTodaySales(LocalDateTime startDate);
    
    @Query("SELECT COUNT(s) FROM SalesInvoice s WHERE s.billDate >= :startDate")
    Long countTodaySales(LocalDateTime startDate);
    
    @Query("SELECT SUM(s.netAmount) FROM SalesInvoice s WHERE DATE(s.billDate) BETWEEN :startDate AND :endDate")
    BigDecimal getTotalSalesByDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate);
}
