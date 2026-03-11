package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PharmacySaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PharmacySaleItemRepository extends JpaRepository<PharmacySaleItem, Long> {
    
    List<PharmacySaleItem> findBySaleId(Long saleId);
    
    @Query("SELECT psi FROM PharmacySaleItem psi WHERE psi.sale.saleDate BETWEEN :startDate AND :endDate")
    List<PharmacySaleItem> findBySaleDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT psi.medicine.id, psi.medicine.medicineName, SUM(psi.quantity) as totalQty " +
           "FROM PharmacySaleItem psi WHERE psi.sale.saleDate BETWEEN :startDate AND :endDate " +
           "GROUP BY psi.medicine.id, psi.medicine.medicineName ORDER BY totalQty DESC")
    List<Object[]> findTopSellingMedicines(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT psi.medicine.id, psi.medicine.medicineName, SUM(psi.quantity) as totalQty " +
           "FROM PharmacySaleItem psi WHERE psi.sale.saleDate BETWEEN :startDate AND :endDate " +
           "GROUP BY psi.medicine.id, psi.medicine.medicineName ORDER BY totalQty ASC")
    List<Object[]> findLeastSellingMedicines(LocalDateTime startDate, LocalDateTime endDate);
}
