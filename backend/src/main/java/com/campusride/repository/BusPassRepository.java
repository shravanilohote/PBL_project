package com.campusride.repository;

import com.campusride.model.BusPass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BusPassRepository extends JpaRepository<BusPass, Long> {
    Optional<BusPass> findByStudentId(Long studentId);
    Optional<BusPass> findByQrToken(String qrToken);
    Optional<BusPass> findByPassCode(String passCode);
}
