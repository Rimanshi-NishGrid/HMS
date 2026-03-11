package com.hospital.hms.module.admin.repository;

import com.hospital.hms.module.admin.entity.DeletionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeletionRequestRepository extends JpaRepository<DeletionRequest, Long> {

    Optional<DeletionRequest> findByRequestNumber(String requestNumber);

    List<DeletionRequest> findByStatus(String status);

    List<DeletionRequest> findByRequestedBy_Id(Long userId);

    List<DeletionRequest> findByEntityTypeAndEntityId(String entityType, Long entityId);

    @Query("SELECT dr FROM DeletionRequest dr " +
            "WHERE dr.status = 'PENDING' " +
            "ORDER BY dr.requestDate DESC")
    List<DeletionRequest> findAllPendingRequests();

    @Query("SELECT COUNT(dr) FROM DeletionRequest dr WHERE dr.status = 'PENDING'")
    Long countPendingRequests();

    @Query("SELECT COUNT(dr) FROM DeletionRequest dr")
    Long countAll();
}
