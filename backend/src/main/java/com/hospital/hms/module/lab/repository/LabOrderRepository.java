package com.hospital.hms.module.lab.repository;

import com.hospital.hms.module.lab.entity.LabOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabOrderRepository extends JpaRepository<LabOrder, Long> {

    Optional<LabOrder> findByOrderNumber(String orderNumber);

    List<LabOrder> findByPatientId(Long patientId);
    
    List<LabOrder> findByPatientIdOrderByOrderDateDesc(Long patientId);

    List<LabOrder> findByOrderedByIdOrderByOrderDateDesc(Long orderedById);

    List<LabOrder> findByStatus(String status);
    
    List<LabOrder> findByOrderDate(LocalDate date);

    List<LabOrder> findByOrderDateBetween(LocalDate startDate, LocalDate endDate);
    
    Long countByOrderDate(LocalDate date);

    @Query("SELECT COUNT(lo) FROM LabOrder lo")
    Long countAll();

    @Query("SELECT lo FROM LabOrder lo WHERE lo.orderDate = :date " +
            "AND lo.status IN ('ORDERED', 'COLLECTED', 'IN_PROGRESS')")
    List<LabOrder> findPendingOrdersByDate(@Param("date") LocalDate date);
}