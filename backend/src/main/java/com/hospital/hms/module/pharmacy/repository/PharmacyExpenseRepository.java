package com.hospital.hms.module.pharmacy.repository;

import com.hospital.hms.module.pharmacy.entity.PharmacyExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PharmacyExpenseRepository extends JpaRepository<PharmacyExpense, Long> {

    List<PharmacyExpense> findAllByOrderByExpenseDateDesc();

    List<PharmacyExpense> findByExpenseDateBetweenOrderByExpenseDateDesc(LocalDate startDate, LocalDate endDate);

    List<PharmacyExpense> findByExpenseCategoryOrderByExpenseDateDesc(String category);

    @Query("SELECT SUM(e.amount) FROM PharmacyExpense e WHERE e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalExpenseByDateRange(LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(e.amount) FROM PharmacyExpense e WHERE e.expenseDate = :date")
    BigDecimal getTotalExpenseByDate(LocalDate date);

    @Query("SELECT e.expenseCategory, SUM(e.amount) FROM PharmacyExpense e WHERE e.expenseDate BETWEEN :startDate AND :endDate GROUP BY e.expenseCategory")
    List<Object[]> getExpenseByCategoryAndDateRange(LocalDate startDate, LocalDate endDate);
}
