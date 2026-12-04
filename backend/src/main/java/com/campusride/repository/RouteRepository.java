package com.campusride.repository;

import com.campusride.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findByRouteCode(String routeCode);
    Optional<Route> findByRouteNameContainingIgnoreCase(String partialName);
}
