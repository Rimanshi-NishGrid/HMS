package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.BackupStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BackupStockRepository extends JpaRepository<BackupStock, Long> {
    
    List<BackupStock> findByMedicineIdAndIsActiveTrue(Long medicineId);
    
    Optional<BackupStock> findByMedicineIdAndBatchNumberAndIsActiveTrue(Long medicineId, String batchNumber);
    
    boolean existsByMedicineIdAndIsActiveTrue(Long medicineId);
    
    @Query("SELECT bs FROM BackupStock bs WHERE bs.medicine.id = :medicineId AND bs.isActive = true ORDER BY bs.expiryDate ASC")
    List<BackupStock> findByMedicineIdOrderByExpiryDate(Long medicineId);
    
    @Query("SELECT SUM(bs.quantity) FROM BackupStock bs WHERE bs.medicine.id = :medicineId AND bs.isActive = true")
    Integer getTotalQuantityByMedicineId(Long medicineId);
}
