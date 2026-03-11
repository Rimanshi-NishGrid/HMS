package com.hospital.hms.module.lab.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.lab.dto.LabTestTemplateDto;
import com.hospital.hms.module.lab.entity.LabTestTemplate;
import com.hospital.hms.module.lab.service.LabTestTemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab/test-templates")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class LabTestTemplateController {

    private final LabTestTemplateService testTemplateService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LabTestTemplate>>> getAllLabTests() {
        List<LabTestTemplate> tests = testTemplateService.getAllActiveTestEntities();
        return ResponseEntity.ok(ApiResponse.success("Lab tests retrieved successfully", tests));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<LabTestTemplate>>> getLabTestsByCategory(
            @PathVariable String category) {
        List<LabTestTemplate> tests = testTemplateService.getTestEntitiesByCategory(category);
        return ResponseEntity.ok(ApiResponse.success("Lab tests retrieved successfully", tests));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<LabTestTemplate>>> searchLabTests(
            @RequestParam String query) {
        List<LabTestTemplate> tests = testTemplateService.searchTestEntities(query);
        return ResponseEntity.ok(ApiResponse.success("Lab tests retrieved successfully", tests));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LabTestTemplateDto>> createTestTemplate(
            @Valid @RequestBody LabTestTemplateDto dto) {
        try {
            LabTestTemplateDto response = testTemplateService.createTestTemplate(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Test template created successfully", response));
        } catch (RuntimeException e) {
            log.error("Test template creation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LabTestTemplateDto>> getTestTemplateById(@PathVariable Long id) {
        try {
            LabTestTemplateDto response = testTemplateService.getTestTemplateById(id);
            return ResponseEntity.ok(ApiResponse.success("Test template found", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LabTestTemplateDto>> updateTestTemplate(
            @PathVariable Long id,
            @Valid @RequestBody LabTestTemplateDto dto) {
        try {
            LabTestTemplateDto response = testTemplateService.updateTestTemplate(id, dto);
            return ResponseEntity.ok(ApiResponse.success("Test template updated", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}