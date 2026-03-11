package com.hospital.hms.module.lab.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.lab.dto.LabOrderRequest;
import com.hospital.hms.module.lab.dto.LabOrderResponse;
import com.hospital.hms.module.lab.dto.LabSummaryDto;
import com.hospital.hms.module.lab.entity.LabOrder;
import com.hospital.hms.module.lab.entity.LabOrderItem;
import com.hospital.hms.module.lab.entity.LabTestTemplate;
import com.hospital.hms.module.lab.repository.LabOrderItemRepository;
import com.hospital.hms.module.lab.repository.LabOrderRepository;
import com.hospital.hms.module.lab.repository.LabTestTemplateRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LabOrderService {

    private final LabOrderRepository labOrderRepository;
    private final LabOrderItemRepository labOrderItemRepository;
    private final LabTestTemplateRepository labTestTemplateRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;

    @Transactional
    public LabOrderResponse createLabOrder(LabOrderRequest request, Long userId) {
        log.info("Creating lab order for patient: {}", request.getPatientId());

        authorizationService.validateAccess(userId, "CREATE", "LAB");

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        User orderedBy = userRepository.findById(request.getOrderedBy())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        String orderNumber = generateOrderNumber();

        LabOrder labOrder = LabOrder.builder()
                .orderNumber(orderNumber)
                .patient(patient)
                .orderedBy(orderedBy)
                .orderDate(request.getOrderDate())
                .priority(request.getIsUrgent() != null && request.getIsUrgent() ? "URGENT" : "ROUTINE")
                .status("PENDING")
                .isUrgent(request.getIsUrgent())
                .clinicalNotes(request.getClinicalNotes())
                .notes(request.getNotes())
                .build();

        LabOrder savedOrder = labOrderRepository.save(labOrder);

        // Create order items
        for (Long testTemplateId : request.getTestTemplateIds()) {
            LabTestTemplate template = labTestTemplateRepository.findById(testTemplateId)
                    .orElseThrow(() -> new RuntimeException("Lab test template not found: " + testTemplateId));

            LabOrderItem item = LabOrderItem.builder()
                    .labOrder(savedOrder)
                    .testTemplate(template)
                    .testCode(template.getTestCode())
                    .testName(template.getTestName())
                    .price(template.getPrice())
                    .status("PENDING")
                    .build();

            labOrderItemRepository.save(item);
        }

        log.info("Lab order created: {}", savedOrder.getOrderNumber());
        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public LabOrderResponse getLabOrderById(Long id, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        LabOrder labOrder = labOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lab order not found"));
        return mapToResponse(labOrder);
    }

    @Transactional(readOnly = true)
    public LabOrderResponse getLabOrderByNumber(String orderNumber, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        LabOrder labOrder = labOrderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Lab order not found"));
        return mapToResponse(labOrder);
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getLabOrdersByPatient(Long patientId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labOrderRepository.findByPatientIdOrderByOrderDateDesc(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getLabOrdersByDoctor(Long doctorId, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labOrderRepository.findByOrderedByIdOrderByOrderDateDesc(doctorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getLabOrdersByStatus(String status, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labOrderRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getLabOrdersByDate(LocalDate date, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labOrderRepository.findByOrderDate(date).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabOrderResponse collectSample(Long orderId, Long userId) {
        authorizationService.validateAccess(userId, "UPDATE", "LAB");

        LabOrder labOrder = labOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Lab order not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        labOrder.setSampleCollectedAt(LocalDateTime.now());
        labOrder.setSampleCollectedBy(user);
        labOrder.setStatus("SAMPLE_COLLECTED");

        LabOrder updated = labOrderRepository.save(labOrder);
        log.info("Sample collected for order: {}", updated.getOrderNumber());

        return mapToResponse(updated);
    }

    @Transactional
    public LabOrderResponse updateOrderStatus(Long orderId, String status, Long userId) {
        authorizationService.validateAccess(userId, "UPDATE", "LAB");

        LabOrder labOrder = labOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Lab order not found"));

        labOrder.setStatus(status);

        if ("COMPLETED".equals(status)) {
            labOrder.setCompletedAt(LocalDateTime.now());
        }

        LabOrder updated = labOrderRepository.save(labOrder);
        log.info("Lab order status updated: {} -> {}", updated.getOrderNumber(), status);

        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<LabOrderResponse> getLabOrdersByDateRange(LocalDate startDate, LocalDate endDate, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        return labOrderRepository.findByOrderDateBetween(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LabSummaryDto getDailySummary(LocalDate date, Long userId) {
        return getLabSummary(date, userId);
    }

    @Transactional(readOnly = true)
    public LabSummaryDto getLabSummary(LocalDate date, Long userId) {
        authorizationService.validateAccess(userId, "READ", "LAB");

        List<LabOrder> orders = labOrderRepository.findByOrderDate(date);

        Long totalOrders = (long) orders.size();
        Long pendingOrders = orders.stream().filter(o -> "PENDING".equals(o.getStatus())).count();
        Long inProgressOrders = orders.stream().filter(o -> "IN_PROGRESS".equals(o.getStatus()) || "SAMPLE_COLLECTED".equals(o.getStatus())).count();
        Long completedOrders = orders.stream().filter(o -> "COMPLETED".equals(o.getStatus())).count();

        List<LabOrderItem> items = orders.stream()
                .flatMap(o -> labOrderItemRepository.findByLabOrderId(o.getId()).stream())
                .collect(Collectors.toList());

        Long totalTests = (long) items.size();
        Long pendingTests = items.stream().filter(i -> "PENDING".equals(i.getStatus())).count();
        Long completedTests = items.stream().filter(i -> "COMPLETED".equals(i.getStatus())).count();

        Long totalResults = items.stream().filter(i -> i.getLabResult() != null).count();
        Long verifiedResults = items.stream()
                .filter(i -> i.getLabResult() != null && "VERIFIED".equals(i.getLabResult().getStatus()))
                .count();
        Long pendingVerification = items.stream()
                .filter(i -> i.getLabResult() != null && "PENDING".equals(i.getLabResult().getStatus()))
                .count();

        return LabSummaryDto.builder()
                .date(date)
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .inProgressOrders(inProgressOrders)
                .completedOrders(completedOrders)
                .totalTests(totalTests)
                .pendingTests(pendingTests)
                .completedTests(completedTests)
                .totalResults(totalResults)
                .verifiedResults(verifiedResults)
                .pendingVerification(pendingVerification)
                .build();
    }

    private String generateOrderNumber() {
        LocalDate today = LocalDate.now();
        Long count = labOrderRepository.countByOrderDate(today);
        return String.format("LAB-%06d", count + 1);
    }

    private LabOrderResponse mapToResponse(LabOrder labOrder) {
        List<LabOrderItem> items = labOrderItemRepository.findByLabOrderId(labOrder.getId());

        List<LabOrderResponse.LabOrderItemDto> itemDtos = items.stream()
                .map(item -> LabOrderResponse.LabOrderItemDto.builder()
                        .id(item.getId())
                        .testTemplateId(item.getTestTemplate() != null ? item.getTestTemplate().getId() : null)
                        .testCode(item.getTestCode())
                        .testName(item.getTestName())
                        .testCategory(item.getTestTemplate() != null ? item.getTestTemplate().getTestCategory() : null)
                        .status(item.getStatus())
                        .notes(item.getNotes())
                        .hasResult(item.getLabResult() != null)
                        .build())
                .collect(Collectors.toList());

        return LabOrderResponse.builder()
                .id(labOrder.getId())
                .orderNumber(labOrder.getOrderNumber())
                .patientId(labOrder.getPatient().getId())
                .patientName(labOrder.getPatient().getFirstName() + " " + labOrder.getPatient().getLastName())
                .patientUhid(labOrder.getPatient().getUhid())
                .doctorId(labOrder.getOrderedBy().getId())
                .doctorName(labOrder.getOrderedBy().getFirstName() + " " + labOrder.getOrderedBy().getLastName())
                .orderDate(labOrder.getOrderDate())
                .priority(labOrder.getPriority())
                .status(labOrder.getStatus())
                .clinicalNotes(labOrder.getClinicalNotes())
                .sampleCollectedAt(labOrder.getSampleCollectedAt())
                .sampleCollectedByName(labOrder.getSampleCollectedBy() != null ?
                        labOrder.getSampleCollectedBy().getFirstName() + " " + labOrder.getSampleCollectedBy().getLastName() : null)
                .completedAt(labOrder.getCompletedAt())
                .items(itemDtos)
                .notes(labOrder.getNotes())
                .createdAt(labOrder.getCreatedAt())
                .updatedAt(labOrder.getUpdatedAt())
                .build();
    }
}
