package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.Dispensing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DispensingRepository extends JpaRepository<Dispensing, Long> {

    Optional<Dispensing> findByDispensingNumber(String dispensingNumber);

    List<Dispensing> findByPatientId(Long patientId);

    List<Dispensing> findByPrescriptionId(Long prescriptionId);

    List<Dispensing> findByDispensingDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(d) FROM Dispensing d")
    Long countAll();

    @Query("SELECT COALESCE(SUM(d.netAmount), 0) FROM Dispensing d " +
            "WHERE d.dispensingDate = :date AND d.status != 'CANCELLED'")
    java.math.BigDecimal getTotalRevenueByDate(@Param("date") LocalDate date);
}