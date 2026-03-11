package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.SalesReturnRequest;
import com.hospital.hms.module.pharmacy.entity.*;
import com.hospital.hms.module.pharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalesReturnService {

    private final SalesReturnRepository salesReturnRepository;
    private final DispensingRepository dispensingRepository;
    private final PharmacyCustomerRepository customerRepository;
    private final MedicineRepository medicineRepository;
    private final CounterStockRepository counterStockRepository;
    private final UserRepository userRepository;

    @Transactional
    public SalesReturn createSalesReturn(SalesReturnRequest request) {
        User currentUser = getCurrentUser();

        // Validate dispensing record
        Dispensing dispensing = null;
        if (request.getDispensingId() != null) {
            dispensing = dispensingRepository.findById(request.getDispensingId())
                    .orElseThrow(() -> new RuntimeException("Dispensing record not found"));
        }

        // Validate customer if provided
        PharmacyCustomer customer = null;
        if (request.getCustomerId() != null) {
            customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
        }

        // Generate return number
        String returnNumber = generateReturnNumber();

        // Create sales return
        SalesReturn salesReturn = SalesReturn.builder()
                .returnNumber(returnNumber)
                .originalDispensing(dispensing)
                .customerName(request.getCustomerName())
                .returnDate(request.getReturnDate() != null ? request.getReturnDate() : LocalDate.now())
                .refundAmount(request.getRefundAmount() != null ? request.getRefundAmount() : BigDecimal.ZERO)
                .refundMode(request.getRefundMode())
                .returnReason(request.getReason())
                .notes(request.getNotes())
                .processedBy(currentUser)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Process each item
        for (var itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            BigDecimal itemTotal = itemReq.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            SalesReturnItem returnItem = SalesReturnItem.builder()
                    .salesReturn(salesReturn)
                    .medicine(medicine)
                    .returnQuantity(itemReq.getQuantity())
                    .unitPrice(itemReq.getPrice())
                    .returnAmount(itemTotal)
                    .returnReason(itemReq.getReason())
                    .build();

            salesReturn.getItems().add(returnItem);
            totalAmount = totalAmount.add(itemTotal);

            // Add stock back to counter
            addStockToCounter(medicine, itemReq.getBatchNumber(), itemReq.getQuantity());
        }

        salesReturn.setTotalReturnAmount(totalAmount);

        // Update customer balance if applicable
        if (customer != null && request.getRefundAmount() != null) {
            BigDecimal currentBalance = customer.getBalance();
            customer.setBalance(currentBalance.subtract(request.getRefundAmount()));
            customerRepository.save(customer);
        }

        return salesReturnRepository.save(salesReturn);
    }

    private void addStockToCounter(Medicine medicine, String batchNumber, Integer quantity) {
        // Find existing counter stock with same batch
        Optional<CounterStock> stockOpt = counterStockRepository
                .findByMedicineIdAndBatchNumberAndIsActiveTrue(medicine.getId(), batchNumber);

        if (stockOpt.isPresent()) {
            // Add to existing stock
            CounterStock stock = stockOpt.get();
            stock.setQuantity(stock.getQuantity() + quantity);
            counterStockRepository.save(stock);
        } else {
            // Create new counter stock entry
            CounterStock newStock = CounterStock.builder()
                    .medicine(medicine)
                    .batchNumber(batchNumber)
                    .quantity(quantity)
                    .isActive(true)
                    .build();
            counterStockRepository.save(newStock);
        }
    }

    public List<SalesReturn> getAllSalesReturns() {
        return salesReturnRepository.findAll();
    }

    public SalesReturn getSalesReturnById(Long id) {
        return salesReturnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sales return not found"));
    }

    public List<SalesReturn> getSalesReturnsByDispensing(Long dispensingId) {
        return salesReturnRepository.findByOriginalDispensingId(dispensingId);
    }

    public List<SalesReturn> getSalesReturnsByCustomer(Long customerId) {
        return salesReturnRepository.findByCustomerNameContainingIgnoreCase("");
    }

    public List<SalesReturn> getSalesReturnsByDateRange(LocalDate startDate, LocalDate endDate) {
        return salesReturnRepository.findByReturnDateBetween(startDate, endDate);
    }

    private String generateReturnNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = salesReturnRepository.countAll() + 1;
        return "SR-" + timestamp + "-" + String.format("%04d", count);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
