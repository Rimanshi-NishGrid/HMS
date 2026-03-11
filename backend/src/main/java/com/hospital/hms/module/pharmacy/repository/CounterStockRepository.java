package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.CounterStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CounterStockRepository extends JpaRepository<CounterStock, Long> {
    
    List<CounterStock> findByMedicineIdAndIsActiveTrue(Long medicineId);
    
    Optional<CounterStock> findByMedicineIdAndBatchNumberAndIsActiveTrue(Long medicineId, String batchNumber);
    
    @Query("SELECT cs FROM CounterStock cs WHERE cs.medicine.id = :medicineId AND cs.isActive = true ORDER BY cs.expiryDate ASC")
    List<CounterStock> findByMedicineIdOrderByExpiryDate(Long medicineId);
    
    @Query("SELECT SUM(cs.quantity) FROM CounterStock cs WHERE cs.medicine.id = :medicineId AND cs.isActive = true")
    Integer getTotalQuantityByMedicineId(Long medicineId);
}
