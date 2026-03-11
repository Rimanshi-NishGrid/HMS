package com.hospital.hms.module.lab.repository;

import com.hospital.hms.module.lab.entity.LabOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabOrderItemRepository extends JpaRepository<LabOrderItem, Long> {

    List<LabOrderItem> findByLabOrderId(Long labOrderId);

    List<LabOrderItem> findByStatus(String status);
}
