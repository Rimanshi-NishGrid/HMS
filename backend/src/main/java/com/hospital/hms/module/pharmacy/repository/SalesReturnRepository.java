package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.SalesReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesReturnRepository extends JpaRepository<SalesReturn, Long> {

    Optional<SalesReturn> findByReturnNumber(String returnNumber);

    List<SalesReturn> findByOriginalDispensingId(Long dispensingId);

    List<SalesReturn> findByReturnDateBetween(LocalDate startDate, LocalDate endDate);

    List<SalesReturn> findByCustomerNameContainingIgnoreCase(String customerName);

    @Query("SELECT COUNT(sr) FROM SalesReturn sr")
    Long countAll();

    @Query("SELECT sr FROM SalesReturn sr WHERE sr.returnDate = :date")
    List<SalesReturn> findByReturnDate(@Param("date") LocalDate date);
}