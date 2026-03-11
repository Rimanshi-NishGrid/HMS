package com.hospital.hms.module.admin.service;

import com.hospital.hms.common.security.AuthorizationService;
import com.hospital.hms.module.admin.dto.DeletionRequestDto;
import com.hospital.hms.module.admin.dto.DeletionRequestResponse;
import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.entity.DeletionRequest;
import com.hospital.hms.module.admin.repository.DeletionRequestRepository;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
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
public class DeletionRequestService {

    private final DeletionRequestRepository deletionRequestRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;

    @Transactional
    public DeletionRequestResponse createRequest(Long userId, DeletionRequestDto dto) {
        log.info("Creating deletion request by user: {}", userId);

        if (authorizationService.isSuperAdmin(userId)) {
            throw new RuntimeException("Super Admin can delete directly without approval");
        }

        List<String> userDepts = authorizationService.getUserDepartments(userId);
        if (!userDepts.contains("ALL") && !userDepts.contains(dto.getDepartmentCode())) {
            throw new RuntimeException("Access denied: Not authorized for this department");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Department department = authorizationService.getDepartment(dto.getDepartmentCode());

        String requestNumber = generateRequestNumber();

        DeletionRequest request = DeletionRequest.builder()
                .requestNumber(requestNumber)
                .requestedBy(user)
                .requestDate(LocalDateTime.now())
                .entityType(dto.getEntityType())
                .entityId(dto.getEntityId())
                .entityDetails(dto.getEntitySnapshot())
                .department(department)
                .reason(dto.getReason())
                .status("PENDING")
                .build();

        DeletionRequest saved = deletionRequestRepository.save(request);
        log.info("Deletion request created: {}", requestNumber);

        return mapToResponse(saved);
    }

    @Transactional
    public DeletionRequestResponse approveRequest(Long requestId, Long superAdminId, String comments) {
        if (!authorizationService.isSuperAdmin(superAdminId)) {
            throw new RuntimeException("Only Super Admin can approve deletion requests");
        }

        DeletionRequest request = deletionRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getStatus().equals("PENDING")) {
            throw new RuntimeException("Request is not pending (current status: " + request.getStatus() + ")");
        }

        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("Super Admin not found"));

        request.setStatus("APPROVED");
        request.setReviewedBy(superAdmin);
        request.setReviewDate(LocalDateTime.now());
        request.setReviewComments(comments);

        DeletionRequest updated = deletionRequestRepository.save(request);
        log.info("Deletion request APPROVED: {} by {}", request.getRequestNumber(), superAdminId);

        return mapToResponse(updated);
    }

    @Transactional
    public DeletionRequestResponse rejectRequest(Long requestId, Long superAdminId, String reason) {
        if (!authorizationService.isSuperAdmin(superAdminId)) {
            throw new RuntimeException("Only Super Admin can reject deletion requests");
        }

        DeletionRequest request = deletionRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getStatus().equals("PENDING")) {
            throw new RuntimeException("Request is not pending");
        }

        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("Super Admin not found"));

        request.setStatus("REJECTED");
        request.setReviewedBy(superAdmin);
        request.setReviewDate(LocalDateTime.now());
        request.setReviewComments(reason);

        DeletionRequest updated = deletionRequestRepository.save(request);
        log.info("Deletion request REJECTED: {} by {}", request.getRequestNumber(), superAdminId);

        return mapToResponse(updated);
    }

    @Transactional
    public void markAsExecuted(Long requestId, Long superAdminId) {
        DeletionRequest request = deletionRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getStatus().equals("APPROVED")) {
            throw new RuntimeException("Can only execute approved requests");
        }

        User superAdmin = userRepository.findById(superAdminId)
                .orElseThrow(() -> new RuntimeException("Super Admin not found"));

        request.setExecutedAt(LocalDateTime.now());
        request.setExecutedBy(superAdmin);

        deletionRequestRepository.save(request);
        log.info("Deletion request executed: {}", request.getRequestNumber());
    }

    public List<DeletionRequestResponse> getAllPendingRequests() {
        return deletionRequestRepository.findAllPendingRequests().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<DeletionRequestResponse> getMyRequests(Long userId) {
        return deletionRequestRepository.findByRequestedBy_Id(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public DeletionRequestResponse getRequestById(Long id) {
        DeletionRequest request = deletionRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        return mapToResponse(request);
    }

    public Long getPendingCount() {
        return deletionRequestRepository.countPendingRequests();
    }

    private String generateRequestNumber() {
        Long count = deletionRequestRepository.countAll();
        return String.format("DEL-%06d", count + 1);
    }

    private DeletionRequestResponse mapToResponse(DeletionRequest request) {
        String departmentCode = request.getDepartment() != null ? request.getDepartment().getDepartmentCode() : null;
        String departmentName = request.getDepartment() != null ? request.getDepartment().getDepartmentName() : null;
        String reviewedByName = request.getReviewedBy() != null ?
                request.getReviewedBy().getFirstName() + " " + request.getReviewedBy().getLastName() : null;

        return DeletionRequestResponse.builder()
                .id(request.getId())
                .requestNumber(request.getRequestNumber())
                .requestedByName(request.getRequestedBy().getFirstName() + " " +
                        request.getRequestedBy().getLastName())
                .requestedById(request.getRequestedBy().getId())
                .requestDate(request.getRequestDate())
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .entityDetails(request.getEntityDetails())
                .departmentCode(departmentCode)
                .departmentName(departmentName)
                .reason(request.getReason())
                .status(request.getStatus())
                .reviewedByName(reviewedByName)
                .reviewDate(request.getReviewDate())
                .reviewComments(request.getReviewComments())
                .build();
    }
}
