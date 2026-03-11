package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PharmacySale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PharmacySaleRepository extends JpaRepository<PharmacySale, Long> {
    
    Optional<PharmacySale> findBySaleNumber(String saleNumber);
    
    List<PharmacySale> findByPatientIdOrderBySaleDateDesc(Long patientId);
    
    List<PharmacySale> findByPatientCategoryOrderBySaleDateDesc(String patientCategory);
    
    @Query("SELECT ps FROM PharmacySale ps WHERE ps.saleDate BETWEEN :startDate AND :endDate ORDER BY ps.saleDate DESC")
    List<PharmacySale> findBySaleDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(ps) FROM PharmacySale ps WHERE ps.saleDate BETWEEN :startDate AND :endDate")
    Long countBySaleDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT SUM(ps.netAmount) FROM PharmacySale ps WHERE ps.saleDate BETWEEN :startDate AND :endDate")
    Double getTotalSalesBetween(LocalDateTime startDate, LocalDateTime endDate);
}
