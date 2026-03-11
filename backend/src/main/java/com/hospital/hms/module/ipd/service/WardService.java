package com.hospital.hms.module.ipd.service;

import com.hospital.hms.module.ipd.dto.BedDto;
import com.hospital.hms.module.ipd.dto.WardDto;
import com.hospital.hms.module.ipd.entity.Bed;
import com.hospital.hms.module.ipd.entity.Ward;
import com.hospital.hms.module.ipd.repository.BedRepository;
import com.hospital.hms.module.ipd.repository.WardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WardService {

    private final WardRepository wardRepository;
    private final BedRepository bedRepository;

    @Transactional
    public WardDto createWard(WardDto dto) {
        Ward ward = Ward.builder()
                .wardNumber(dto.getWardNumber())
                .wardName(dto.getWardName())
                .wardType(dto.getWardType())
                .totalBeds(dto.getTotalBeds())
                .availableBeds(dto.getTotalBeds())
                .floorNumber(dto.getFloorNumber())
                .department(dto.getDepartment())
                .isActive(true)
                .description(dto.getDescription())
                .build();

        Ward saved = wardRepository.save(ward);
        
        // Create beds for this ward
        for (int i = 1; i <= dto.getTotalBeds(); i++) {
            Bed bed = Bed.builder()
                    .ward(saved)
                    .bedNumber(String.format("B%03d", i))
                    .bedType("REGULAR")
                    .status("AVAILABLE")
                    .isActive(true)
                    .build();
            bedRepository.save(bed);
        }

        log.info("Created ward: {} with {} beds", saved.getWardNumber(), dto.getTotalBeds());
        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public List<WardDto> getAllWards() {
        return wardRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WardDto getWardById(Long id) {
        Ward ward = wardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ward not found"));
        return mapToDto(ward);
    }

    @Transactional(readOnly = true)
    public List<BedDto> getBedsByWard(Long wardId) {
        return bedRepository.findByWardId(wardId).stream()
                .map(this::mapToBedDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BedDto> getAvailableBeds(Long wardId) {
        return bedRepository.findByWardIdAndStatus(wardId, "AVAILABLE").stream()
                .map(this::mapToBedDto)
                .collect(Collectors.toList());
    }

    private WardDto mapToDto(Ward ward) {
        return WardDto.builder()
                .id(ward.getId())
                .wardNumber(ward.getWardNumber())
                .wardName(ward.getWardName())
                .wardType(ward.getWardType())
                .totalBeds(ward.getTotalBeds())
                .availableBeds(ward.getAvailableBeds())
                .floorNumber(ward.getFloorNumber())
                .department(ward.getDepartment())
                .isActive(ward.getIsActive())
                .description(ward.getDescription())
                .build();
    }

    private BedDto mapToBedDto(Bed bed) {
        return BedDto.builder()
                .id(bed.getId())
                .wardId(bed.getWard().getId())
                .wardName(bed.getWard().getWardName())
                .bedNumber(bed.getBedNumber())
                .bedType(bed.getBedType())
                .status(bed.getStatus())
                .isActive(bed.getIsActive())
                .notes(bed.getNotes())
                .build();
    }
}