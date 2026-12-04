package com.campusride.controller;

import com.campusride.dto.ActionDtos.*;
import com.campusride.dto.DashboardDtos.DriverDashboardDto;
import com.campusride.model.Attendance;
import com.campusride.model.Bus;
import com.campusride.model.Trip;
import com.campusride.security.CampusUserPrincipal;
import com.campusride.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/driver")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DriverDashboardDto> getDashboard(@AuthenticationPrincipal CampusUserPrincipal principal) {
        return ResponseEntity.ok(driverService.getDashboard(principal.getEmail()));
    }

    @PostMapping("/trip/start")
    public ResponseEntity<Map<String, Object>> startTrip(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @RequestParam(defaultValue = "DEMO_MODE") String gpsMode) {
        Trip trip = driverService.startTrip(principal.getEmail(), gpsMode);
        return ResponseEntity.ok(Map.of(
                "tripId", trip.getId(),
                "status", trip.getStatus().name(),
                "gpsMode", trip.getGpsMode().name()
        ));
    }

    @PostMapping("/trip/end")
    public ResponseEntity<Map<String, Object>> endTrip(@AuthenticationPrincipal CampusUserPrincipal principal) {
        Trip trip = driverService.endTrip(principal.getEmail());
        return ResponseEntity.ok(Map.of(
                "message", "Trip ended and daily log saved to database.",
                "tripId", trip != null ? trip.getId() : 0
        ));
    }

    @PostMapping("/location")
    public ResponseEntity<Map<String, Object>> updateLocation(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody LocationUpdateRequest request) {
        Bus bus = driverService.updateLocation(principal.getEmail(), request);
        return ResponseEntity.ok(Map.of(
                "busNumber", bus.getBusNumber(),
                "latitude", bus.getCurrentLatitude(),
                "longitude", bus.getCurrentLongitude(),
                "gpsSource", bus.getGpsSource().name(),
                "speedKmh", bus.getCurrentSpeedKmh()
        ));
    }

    @PostMapping("/demo-location")
    public ResponseEntity<Map<String, Object>> broadcastDemoLocation(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody LocationUpdateRequest request) {
        return ResponseEntity.ok(driverService.broadcastDemoLocation(principal.getEmail(), request));
    }

    @PostMapping("/boarding")
    public ResponseEntity<Map<String, Object>> updateBoarding(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody BoardingUpdateRequest request) {
        Attendance saved = driverService.updateStudentBoarding(principal.getEmail(), request);
        return ResponseEntity.ok(Map.of(
                "studentId", saved.getStudent().getId(),
                "boardingStatus", saved.getBoardingStatus().name()
        ));
    }
}
