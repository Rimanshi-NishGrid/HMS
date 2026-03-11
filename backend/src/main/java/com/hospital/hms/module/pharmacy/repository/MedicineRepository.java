package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByIsActive(Boolean isActive);

    boolean existsByMedicineCode(String medicineCode);
    
    long countByMedicineCodeStartingWith(String prefix);

    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
            "(LOWER(m.medicineName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(m.genericName) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Medicine> searchMedicines(@Param("search") String search);

    List<Medicine> findByCategory(String category);
    
    List<Medicine> findByIsActiveAndAvailableQuantityGreaterThan(Boolean isActive, Integer quantity);
}