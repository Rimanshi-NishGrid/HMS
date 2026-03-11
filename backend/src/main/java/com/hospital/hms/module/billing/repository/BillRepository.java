package com.hospital.hms.module.billing.repository;

import com.hospital.hms.module.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByBillNumber(String billNumber);

    List<Bill> findByPatientIdOrderByBillDateDesc(Long patientId);

    List<Bill> findByBillDateBetween(LocalDate startDate, LocalDate endDate);

    List<Bill> findByStatus(String status);

    @Query("SELECT b FROM Bill b WHERE b.billDate = :date ORDER BY b.createdAt DESC")
    List<Bill> findByBillDate(@Param("date") LocalDate date);

    @Query("SELECT COUNT(b) FROM Bill b WHERE b.billDate = :date")
    Long countByBillDate(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b WHERE b.billDate = :date")
    java.math.BigDecimal getTotalRevenueByDate(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(b.paidAmount), 0) FROM Bill b WHERE b.billDate = :date")
    java.math.BigDecimal getTotalPaidByDate(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(b.balanceAmount), 0) FROM Bill b WHERE b.status IN ('UNPAID', 'PARTIAL')")
    java.math.BigDecimal getTotalOutstanding();


    List<Bill> findByPatient_Hospital_IdOrderByBillDateDesc(Long hospitalId);

}
