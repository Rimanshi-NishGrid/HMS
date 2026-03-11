package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.IncomeRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacyIncome;
import com.hospital.hms.module.pharmacy.repository.PharmacyIncomeRepository;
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
public class PharmacyIncomeService {

    private final PharmacyIncomeRepository incomeRepository;
    private final UserRepository userRepository;

    @Transactional
    public PharmacyIncome createIncome(IncomeRequest request) {
        User currentUser = getCurrentUser();

        String incomeNumber = generateIncomeNumber();

        PharmacyIncome income = PharmacyIncome.builder()
                .incomeNumber(incomeNumber)
                .incomeCategory(request.getIncomeCategory())
                .title(request.getTitle())
                .amount(request.getAmount())
                .incomeDate(request.getIncomeDate() != null ? request.getIncomeDate() : LocalDate.now())
                .paymentMode(request.getPaymentMode())
                .referenceNumber(request.getReferenceNumber())
                .description(request.getDescription())
                .notes(request.getNotes())
                .createdBy(currentUser)
                .build();

        return incomeRepository.save(income);
    }

    public List<PharmacyIncome> getAllIncome() {
        return incomeRepository.findAllByOrderByIncomeDateDesc();
    }

    public PharmacyIncome getIncomeById(Long id) {
        return incomeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Income not found"));
    }

    public List<PharmacyIncome> getIncomeByDateRange(LocalDate startDate, LocalDate endDate) {
        return incomeRepository.findByIncomeDateBetweenOrderByIncomeDateDesc(startDate, endDate);
    }

    public List<PharmacyIncome> getIncomeByCategory(String category) {
        return incomeRepository.findByIncomeCategoryOrderByIncomeDateDesc(category);
    }

    public BigDecimal getTotalIncomeByDateRange(LocalDate startDate, LocalDate endDate) {
        BigDecimal total = incomeRepository.getTotalIncomeByDateRange(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalIncomeByDate(LocalDate date) {
        BigDecimal total = incomeRepository.getTotalIncomeByDate(date);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional
    public PharmacyIncome updateIncome(Long id, IncomeRequest request) {
        PharmacyIncome income = getIncomeById(id);

        income.setIncomeCategory(request.getIncomeCategory());
        income.setTitle(request.getTitle());
        income.setAmount(request.getAmount());
        income.setIncomeDate(request.getIncomeDate());
        income.setPaymentMode(request.getPaymentMode());
        income.setReferenceNumber(request.getReferenceNumber());
        income.setDescription(request.getDescription());
        income.setNotes(request.getNotes());

        return incomeRepository.save(income);
    }

    @Transactional
    public void deleteIncome(Long id) {
        incomeRepository.deleteById(id);
    }

    private String generateIncomeNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = incomeRepository.count() + 1;
        return "INC-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
