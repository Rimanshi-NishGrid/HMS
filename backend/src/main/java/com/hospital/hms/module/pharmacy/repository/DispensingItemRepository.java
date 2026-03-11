package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.DispensingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DispensingItemRepository extends JpaRepository<DispensingItem, Long> {

    List<DispensingItem> findByDispensingId(Long dispensingId);
}