package com.campusride.repository;

import com.campusride.model.SosAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SosAlertRepository extends JpaRepository<SosAlert, Long> {
    List<SosAlert> findByOrderByCreatedAtDesc();
    List<SosAlert> findByStatusOrderByCreatedAtDesc(SosAlert.SosStatus status);
    long countByStatus(SosAlert.SosStatus status);
}
