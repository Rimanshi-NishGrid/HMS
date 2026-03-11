package com.hospital.hms.module.lab.repository;

import com.hospital.hms.module.lab.entity.LabResultParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabResultParameterRepository extends JpaRepository<LabResultParameter, Long> {

    List<LabResultParameter> findByLabResultId(Long labResultId);

    List<LabResultParameter> findByIsAbnormalTrue();
}
