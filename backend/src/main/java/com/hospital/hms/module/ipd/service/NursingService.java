package com.hospital.hms.module.ipd.service;

import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.ipd.dto.NursingNoteDto;
import com.hospital.hms.module.ipd.entity.Admission;
import com.hospital.hms.module.ipd.entity.NursingNote;
import com.hospital.hms.module.ipd.repository.AdmissionRepository;
import com.hospital.hms.module.ipd.repository.NursingNoteRepository;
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
public class NursingService {

    private final NursingNoteRepository nursingNoteRepository;
    private final AdmissionRepository admissionRepository;
    private final UserRepository userRepository;

    @Transactional
    public NursingNoteDto addNursingNote(Long userId, NursingNoteDto dto) {
        log.info("Adding nursing note for admission: {}", dto.getAdmissionId());

        Admission admission = admissionRepository.findById(dto.getAdmissionId())
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        User nurse = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        NursingNote note = NursingNote.builder()
                .admission(admission)
                .noteDateTime(LocalDateTime.now())
                .vitalSigns(dto.getVitalSigns())
                .observations(dto.getObservations())
                .careProvided(dto.getCareProvided())
                .medicationsAdministered(dto.getMedicationsAdministered())
                .intakeOutput(dto.getIntakeOutput())
                .recordedBy(nurse)
                .notes(dto.getNotes())
                .build();

        NursingNote saved = nursingNoteRepository.save(note);
        log.info("Nursing note added successfully: {}", saved.getId());

        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public List<NursingNoteDto> getNotesByAdmission(Long admissionId) {
        return nursingNoteRepository.findByAdmissionIdOrderByNoteDateTimeDesc(admissionId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public NursingNoteDto getNoteById(Long id) {
        NursingNote note = nursingNoteRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Nursing note not found"));
        return mapToDto(note);
    }

    @Transactional(readOnly = true)
    public List<NursingNoteDto> getNotesByDateRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return nursingNoteRepository.findByNoteDateTimeBetween(startDateTime, endDateTime)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public NursingNoteDto updateNursingNote(Long id, NursingNoteDto dto) {
        NursingNote note = nursingNoteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nursing note not found"));

        note.setVitalSigns(dto.getVitalSigns());
        note.setObservations(dto.getObservations());
        note.setCareProvided(dto.getCareProvided());
        note.setMedicationsAdministered(dto.getMedicationsAdministered());
        note.setIntakeOutput(dto.getIntakeOutput());
        note.setNotes(dto.getNotes());

        NursingNote updated = nursingNoteRepository.save(note);
        log.info("Nursing note updated: {}", updated.getId());

        return mapToDto(updated);
    }

    @Transactional
    public void deleteNursingNote(Long id) {
        nursingNoteRepository.deleteById(id);
        log.info("Nursing note deleted: {}", id);
    }

    private NursingNoteDto mapToDto(NursingNote note) {
        return NursingNoteDto.builder()
                .id(note.getId())
                .admissionId(note.getAdmission().getId())
                .noteDateTime(note.getNoteDateTime())
                .vitalSigns(note.getVitalSigns())
                .observations(note.getObservations())
                .careProvided(note.getCareProvided())
                .medicationsAdministered(note.getMedicationsAdministered())
                .intakeOutput(note.getIntakeOutput())
                .recordedByName(note.getRecordedBy().getFirstName() + " " + note.getRecordedBy().getLastName())
                .notes(note.getNotes())
                .build();
    }
}