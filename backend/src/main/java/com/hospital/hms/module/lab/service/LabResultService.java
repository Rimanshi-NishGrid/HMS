package com.hospital.hms.module.lab.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.lab.dto.LabResultRequest;
import com.hospital.hms.module.lab.dto.LabResultResponse;
import com.hospital.hms.module.lab.entity.LabOrderItem;
import com.hospital.hms.module.lab.entity.LabResult;
import com.hospital.hms.module.lab.entity.LabResultParameter;
import com.hospital.hms.module.lab.repository.LabOrderItemRepository;
import com.hospital.hms.module.lab.repository.LabResultParameterRepository;
import com.hospital.hms.module.lab.repository.LabResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LabResultService {

    private final LabResultRepository labResultRepository;
    private final LabResultParameterRepository labResultParameterRepository;
    private final LabOrderItemRepository labOrderItemRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final CriticalValueAlertService criticalValueAlertService;

    @Transactional
    public LabResultResponse createLabResult(LabResultRequest request, Long userId) {
        log.info("Creating lab result for order item: {}", request.getLabOrderItemId());

        authorizationService.validateAccess(userId, "CREATE", "LAB");

        LabOrderItem labOrderItem = labOrderItemRepository.findById(request.getLabOrderItemId())
                .orElseThrow(() -> new RuntimeException("Lab order item not found"));

        User performedBy = userRepository.findById(request.getPerformedBy())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LabResult labResult = LabResult.builder()
                .labOrderItem(labOrderItem)
                .resultDate(request.getResultDate())
                .status("PENDING")
                .interpretation(request.getInterpretation())
                .notes(request.getRemarks())
                .performedBy(performedBy)
                .build();

        LabResult savedResult = labResultRepository.save(labResult);

        // Create result parameters
        for (LabResultRequest.ParameterDto paramDto : request.getParameters()) {
            // Check for critical values
            boolean isCritical = criticalValueAlertService.isCriticalValue(
                    paramDto.getParameterName(),
                    paramDto.getParameterValue(),
                    paramDto.getCriticalLow(),
                    paramDto.getCriticalHigh()
            );

            // Check for abnormal values
            boolean isAbnormal = paramDto.getIsAbnormal() != null ? paramDto.getIsAbnormal() :
                    criticalValueAlertService.isAbnormalValue(paramDto.getParameterValue(), paramDto.getNormalRange());

            LabResultParameter parameter = LabResultParameter.builder()
                    .labResult(savedResult)
                    .parameterName(paramDto.getParameterName())
                    .value(paramDto.getParameterValue())
                    .unit(paramDto.getUnit())
                    .normalRange(paramDto.getNormalRange())
                    .isAbnormal(isAbnormal)
                    .isCritical(isCritical)
                    .criticalLow(paramDto.getCriticalLow())
                    .criticalHigh(paramDto.getCriticalHigh())
                    .remarks(paramDto.getRemarks())
                    .build();

            labResultParameterRepository.save(parameter);
        }

        // Check for critical values and log alert
        criticalValueAlertService.logCriticalAlert(savedResult);

        // Update order item status
        labOrderItem.setStatus("COMPLETED");
        labOrderItemRepository.save(labOrderItem);

        log.info("Lab result created for order item: {}", labOrderItem.getId());
        return mapToResponse(savedResult);
    }

    public LabResultResponse getLabResultById(Long id, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        LabResult labResult = labResultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lab result not found"));
        return mapToResponse(labResult);
    }

    public LabResultResponse getLabResultByOrderItem(Long labOrderItemId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        LabResult labResult = labResultRepository.findByLabOrderItemId(labOrderItemId)
                .orElseThrow(() -> new RuntimeException("Lab result not found"));
        return mapToResponse(labResult);
    }

    public List<LabResultResponse> getLabResultsByPatient(Long patientId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labResultRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LabResultResponse> getLabResultsByStatus(String status, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labResultRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabResultResponse verifyLabResult(Long resultId, Long userId) {
        authorizationService.validateAccess(userId, "UPDATE", "LAB");

        LabResult labResult = labResultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Lab result not found"));

        User verifiedBy = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        labResult.setStatus("VERIFIED");
        labResult.setVerifiedBy(verifiedBy);
        labResult.setVerifiedAt(LocalDateTime.now());

        LabResult updated = labResultRepository.save(labResult);
        log.info("Lab result verified: {}", updated.getId());

        return mapToResponse(updated);
    }

    @Transactional
    public LabResultResponse updateLabResult(Long resultId, LabResultRequest request, Long userId) {
        authorizationService.validateAccess(userId, "UPDATE", "LAB");

        LabResult labResult = labResultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Lab result not found"));

        labResult.setResultDate(request.getResultDate());
        labResult.setInterpretation(request.getInterpretation());
        labResult.setNotes(request.getRemarks());

        // Delete existing parameters
        List<LabResultParameter> existingParams = labResultParameterRepository.findByLabResultId(resultId);
        labResultParameterRepository.deleteAll(existingParams);

        // Create new parameters
        for (LabResultRequest.ParameterDto paramDto : request.getParameters()) {
            LabResultParameter parameter = LabResultParameter.builder()
                    .labResult(labResult)
                    .parameterName(paramDto.getParameterName())
                    .value(paramDto.getParameterValue())
                    .unit(paramDto.getUnit())
                    .normalRange(paramDto.getNormalRange())
                    .isAbnormal(paramDto.getIsAbnormal() != null ? paramDto.getIsAbnormal() : false)
                    .remarks(paramDto.getRemarks())
                    .build();

            labResultParameterRepository.save(parameter);
        }

        LabResult updated = labResultRepository.save(labResult);
        log.info("Lab result updated: {}", updated.getId());

        return mapToResponse(updated);
    }

    public LabResultResponse publishResult(Long resultId, Long userId) {
        authorizationService.validateAccess(userId, "UPDATE", "LAB");

        LabResult labResult = labResultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Lab result not found"));

        if (!"VERIFIED".equals(labResult.getStatus())) {
            throw new RuntimeException("Result must be verified before publishing");
        }

        labResult.setStatus("PUBLISHED");
        LabResult updated = labResultRepository.save(labResult);
        log.info("Lab result published: {}", updated.getId());

        return mapToResponse(updated);
    }

    private LabResultResponse mapToResponse(LabResult labResult) {
        List<LabResultParameter> parameters = labResultParameterRepository.findByLabResultId(labResult.getId());

        List<LabResultResponse.ParameterDto> paramDtos = parameters.stream()
                .map(param -> LabResultResponse.ParameterDto.builder()
                        .id(param.getId())
                        .parameterName(param.getParameterName())
                        .parameterValue(param.getValue())
                        .unit(param.getUnit())
                        .normalRange(param.getNormalRange())
                        .isAbnormal(param.getIsAbnormal())
                        .isCritical(param.getIsCritical())
                        .criticalLow(param.getCriticalLow())
                        .criticalHigh(param.getCriticalHigh())
                        .remarks(param.getRemarks())
                        .build())
                .collect(Collectors.toList());

        LabOrderItem orderItem = labResult.getLabOrderItem();

        return LabResultResponse.builder()
                .id(labResult.getId())
                .labOrderItemId(orderItem.getId())
                .orderNumber(orderItem.getLabOrder().getOrderNumber())
                .testName(orderItem.getTestTemplate().getTestName())
                .testCode(orderItem.getTestTemplate().getTestCode())
                .patientId(orderItem.getLabOrder().getPatient().getId())
                .patientName(orderItem.getLabOrder().getPatient().getFirstName() + " " +
                        orderItem.getLabOrder().getPatient().getLastName())
                .patientUhid(orderItem.getLabOrder().getPatient().getUhid())
                .resultDate(labResult.getResultDate())
                .status(labResult.getStatus())
                .interpretation(labResult.getInterpretation())
                .remarks(labResult.getNotes())
                .performedBy(labResult.getPerformedBy().getId())
                .performedByName(labResult.getPerformedBy().getFirstName() + " " +
                        labResult.getPerformedBy().getLastName())
                .verifiedBy(labResult.getVerifiedBy() != null ? labResult.getVerifiedBy().getId() : null)
                .verifiedByName(labResult.getVerifiedBy() != null ?
                        labResult.getVerifiedBy().getFirstName() + " " + labResult.getVerifiedBy().getLastName() : null)
                .verifiedAt(labResult.getVerifiedAt())
                .parameters(paramDtos)
                .createdAt(labResult.getCreatedAt())
                .build();
    }
}
