package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.pharmacy.dto.PurchaseOrderRequest;
import com.hospital.hms.module.pharmacy.dto.VendorDto;
import com.hospital.hms.module.pharmacy.entity.PurchaseOrder;
import com.hospital.hms.module.pharmacy.service.VendorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/vendors")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class VendorController {

    private final VendorService vendorService;

    @PostMapping
    public ResponseEntity<ApiResponse<VendorDto>> createVendor(
            @RequestParam Long userId,
            @RequestParam Long hospitalId,
            @Valid @RequestBody VendorDto dto) {
        try {
            VendorDto response = vendorService.createVendor(userId, hospitalId, dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Vendor created successfully", response));
        } catch (RuntimeException e) {
            log.error("Vendor creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VendorDto>>> getAllVendors() {
        List<VendorDto> vendors = vendorService.getAllActiveVendors();
        return ResponseEntity.ok(ApiResponse.success("Vendors retrieved", vendors));
    }

    @GetMapping("/next-code")
    public ResponseEntity<ApiResponse<String>> getNextVendorCode(@RequestParam Long hospitalId) {
        try {
            String nextCode = vendorService.getNextVendorCode(hospitalId);
            return ResponseEntity.ok(ApiResponse.success("Next code generated", nextCode));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<VendorDto>>> getAllActiveVendors() {
        List<VendorDto> vendors = vendorService.getAllActiveVendors();
        return ResponseEntity.ok(ApiResponse.success("Active vendors retrieved", vendors));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VendorDto>> getVendorById(@PathVariable Long id) {
        try {
            VendorDto response = vendorService.getVendorById(id);
            return ResponseEntity.ok(ApiResponse.success("Vendor found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VendorDto>> updateVendor(
            @PathVariable Long id,
            @RequestParam Long userId,
            @Valid @RequestBody VendorDto dto) {
        try {
            VendorDto response = vendorService.updateVendor(userId, id, dto);
            return ResponseEntity.ok(ApiResponse.success("Vendor updated", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/purchase-orders")
    public ResponseEntity<ApiResponse<PurchaseOrder>> createPurchaseOrder(
            @RequestParam Long userId,
            @Valid @RequestBody PurchaseOrderRequest request) {
        try {
            PurchaseOrder po = vendorService.createPurchaseOrder(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Purchase order created successfully", po));
        } catch (RuntimeException e) {
            log.error("PO creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/purchase-orders/status/{status}")
    public ResponseEntity<ApiResponse<List<PurchaseOrder>>> getPurchaseOrdersByStatus(
            @PathVariable String status) {
        List<PurchaseOrder> orders = vendorService.getPurchaseOrdersByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Purchase orders retrieved", orders));
    }

    @PatchMapping("/purchase-orders/{poId}/approve")
    public ResponseEntity<ApiResponse<PurchaseOrder>> approvePurchaseOrder(
            @PathVariable Long poId,
            @RequestParam Long userId) {
        try {
            PurchaseOrder po = vendorService.approvePurchaseOrder(userId, poId);
            return ResponseEntity.ok(ApiResponse.success("Purchase order approved", po));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}