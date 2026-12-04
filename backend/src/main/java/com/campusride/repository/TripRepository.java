package com.campusride.repository;

import com.campusride.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {
    Optional<Trip> findFirstByDriverIdAndStatusOrderByStartedAtDesc(Long driverId, Trip.TripStatus status);
    Optional<Trip> findFirstByBusIdAndStatusOrderByStartedAtDesc(Long busId, Trip.TripStatus status);
    List<Trip> findByTripDateBetween(LocalDate start, LocalDate end);
    List<Trip> findByDriverIdOrderByStartedAtDesc(Long driverId);
}
