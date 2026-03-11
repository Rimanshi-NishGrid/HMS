package com.hospital.hms.module.ipd.controller;

import com.hospital.hms.common.dto.ApiResponse;
import com.hospital.hms.module.ipd.dto.NursingNoteDto;
import com.hospital.hms.module.ipd.service.NursingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/ipd/nursing")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class NursingController {

    private final NursingService nursingService;

    @PostMapping("/notes")
    public ResponseEntity<ApiResponse<NursingNoteDto>> addNursingNote(
            @RequestParam Long userId,
            @Valid @RequestBody NursingNoteDto dto) {
        NursingNoteDto created = nursingService.addNursingNote(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nursing note added successfully", created));
    }

    @GetMapping("/notes/admission/{admissionId}")
    public ResponseEntity<ApiResponse<List<NursingNoteDto>>> getNotesByAdmission(
            @PathVariable Long admissionId) {
        List<NursingNoteDto> notes = nursingService.getNotesByAdmission(admissionId);
        return ResponseEntity.ok(ApiResponse.success("Nursing notes retrieved", notes));
    }

    @GetMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<NursingNoteDto>> getNoteById(@PathVariable Long id) {
        NursingNoteDto note = nursingService.getNoteById(id);
        return ResponseEntity.ok(ApiResponse.success("Nursing note found", note));
    }

    @GetMapping("/notes/date-range")
    public ResponseEntity<ApiResponse<List<NursingNoteDto>>> getNotesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDateTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDateTime) {
        List<NursingNoteDto> notes = nursingService.getNotesByDateRange(startDateTime, endDateTime);
        return ResponseEntity.ok(ApiResponse.success("Nursing notes retrieved", notes));
    }

    @PutMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<NursingNoteDto>> updateNursingNote(
            @PathVariable Long id,
            @Valid @RequestBody NursingNoteDto dto) {
        NursingNoteDto updated = nursingService.updateNursingNote(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Nursing note updated successfully", updated));
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNursingNote(@PathVariable Long id) {
        nursingService.deleteNursingNote(id);
        return ResponseEntity.ok(ApiResponse.success("Nursing note deleted successfully", null));
    }
}