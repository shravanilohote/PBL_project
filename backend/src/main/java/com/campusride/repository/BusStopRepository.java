package com.campusride.repository;

import com.campusride.model.BusStop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BusStopRepository extends JpaRepository<BusStop, Long> {
    List<BusStop> findByRouteIdOrderByStopOrderAsc(Long routeId);
    Optional<BusStop> findFirstByStopNameIgnoreCase(String stopName);
}
