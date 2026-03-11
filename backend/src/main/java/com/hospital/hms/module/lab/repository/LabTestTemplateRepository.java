package com.hospital.hms.module.lab.repository;

import com.hospital.hms.module.lab.entity.LabTestTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabTestTemplateRepository extends JpaRepository<LabTestTemplate, Long> {

    Optional<LabTestTemplate> findByTestCode(String testCode);

    List<LabTestTemplate> findByTestCategory(String testCategory);

    @Query("SELECT DISTINCT t FROM LabTestTemplate t LEFT JOIN FETCH t.parameters WHERE t.isActive = :isActive")
    List<LabTestTemplate> findByIsActive(@Param("isActive") Boolean isActive);

    List<LabTestTemplate> findByTestNameContainingIgnoreCase(String testName);

    @Query("SELECT DISTINCT t FROM LabTestTemplate t LEFT JOIN FETCH t.parameters WHERE t.testCategory = :testCategory AND t.isActive = :isActive")
    List<LabTestTemplate> findByTestCategoryAndIsActive(@Param("testCategory") String testCategory, @Param("isActive") Boolean isActive);

    @Query("SELECT DISTINCT t FROM LabTestTemplate t LEFT JOIN FETCH t.parameters WHERE LOWER(t.testName) LIKE LOWER(CONCAT('%', :query, '%')) AND t.isActive = true")
    List<LabTestTemplate> searchByTestName(@Param("query") String query);

}