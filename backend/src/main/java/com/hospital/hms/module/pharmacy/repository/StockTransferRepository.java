package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.StockTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {
    
    List<StockTransfer> findByMedicineIdOrderByTransferDateDesc(Long medicineId);
    
    @Query("SELECT st FROM StockTransfer st WHERE st.transferDate BETWEEN :startDate AND :endDate ORDER BY st.transferDate DESC")
    List<StockTransfer> findByTransferDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<StockTransfer> findByTransferredByIdOrderByTransferDateDesc(Long userId);
}
