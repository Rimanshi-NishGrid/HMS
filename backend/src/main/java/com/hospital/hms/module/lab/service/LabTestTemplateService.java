package com.hospital.hms.module.lab.service;

import com.hospital.hms.module.lab.dto.LabTestTemplateDto;
import com.hospital.hms.module.lab.entity.LabTestTemplate;
import com.hospital.hms.module.lab.repository.LabTestTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LabTestTemplateService {

    private final LabTestTemplateRepository testTemplateRepository;

    // New methods for entity responses (for test script)
    @Transactional(readOnly = true)
    public List<LabTestTemplate> getAllActiveTestEntities() {
        return testTemplateRepository.findByIsActive(true);
    }

    @Transactional(readOnly = true)
    public List<LabTestTemplate> getTestEntitiesByCategory(String category) {
        return testTemplateRepository.findByTestCategoryAndIsActive(category, true);
    }

    @Transactional(readOnly = true)
    public List<LabTestTemplate> searchTestEntities(String query) {
        return testTemplateRepository.searchByTestName(query);
    }

    @Transactional
    public LabTestTemplateDto createTestTemplate(LabTestTemplateDto dto) {
        log.info("Creating lab test template: {}", dto.getTestName());

        // Check if test code already exists
        if (testTemplateRepository.findByTestCode(dto.getTestCode()).isPresent()) {
            throw new RuntimeException("Test code already exists");
        }

        LabTestTemplate template = LabTestTemplate.builder()
                .testCode(dto.getTestCode())
                .testName(dto.getTestName())
                .testCategory(dto.getTestCategory())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .turnaroundTime(dto.getTurnaroundTimeHours())
                .sampleType(dto.getSampleType())
                .preparationInstructions(dto.getPreparationInstructions())
                .isActive(dto.getIsActive())
                .parameters(dto.getParameters())
                .build();

        LabTestTemplate saved = testTemplateRepository.save(template);
        log.info("Lab test template created: {}", saved.getTestCode());

        return mapToDto(saved);
    }

    public LabTestTemplateDto getTestTemplateById(Long id) {
        LabTestTemplate template = testTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test template not found"));
        return mapToDto(template);
    }

    public List<LabTestTemplateDto> getAllActiveTests() {
        return testTemplateRepository.findByIsActive(true).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<LabTestTemplateDto> getTestsByCategory(String category) {
        return testTemplateRepository.findByTestCategory(category).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<LabTestTemplateDto> searchTests(String query) {
        return testTemplateRepository.findByTestNameContainingIgnoreCase(query).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabTestTemplateDto updateTestTemplate(Long id, LabTestTemplateDto dto) {
        LabTestTemplate template = testTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test template not found"));

        template.setTestName(dto.getTestName());
        template.setTestCategory(dto.getTestCategory());
        template.setDescription(dto.getDescription());
        template.setPrice(dto.getPrice());
        template.setTurnaroundTime(dto.getTurnaroundTimeHours());
        template.setSampleType(dto.getSampleType());
        template.setPreparationInstructions(dto.getPreparationInstructions());
        template.setIsActive(dto.getIsActive());
        template.setParameters(dto.getParameters());

        LabTestTemplate updated = testTemplateRepository.save(template);
        log.info("Lab test template updated: {}", updated.getTestCode());

        return mapToDto(updated);
    }

    private LabTestTemplateDto mapToDto(LabTestTemplate template) {
        return LabTestTemplateDto.builder()
                .id(template.getId())
                .testCode(template.getTestCode())
                .testName(template.getTestName())
                .testCategory(template.getTestCategory())
                .description(template.getDescription())
                .price(template.getPrice())
                .turnaroundTimeHours(template.getTurnaroundTime())
                .sampleType(template.getSampleType())
                .preparationInstructions(template.getPreparationInstructions())
                .isActive(template.getIsActive())
                .parameters(template.getParameters())
                .build();
    }
}