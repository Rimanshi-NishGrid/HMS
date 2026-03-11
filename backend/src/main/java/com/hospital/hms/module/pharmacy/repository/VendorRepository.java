package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {

    Optional<Vendor> findByVendorCode(String vendorCode);
    
    long countByVendorCodeStartingWith(String prefix);

    List<Vendor> findByIsActiveTrue();

    List<Vendor> findByVendorNameContainingIgnoreCase(String vendorName);
}