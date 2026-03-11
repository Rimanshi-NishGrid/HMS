package com.hospital.hms.module.ipd.repository;

import com.hospital.hms.module.ipd.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BedRepository extends JpaRepository<Bed, Long> {
    
    List<Bed> findByWardId(Long wardId);
    
    List<Bed> findByStatus(String status);
    
    List<Bed> findByWardIdAndStatus(Long wardId, String status);
    
    Optional<Bed> findByWardIdAndBedNumber(Long wardId, String bedNumber);
    
    @Query("SELECT COUNT(b) FROM Bed b WHERE b.ward.id = :wardId AND b.status = 'AVAILABLE'")
    Long countAvailableBedsByWard(Long wardId);
}