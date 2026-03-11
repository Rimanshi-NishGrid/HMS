package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PurchaseReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseReturnRepository extends JpaRepository<PurchaseReturn, Long> {

    Optional<PurchaseReturn> findByReturnNumber(String returnNumber);

    List<PurchaseReturn> findByVendorId(Long vendorId);

    List<PurchaseReturn> findByReturnDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(pr) FROM PurchaseReturn pr")
    Long countAll();

    @Query("SELECT pr FROM PurchaseReturn pr WHERE pr.returnDate = :date")
    List<PurchaseReturn> findByReturnDate(@Param("date") LocalDate date);
}