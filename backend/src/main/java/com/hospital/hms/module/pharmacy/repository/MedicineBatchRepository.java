package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.MedicineBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, Long> {

    List<MedicineBatch> findByMedicineId(Long medicineId);

    Optional<MedicineBatch> findByBatchNumber(String batchNumber);

    List<MedicineBatch> findByMedicineIdAndIsActiveTrue(Long medicineId);

    @Query("SELECT mb FROM MedicineBatch mb WHERE mb.expiryDate BETWEEN :startDate AND :endDate " +
            "AND mb.quantityAvailable > 0 AND mb.isActive = true")
    List<MedicineBatch> findExpiringBatches(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    @Query("SELECT mb FROM MedicineBatch mb WHERE mb.expiryDate < :currentDate " +
            "AND mb.isExpired = false AND mb.isActive = true")
    List<MedicineBatch> findExpiredBatches(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT mb FROM MedicineBatch mb WHERE mb.medicine.id = :medicineId " +
            "AND mb.quantityAvailable > 0 AND mb.isActive = true AND mb.isExpired = false " +
            "ORDER BY mb.expiryDate ASC, mb.createdAt ASC")
    List<MedicineBatch> findAvailableBatchesByMedicineIdFIFO(@Param("medicineId") Long medicineId);
}