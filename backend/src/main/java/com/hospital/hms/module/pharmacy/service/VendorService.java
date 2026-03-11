package com.hospital.hms.module.pharmacy.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.common.service.CodeGenerationService;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.pharmacy.dto.PurchaseOrderRequest;
import com.hospital.hms.module.pharmacy.dto.VendorDto;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.entity.PurchaseOrder;
import com.hospital.hms.module.pharmacy.entity.Vendor;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import com.hospital.hms.module.pharmacy.repository.PurchaseOrderRepository;
import com.hospital.hms.module.pharmacy.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VendorService {

    private final VendorRepository vendorRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final CodeGenerationService codeGenerationService;

    @Transactional
    public VendorDto createVendor(Long userId, Long hospitalId, VendorDto dto) {
        log.info("Creating vendor: {}", dto.getVendorName());

        // Auto-generate vendor code
        String vendorCode = codeGenerationService.generateVendorCode(hospitalId);

        Vendor vendor = Vendor.builder()
                .vendorCode(vendorCode)
                .vendorName(dto.getVendorName())
                .contactPerson(dto.getContactPerson())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .pincode(dto.getPincode())
                .gstNumber(dto.getGstNumber())
                .drugLicenseNumber(dto.getDrugLicenseNumber())
                .paymentTerms(dto.getPaymentTerms())
                .creditDays(dto.getCreditDays())
                .isActive(dto.getIsActive())
                .notes(dto.getNotes())
                .build();

        Vendor saved = vendorRepository.save(vendor);
        log.info("Vendor created with code: {}", vendorCode);

        return mapToDto(saved);
    }

    public List<VendorDto> getAllActiveVendors() {
        return vendorRepository.findByIsActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public VendorDto getVendorById(Long id) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        return mapToDto(vendor);
    }

    @Transactional
    public VendorDto updateVendor(Long userId, Long id, VendorDto dto) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        vendor.setVendorName(dto.getVendorName());
        vendor.setContactPerson(dto.getContactPerson());
        vendor.setPhone(dto.getPhone());
        vendor.setEmail(dto.getEmail());
        vendor.setAddress(dto.getAddress());
        vendor.setCity(dto.getCity());
        vendor.setState(dto.getState());
        vendor.setPincode(dto.getPincode());
        vendor.setGstNumber(dto.getGstNumber());
        vendor.setDrugLicenseNumber(dto.getDrugLicenseNumber());
        vendor.setPaymentTerms(dto.getPaymentTerms());
        vendor.setCreditDays(dto.getCreditDays());
        vendor.setIsActive(dto.getIsActive());
        vendor.setNotes(dto.getNotes());

        Vendor updated = vendorRepository.save(vendor);
        log.info("Vendor updated: {}", updated.getVendorCode());

        return mapToDto(updated);
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(Long userId, PurchaseOrderRequest request) {
        log.info("Creating purchase order for medicine: {}", request.getMedicineId());

        // Validate access
        authorizationService.validateAccess(userId, "CREATE", "PHARMACY");

        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        User createdBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BigDecimal totalAmount = request.getUnitPrice()
                .multiply(BigDecimal.valueOf(request.getQuantityOrdered()));

        String poNumber = generatePONumber();

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber(poNumber)
                .vendor(vendor)
                .poDate(request.getPoDate())
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .medicine(medicine)
                .quantityOrdered(request.getQuantityOrdered())
                .quantityReceived(0)
                .unitPrice(request.getUnitPrice())
                .totalAmount(totalAmount)
                .status("PENDING")
                .createdBy(createdBy)
                .notes(request.getNotes())
                .build();

        PurchaseOrder saved = purchaseOrderRepository.save(po);
        log.info("Purchase order created: {}", poNumber);

        return saved;
    }

    public List<PurchaseOrder> getPurchaseOrdersByStatus(String status) {
        return purchaseOrderRepository.findByStatus(status);
    }

    @Transactional
    public PurchaseOrder approvePurchaseOrder(Long userId, Long poId) {
        // Validate access (only Super Admin or authorized user)
        authorizationService.validateAccess(userId, "UPDATE", "PHARMACY");

        PurchaseOrder po = purchaseOrderRepository.findById(poId)
                .orElseThrow(() -> new RuntimeException("Purchase order not found"));

        if (!po.getStatus().equals("PENDING")) {
            throw new RuntimeException("Only pending orders can be approved");
        }

        User approvedBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        po.setStatus("APPROVED");
        po.setApprovedBy(approvedBy);
        po.setApprovedAt(java.time.LocalDate.now());

        PurchaseOrder updated = purchaseOrderRepository.save(po);
        log.info("Purchase order approved: {}", po.getPoNumber());

        return updated;
    }

    public String getNextVendorCode(Long hospitalId) {
        return codeGenerationService.generateVendorCode(hospitalId);
    }

    private String generatePONumber() {
        Long count = purchaseOrderRepository.countAll();
        return String.format("PO-%06d", count + 1);
    }

    private VendorDto mapToDto(Vendor vendor) {
        return VendorDto.builder()
                .id(vendor.getId())
                .vendorCode(vendor.getVendorCode())
                .vendorName(vendor.getVendorName())
                .contactPerson(vendor.getContactPerson())
                .phone(vendor.getPhone())
                .email(vendor.getEmail())
                .address(vendor.getAddress())
                .city(vendor.getCity())
                .state(vendor.getState())
                .pincode(vendor.getPincode())
                .gstNumber(vendor.getGstNumber())
                .drugLicenseNumber(vendor.getDrugLicenseNumber())
                .paymentTerms(vendor.getPaymentTerms())
                .creditDays(vendor.getCreditDays())
                .isActive(vendor.getIsActive())
                .notes(vendor.getNotes())
                .build();
    }
}