package com.hospital.hms.module.lab.service;

import com.hospital.hms.module.lab.entity.LabResult;
import com.hospital.hms.module.lab.entity.LabResultParameter;
import com.hospital.hms.module.lab.repository.LabResultParameterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CriticalValueAlertService {

    private final LabResultParameterRepository labResultParameterRepository;

    /**
     * Check if a parameter value is critical based on defined ranges
     */
    public boolean isCriticalValue(String parameterName, String value, String criticalLow, String criticalHigh) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        try {
            double numericValue = Double.parseDouble(value.trim());
            
            if (criticalLow != null && !criticalLow.trim().isEmpty()) {
                double lowThreshold = Double.parseDouble(criticalLow.trim());
                if (numericValue < lowThreshold) {
                    return true;
                }
            }
            
            if (criticalHigh != null && !criticalHigh.trim().isEmpty()) {
                double highThreshold = Double.parseDouble(criticalHigh.trim());
                if (numericValue > highThreshold) {
                    return true;
                }
            }
        } catch (NumberFormatException e) {
            log.debug("Non-numeric value for parameter {}: {}", parameterName, value);
            return false;
        }

        return false;
    }

    /**
     * Check if a parameter value is abnormal based on normal range
     */
    public boolean isAbnormalValue(String value, String normalRange) {
        if (value == null || normalRange == null || value.trim().isEmpty() || normalRange.trim().isEmpty()) {
            return false;
        }

        try {
            double numericValue = Double.parseDouble(value.trim());
            
            // Parse normal range (e.g., "10-20", "<10", ">20", "10.5-20.5")
            normalRange = normalRange.trim();
            
            if (normalRange.startsWith("<")) {
                double threshold = Double.parseDouble(normalRange.substring(1).trim());
                return numericValue >= threshold;
            } else if (normalRange.startsWith(">")) {
                double threshold = Double.parseDouble(normalRange.substring(1).trim());
                return numericValue <= threshold;
            } else if (normalRange.contains("-")) {
                String[] parts = normalRange.split("-");
                if (parts.length == 2) {
                    double low = Double.parseDouble(parts[0].trim());
                    double high = Double.parseDouble(parts[1].trim());
                    return numericValue < low || numericValue > high;
                }
            }
        } catch (NumberFormatException e) {
            log.debug("Could not parse value or range: {} / {}", value, normalRange);
        }

        return false;
    }

    /**
     * Get all critical parameters for a lab result
     */
    public List<LabResultParameter> getCriticalParameters(Long labResultId) {
        List<LabResultParameter> allParameters = labResultParameterRepository.findByLabResultId(labResultId);
        List<LabResultParameter> criticalParams = new ArrayList<>();
        
        for (LabResultParameter param : allParameters) {
            if (Boolean.TRUE.equals(param.getIsCritical())) {
                criticalParams.add(param);
            }
        }
        
        return criticalParams;
    }

    /**
     * Generate alert message for critical values
     */
    public String generateCriticalAlertMessage(LabResult labResult) {
        List<LabResultParameter> criticalParams = getCriticalParameters(labResult.getId());
        
        if (criticalParams.isEmpty()) {
            return null;
        }

        StringBuilder message = new StringBuilder();
        message.append("CRITICAL VALUES DETECTED for Order: ")
               .append(labResult.getLabOrderItem().getLabOrder().getOrderNumber())
               .append("\n");
        message.append("Patient: ")
               .append(labResult.getLabOrderItem().getLabOrder().getPatient().getFirstName())
               .append(" ")
               .append(labResult.getLabOrderItem().getLabOrder().getPatient().getLastName())
               .append(" (UHID: ")
               .append(labResult.getLabOrderItem().getLabOrder().getPatient().getUhid())
               .append(")\n");
        message.append("Test: ")
               .append(labResult.getLabOrderItem().getTestTemplate().getTestName())
               .append("\n\n");
        message.append("Critical Parameters:\n");
        
        for (LabResultParameter param : criticalParams) {
            message.append("- ")
                   .append(param.getParameterName())
                   .append(": ")
                   .append(param.getValue())
                   .append(" ")
                   .append(param.getUnit() != null ? param.getUnit() : "")
                   .append(" (Normal: ")
                   .append(param.getNormalRange() != null ? param.getNormalRange() : "N/A")
                   .append(")\n");
        }

        return message.toString();
    }

    /**
     * Log critical value alert
     */
    public void logCriticalAlert(LabResult labResult) {
        String alertMessage = generateCriticalAlertMessage(labResult);
        if (alertMessage != null) {
            log.warn("CRITICAL VALUE ALERT:\n{}", alertMessage);
            // In a real system, this would:
            // 1. Send email/SMS to ordering physician
            // 2. Create notification in system
            // 3. Log to audit trail
            // 4. Trigger workflow for immediate review
        }
    }
}
