package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    List<StockTransaction> findByMedicineId(Long medicineId);

    List<StockTransaction> findByTransactionType(String transactionType);

    List<StockTransaction> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT COUNT(st) FROM StockTransaction st")
    Long countAll();

    @Query("SELECT st FROM StockTransaction st WHERE st.medicine.id = :medicineId " +
            "ORDER BY st.transactionDate DESC")
    List<StockTransaction> findRecentTransactionsByMedicine(@Param("medicineId") Long medicineId);
}