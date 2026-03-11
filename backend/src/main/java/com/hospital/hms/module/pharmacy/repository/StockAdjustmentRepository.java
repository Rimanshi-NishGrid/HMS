package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.StockAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockAdjustmentRepository extends JpaRepository<StockAdjustment, Long> {
    
    Optional<StockAdjustment> findByAdjustmentNumber(String adjustmentNumber);
    
    List<StockAdjustment> findByMedicineIdOrderByAdjustmentDateDesc(Long medicineId);
    
    List<StockAdjustment> findByAdjustmentTypeOrderByAdjustmentDateDesc(String adjustmentType);
    
    List<StockAdjustment> findByStockLocationOrderByAdjustmentDateDesc(String stockLocation);
    
    List<StockAdjustment> findByAdjustmentDateBetweenOrderByAdjustmentDateDesc(LocalDateTime startDate, LocalDateTime endDate);
    
    List<StockAdjustment> findAllByOrderByAdjustmentDateDesc();
}
