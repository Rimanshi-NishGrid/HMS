package com.hospital.hms.common.service;

import com.hospital.hms.module.hospital.entity.Hospital;
import com.hospital.hms.module.hospital.repository.HospitalRepository;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import com.hospital.hms.module.pharmacy.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Year;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeGenerationService {

    private final HospitalRepository hospitalRepository;
    private final MedicineRepository medicineRepository;
    private final VendorRepository vendorRepository;

    /**
     * Generate medicine code in format: XXX-MED-YYYY-NNNN
     * Example: YAS-MED-2026-0001
     */
    public String generateMedicineCode(Long hospitalId) {
        String prefix = getHospitalPrefix(hospitalId);
        int year = Year.now().getValue();
        
        // Get the count of medicines with this year's prefix
        String yearPrefix = prefix + "-MED-" + year + "-";
        long count = medicineRepository.countByMedicineCodeStartingWith(yearPrefix);
        
        // Increment and format with leading zeros
        String sequence = String.format("%04d", count + 1);
        
        String code = yearPrefix + sequence;
        log.info("Generated medicine code: {}", code);
        return code;
    }

    /**
     * Generate vendor code in format: XXX-VEN-YYYY-NNNN
     * Example: YAS-VEN-2026-0001
     */
    public String generateVendorCode(Long hospitalId) {
        String prefix = getHospitalPrefix(hospitalId);
        int year = Year.now().getValue();
        
        // Get the count of vendors with this year's prefix
        String yearPrefix = prefix + "-VEN-" + year + "-";
        long count = vendorRepository.countByVendorCodeStartingWith(yearPrefix);
        
        // Increment and format with leading zeros
        String sequence = String.format("%04d", count + 1);
        
        String code = yearPrefix + sequence;
        log.info("Generated vendor code: {}", code);
        return code;
    }

    /**
     * Extract first 3 letters from hospital name
     * Example: "YASHOKALA NARAYAN HEALTH CENTRE" -> "YAS"
     */
    private String getHospitalPrefix(Long hospitalId) {
        Hospital hospital = hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new RuntimeException("Hospital not found with id: " + hospitalId));
        
        String hospitalName = hospital.getHospitalName();
        if (hospitalName == null || hospitalName.trim().isEmpty()) {
            throw new RuntimeException("Hospital name is empty");
        }
        
        // Remove special characters and get first 3 letters
        String cleanName = hospitalName.replaceAll("[^A-Za-z]", "").toUpperCase();
        
        if (cleanName.length() < 3) {
            throw new RuntimeException("Hospital name too short to generate prefix");
        }
        
        return cleanName.substring(0, 3);
    }
}
