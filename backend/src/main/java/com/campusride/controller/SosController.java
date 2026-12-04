package com.campusride.controller;

import com.campusride.dto.ActionDtos.SosRequest;
import com.campusride.model.Bus;
import com.campusride.model.Route;
import com.campusride.model.SosAlert;
import com.campusride.repository.BusRepository;
import com.campusride.repository.RouteRepository;
import com.campusride.security.CampusUserPrincipal;
import com.campusride.service.NotificationSosService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SosController {

    private final NotificationSosService notificationSosService;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;

    public SosController(
            NotificationSosService notificationSosService,
            BusRepository busRepository,
            RouteRepository routeRepository) {
        this.notificationSosService = notificationSosService;
        this.busRepository = busRepository;
        this.routeRepository = routeRepository;
    }

    @PostMapping("/sos")
    public ResponseEntity<Map<String, Object>> triggerSos(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @RequestBody(required = false) SosRequest request) {
        SosRequest req = request != null ? request : new SosRequest();
        SosAlert saved = notificationSosService.triggerSos(principal.getEmail(), principal.getRole(), req);
        return ResponseEntity.ok(Map.of(
                "alertId", saved.getId(),
                "status", saved.getStatus().name(),
                "message", "Emergency SOS alert broadcasted to Campus Security & Administrators."
        ));
    }

    @GetMapping("/buses/live")
    public ResponseEntity<List<Bus>> getLiveBuses() {
        return ResponseEntity.ok(busRepository.findAll());
    }

    @GetMapping("/routes")
    public ResponseEntity<List<Route>> getAllRoutes() {
        return ResponseEntity.ok(routeRepository.findAll());
    }
}
