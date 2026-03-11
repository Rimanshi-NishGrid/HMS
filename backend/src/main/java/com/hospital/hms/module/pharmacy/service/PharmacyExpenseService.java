package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.ExpenseRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacyExpense;
import com.hospital.hms.module.pharmacy.repository.PharmacyExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PharmacyExpenseService {

    private final PharmacyExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Transactional
    public PharmacyExpense createExpense(ExpenseRequest request) {
        User currentUser = getCurrentUser();

        String expenseNumber = generateExpenseNumber();

        PharmacyExpense expense = PharmacyExpense.builder()
                .expenseNumber(expenseNumber)
                .expenseCategory(request.getExpenseCategory())
                .title(request.getTitle())
                .amount(request.getAmount())
                .expenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDate.now())
                .paymentMode(request.getPaymentMode())
                .referenceNumber(request.getReferenceNumber())
                .description(request.getDescription())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .build();

        return expenseRepository.save(expense);
    }

    public List<PharmacyExpense> getAllExpenses() {
        return expenseRepository.findAllByOrderByExpenseDateDesc();
    }

    public PharmacyExpense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    public List<PharmacyExpense> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDesc(startDate, endDate);
    }

    public List<PharmacyExpense> getExpensesByCategory(String category) {
        return expenseRepository.findByExpenseCategoryOrderByExpenseDateDesc(category);
    }

    public BigDecimal getTotalExpenseByDateRange(LocalDate startDate, LocalDate endDate) {
        BigDecimal total = expenseRepository.getTotalExpenseByDateRange(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalExpenseByDate(LocalDate date) {
        BigDecimal total = expenseRepository.getTotalExpenseByDate(date);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional
    public PharmacyExpense updateExpense(Long id, ExpenseRequest request) {
        PharmacyExpense expense = getExpenseById(id);

        expense.setExpenseCategory(request.getExpenseCategory());
        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setPaymentMode(request.getPaymentMode());
        expense.setReferenceNumber(request.getReferenceNumber());
        expense.setDescription(request.getDescription());
        expense.setNotes(request.getNotes());

        return expenseRepository.save(expense);
    }

    @Transactional
    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }

    private String generateExpenseNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = expenseRepository.count() + 1;
        return "EXP-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
