package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PharmacyCustomer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PharmacyCustomerRepository extends JpaRepository<PharmacyCustomer, Long> {
    
    Optional<PharmacyCustomer> findByCustomerCode(String customerCode);
    
    Optional<PharmacyCustomer> findByPhone(String phone);
    
    List<PharmacyCustomer> findByIsActiveTrueOrderByCustomerNameAsc();
    
    List<PharmacyCustomer> findByCustomerNameContainingIgnoreCaseOrPhoneContaining(String name, String phone);
    
    @Query("SELECT c FROM PharmacyCustomer c WHERE c.balance > 0 AND c.isActive = true ORDER BY c.balance DESC")
    List<PharmacyCustomer> findCustomersWithOutstanding();
    
    @Query("SELECT c FROM PharmacyCustomer c WHERE c.balance > c.creditLimit AND c.isActive = true")
    List<PharmacyCustomer> findCustomersExceedingCreditLimit();
}
