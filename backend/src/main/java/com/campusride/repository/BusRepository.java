package com.campusride.repository;

import com.campusride.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BusRepository extends JpaRepository<Bus, Long> {
    Optional<Bus> findByBusNumber(String busNumber);
    List<Bus> findByRouteId(Long routeId);
    long countByRunningStatus(Bus.RunningStatus status);
}
