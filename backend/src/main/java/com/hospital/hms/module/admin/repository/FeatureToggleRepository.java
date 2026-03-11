package com.hospital.hms.module.admin.repository;

import com.hospital.hms.module.admin.entity.FeatureToggle;
import com.hospital.hms.module.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeatureToggleRepository extends JpaRepository<FeatureToggle, Long> {
    List<FeatureToggle> findByUser(User user);
    List<FeatureToggle> findByUser_Id(Long userId);
    Optional<FeatureToggle> findByUserAndFeatureName(User user, String featureName);
    Optional<FeatureToggle> findByUser_IdAndFeatureName(Long userId, String featureName);
    List<FeatureToggle> findByUserAndIsEnabledTrue(User user);
}
