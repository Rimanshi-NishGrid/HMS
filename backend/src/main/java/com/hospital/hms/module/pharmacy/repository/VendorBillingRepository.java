package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.VendorBilling;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VendorBillingRepository extends JpaRepository<VendorBilling, Long> {
    
    Optional<VendorBilling> findByBillNumber(String billNumber);
    
    List<VendorBilling> findByVendorIdOrderByBillDateDesc(Long vendorId);
    
    List<VendorBilling> findByPaymentStatusOrderByBillDateDesc(String paymentStatus);
    
    @Query("SELECT vb FROM VendorBilling vb WHERE vb.billDate BETWEEN :startDate AND :endDate ORDER BY vb.billDate DESC")
    List<VendorBilling> findByBillDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(vb.balanceAmount) FROM VendorBilling vb WHERE vb.paymentStatus IN ('PENDING', 'PARTIAL')")
    Double getTotalOutstanding();
}
