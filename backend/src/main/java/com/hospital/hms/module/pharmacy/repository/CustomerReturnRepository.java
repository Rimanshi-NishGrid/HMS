package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.CustomerReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerReturnRepository extends JpaRepository<CustomerReturn, Long> {
    
    Optional<CustomerReturn> findByReturnNumber(String returnNumber);
    
    @Query("SELECT cr FROM CustomerReturn cr WHERE cr.returnDate BETWEEN :startDate AND :endDate ORDER BY cr.returnDate DESC")
    List<CustomerReturn> findByReturnDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT cr FROM CustomerReturn cr WHERE cr.customerName LIKE %:customerName% ORDER BY cr.returnDate DESC")
    Page<CustomerReturn> findByCustomerNameContaining(@Param("customerName") String customerName, Pageable pageable);
    
    @Query("SELECT cr FROM CustomerReturn cr WHERE cr.billNumber = :billNumber")
    List<CustomerReturn> findByBillNumber(@Param("billNumber") String billNumber);
    
    @Query("SELECT cr FROM CustomerReturn cr WHERE cr.prescriptionNumber = :prescriptionNumber")
    List<CustomerReturn> findByPrescriptionNumber(@Param("prescriptionNumber") String prescriptionNumber);
    
    @Query("SELECT cr FROM CustomerReturn cr ORDER BY cr.returnDate DESC")
    Page<CustomerReturn> findAllOrderByReturnDateDesc(Pageable pageable);
}