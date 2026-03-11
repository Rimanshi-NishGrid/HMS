package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PharmacyIncome;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PharmacyIncomeRepository extends JpaRepository<PharmacyIncome, Long> {

    List<PharmacyIncome> findAllByOrderByIncomeDateDesc();

    List<PharmacyIncome> findByIncomeDateBetweenOrderByIncomeDateDesc(LocalDate startDate, LocalDate endDate);

    List<PharmacyIncome> findByIncomeCategoryOrderByIncomeDateDesc(String category);

    @Query("SELECT SUM(i.amount) FROM PharmacyIncome i WHERE i.incomeDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalIncomeByDateRange(LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(i.amount) FROM PharmacyIncome i WHERE i.incomeDate = :date")
    BigDecimal getTotalIncomeByDate(LocalDate date);

    @Query("SELECT i.incomeCategory, SUM(i.amount) FROM PharmacyIncome i WHERE i.incomeDate BETWEEN :startDate AND :endDate GROUP BY i.incomeCategory")
    List<Object[]> getIncomeByCategoryAndDateRange(LocalDate startDate, LocalDate endDate);
}
