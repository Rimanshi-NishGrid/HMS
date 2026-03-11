package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.pharmacy.dto.CustomerReturnRequest;
import com.hospital.hms.module.pharmacy.dto.CustomerReturnResponse;
import com.hospital.hms.module.pharmacy.entity.CustomerReturn;
import com.hospital.hms.module.pharmacy.entity.CustomerReturnItem;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.repository.CustomerReturnRepository;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerReturnService {

    private final CustomerReturnRepository customerReturnRepository;
    private final MedicineRepository medicineRepository;

    @Transactional
    public CustomerReturnResponse createCustomerReturn(CustomerReturnRequest request) {
        log.info("Creating customer return for customer: {}", request.getCustomerName());
        
        // For now, we'll use a placeholder user ID. In a real implementation, 
        // you would get this from the security context
        User currentUser = new User();
        currentUser.setId(1L); // Placeholder - should be from security context
        
        // Generate return number using a simple format
        String returnNumber = "CR" + System.currentTimeMillis();
        
        // Create customer return entity
        CustomerReturn customerReturn = CustomerReturn.builder()
                .returnNumber(returnNumber)
                .billNumber(request.getBillNumber())
                .prescriptionNumber(request.getPrescriptionNumber())
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .purchaseDate(request.getPurchaseDate())
                .returnDate(request.getReturnDate() != null ? request.getReturnDate() : LocalDate.now())
                .refundAmount(request.getRefundAmount())
                .refundMode(request.getRefundMode())
                .returnReason(request.getReason())
                .notes(request.getNotes())
                .processedBy(currentUser)
                .status("PROCESSED")
                .build();
        
        // Create return items
        List<CustomerReturnItem> items = request.getItems().stream()
                .map(itemRequest -> {
                    Medicine medicine = medicineRepository.findById(itemRequest.getMedicineId())
                            .orElseThrow(() -> new RuntimeException("Medicine not found with ID: " + itemRequest.getMedicineId()));
                    
                    // Calculate amounts
                    BigDecimal baseAmount = itemRequest.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                    BigDecimal discount = itemRequest.getDiscount() != null ? itemRequest.getDiscount() : BigDecimal.ZERO;
                    BigDecimal afterDiscount = baseAmount.subtract(discount);
                    BigDecimal gstPercentage = itemRequest.getGstPercentage() != null ? itemRequest.getGstPercentage() : BigDecimal.valueOf(18);
                    BigDecimal gstAmount = afterDiscount.multiply(gstPercentage).divide(BigDecimal.valueOf(100));
                    BigDecimal totalAmount = afterDiscount.add(gstAmount);
                    
                    return CustomerReturnItem.builder()
                            .customerReturn(customerReturn)
                            .medicine(medicine)
                            .quantity(itemRequest.getQuantity())
                            .price(itemRequest.getPrice())
                            .discount(discount)
                            .gstPercentage(gstPercentage)
                            .gstAmount(gstAmount)
                            .totalAmount(totalAmount)
                            .build();
                })
                .collect(Collectors.toList());
        
        customerReturn.setItems(items);
        
        // Save customer return
        CustomerReturn savedReturn = customerReturnRepository.save(customerReturn);
        
        log.info("Customer return created successfully with number: {}", returnNumber);
        return mapToResponse(savedReturn);
    }

    public Page<CustomerReturnResponse> getAllCustomerReturns(Pageable pageable) {
        return customerReturnRepository.findAllOrderByReturnDateDesc(pageable)
                .map(this::mapToResponse);
    }

    public CustomerReturnResponse getCustomerReturnById(Long id) {
        CustomerReturn customerReturn = customerReturnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer return not found with ID: " + id));
        return mapToResponse(customerReturn);
    }

    public CustomerReturnResponse getCustomerReturnByNumber(String returnNumber) {
        CustomerReturn customerReturn = customerReturnRepository.findByReturnNumber(returnNumber)
                .orElseThrow(() -> new RuntimeException("Customer return not found with number: " + returnNumber));
        return mapToResponse(customerReturn);
    }

    public List<CustomerReturnResponse> getCustomerReturnsByDateRange(LocalDate startDate, LocalDate endDate) {
        return customerReturnRepository.findByReturnDateBetween(startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Page<CustomerReturnResponse> searchCustomerReturnsByCustomerName(String customerName, Pageable pageable) {
        return customerReturnRepository.findByCustomerNameContaining(customerName, pageable)
                .map(this::mapToResponse);
    }

    private CustomerReturnResponse mapToResponse(CustomerReturn customerReturn) {
        List<CustomerReturnResponse.CustomerReturnItemResponse> itemResponses = customerReturn.getItems().stream()
                .map(item -> CustomerReturnResponse.CustomerReturnItemResponse.builder()
                        .id(item.getId())
                        .medicineName(item.getMedicine().getMedicineName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .discount(item.getDiscount())
                        .gstPercentage(item.getGstPercentage())
                        .gstAmount(item.getGstAmount())
                        .totalAmount(item.getTotalAmount())
                        .build())
                .collect(Collectors.toList());

        return CustomerReturnResponse.builder()
                .id(customerReturn.getId())
                .returnNumber(customerReturn.getReturnNumber())
                .billNumber(customerReturn.getBillNumber())
                .prescriptionNumber(customerReturn.getPrescriptionNumber())
                .customerName(customerReturn.getCustomerName())
                .customerPhone(customerReturn.getCustomerPhone())
                .purchaseDate(customerReturn.getPurchaseDate())
                .returnDate(customerReturn.getReturnDate())
                .refundAmount(customerReturn.getRefundAmount())
                .refundMode(customerReturn.getRefundMode())
                .returnReason(customerReturn.getReturnReason())
                .notes(customerReturn.getNotes())
                .status(customerReturn.getStatus())
                .processedByName(customerReturn.getProcessedBy().getFirstName() + " " + customerReturn.getProcessedBy().getLastName())
                .createdAt(customerReturn.getCreatedAt())
                .items(itemResponses)
                .build();
    }
}