package com.hospital.hms.module.ipd.repository;

import com.hospital.hms.module.ipd.entity.IPDBilling;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IPDBillingRepository extends JpaRepository<IPDBilling, Long> {
    
    Optional<IPDBilling> findByBillNumber(String billNumber);
    
    @Query("SELECT b FROM IPDBilling b " +
           "LEFT JOIN FETCH b.admission a " +
           "LEFT JOIN FETCH a.patient " +
           "LEFT JOIN FETCH b.items " +
           "WHERE b.admission.id = :admissionId")
    List<IPDBilling> findByAdmissionId(@Param("admissionId") Long admissionId);
    
    List<IPDBilling> findByPatientId(Long patientId);
    
    List<IPDBilling> findByStatus(String status);
    
    List<IPDBilling> findByBillDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM IPDBilling b WHERE b.billDate = :date")
    BigDecimal getTotalRevenueByDate(@Param("date") LocalDate date);
    
    @Query("SELECT COUNT(b) FROM IPDBilling b")
    Long countAll();
}