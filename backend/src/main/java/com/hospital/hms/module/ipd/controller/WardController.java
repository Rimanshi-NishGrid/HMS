package com.hospital.hms.module.ipd.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.ipd.dto.BedDto;
import com.hospital.hms.module.ipd.dto.WardDto;
import com.hospital.hms.module.ipd.service.WardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ipd/wards")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class WardController {

    private final WardService wardService;

    @PostMapping
    public ResponseEntity<ApiResponse<WardDto>> createWard(@Valid @RequestBody WardDto dto) {
        WardDto created = wardService.createWard(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ward created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WardDto>>> getAllWards() {
        List<WardDto> wards = wardService.getAllWards();
        return ResponseEntity.ok(ApiResponse.success("Wards retrieved", wards));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WardDto>> getWardById(@PathVariable Long id) {
        WardDto ward = wardService.getWardById(id);
        return ResponseEntity.ok(ApiResponse.success("Ward found", ward));
    }

    @GetMapping("/{wardId}/beds")
    public ResponseEntity<ApiResponse<List<BedDto>>> getBedsByWard(@PathVariable Long wardId) {
        List<BedDto> beds = wardService.getBedsByWard(wardId);
        return ResponseEntity.ok(ApiResponse.success("Beds retrieved", beds));
    }

    @GetMapping("/{wardId}/beds/available")
    public ResponseEntity<ApiResponse<List<BedDto>>> getAvailableBeds(@PathVariable Long wardId) {
        List<BedDto> beds = wardService.getAvailableBeds(wardId);
        return ResponseEntity.ok(ApiResponse.success("Available beds retrieved", beds));
    }
}