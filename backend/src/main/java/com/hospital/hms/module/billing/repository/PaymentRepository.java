package com.hospital.hms.module.billing.repository;

import com.hospital.hms.module.billing.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentNumber(String paymentNumber);

    List<Payment> findByBillIdOrderByPaymentDateDesc(Long billId);

    List<Payment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentDate = :date")
    Long countByPaymentDate(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentDate = :date AND p.status = 'COMPLETED'")
    java.math.BigDecimal getTotalCollectionByDate(@Param("date") LocalDate date);


    List<Payment> findByBill_Patient_Hospital_IdOrderByPaymentDateDesc(Long hospitalId);


    List<Payment> findByPaymentModeAndBill_Patient_Hospital_Id(String paymentMode, Long hospitalId);


}
