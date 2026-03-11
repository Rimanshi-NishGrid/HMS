package com.hospital.hms.module.pharmacy.controller;

import com.hospital.hms.module.pharmacy.dto.PharmacyCustomerRequest;
import com.hospital.hms.module.pharmacy.entity.PharmacyCustomer;
import com.hospital.hms.module.pharmacy.service.PharmacyCustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/customers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PharmacyCustomerController {

    private final PharmacyCustomerService customerService;

    @PostMapping
    public ResponseEntity<PharmacyCustomer> createCustomer(@RequestBody PharmacyCustomerRequest request) {
        PharmacyCustomer customer = customerService.createCustomer(request);
        return ResponseEntity.ok(customer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PharmacyCustomer> updateCustomer(
            @PathVariable Long id,
            @RequestBody PharmacyCustomerRequest request) {
        PharmacyCustomer customer = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(customer);
    }

    @GetMapping
    public ResponseEntity<List<PharmacyCustomer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/active")
    public ResponseEntity<List<PharmacyCustomer>> getActiveCustomers() {
        return ResponseEntity.ok(customerService.getActiveCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PharmacyCustomer> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<PharmacyCustomer> getCustomerByPhone(@PathVariable String phone) {
        PharmacyCustomer customer = customerService.getCustomerByPhone(phone);
        if (customer != null) {
            return ResponseEntity.ok(customer);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<PharmacyCustomer>> searchCustomers(@RequestParam String term) {
        return ResponseEntity.ok(customerService.searchCustomers(term));
    }

    @GetMapping("/outstanding")
    public ResponseEntity<List<PharmacyCustomer>> getCustomersWithOutstanding() {
        return ResponseEntity.ok(customerService.getCustomersWithOutstanding());
    }

    @GetMapping("/exceeding-limit")
    public ResponseEntity<List<PharmacyCustomer>> getCustomersExceedingCreditLimit() {
        return ResponseEntity.ok(customerService.getCustomersExceedingCreditLimit());
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateCustomer(@PathVariable Long id) {
        customerService.deactivateCustomer(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activateCustomer(@PathVariable Long id) {
        customerService.activateCustomer(id);
        return ResponseEntity.ok().build();
    }
}
