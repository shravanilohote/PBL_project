package com.campusride.repository;

import com.campusride.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByEmailIgnoreCase(String email);
    Optional<Driver> findByBadgeIdIgnoreCase(String badgeId);
    Optional<Driver> findFirstByAssignedBusId(Long busId);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByBadgeIdIgnoreCase(String badgeId);
    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
}
