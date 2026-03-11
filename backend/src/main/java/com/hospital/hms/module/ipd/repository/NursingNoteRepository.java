package com.hospital.hms.module.ipd.repository;

import com.hospital.hms.module.ipd.entity.NursingNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NursingNoteRepository extends JpaRepository<NursingNote, Long> {
    
    List<NursingNote> findByAdmissionId(Long admissionId);
    
    @Query("SELECT n FROM NursingNote n " +
           "LEFT JOIN FETCH n.admission " +
           "LEFT JOIN FETCH n.recordedBy " +
           "WHERE n.admission.id = :admissionId " +
           "ORDER BY n.noteDateTime DESC")
    List<NursingNote> findByAdmissionIdOrderByNoteDateTimeDesc(@Param("admissionId") Long admissionId);
    
    @Query("SELECT n FROM NursingNote n " +
           "LEFT JOIN FETCH n.admission " +
           "LEFT JOIN FETCH n.recordedBy " +
           "WHERE n.noteDateTime BETWEEN :startDateTime AND :endDateTime")
    List<NursingNote> findByNoteDateTimeBetween(@Param("startDateTime") LocalDateTime startDateTime, 
                                                  @Param("endDateTime") LocalDateTime endDateTime);
    
    @Query("SELECT n FROM NursingNote n " +
           "LEFT JOIN FETCH n.admission " +
           "LEFT JOIN FETCH n.recordedBy " +
           "WHERE n.id = :id")
    Optional<NursingNote> findByIdWithDetails(@Param("id") Long id);
}