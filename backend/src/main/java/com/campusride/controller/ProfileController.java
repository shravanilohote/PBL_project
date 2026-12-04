package com.campusride.controller;

import com.campusride.dto.ActionDtos.ProfileUpdateRequest;
import com.campusride.model.*;
import com.campusride.repository.*;
import com.campusride.security.CampusUserPrincipal;
import com.campusride.service.BusPassService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final AdministratorRepository administratorRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;
    private final BusPassService busPassService;

    public ProfileController(
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            AdministratorRepository administratorRepository,
            RouteRepository routeRepository,
            BusRepository busRepository,
            BusPassService busPassService) {
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.administratorRepository = administratorRepository;
        this.routeRepository = routeRepository;
        this.busRepository = busRepository;
        this.busPassService = busPassService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal CampusUserPrincipal principal) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("role", principal.getRole().name());

        if (principal.getRole() == Role.STUDENT) {
            Student s = studentRepository.findByEmailIgnoreCase(principal.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Student not found."));
            BusPass pass = busPassService.getOrCreatePassForStudent(s.getId());
            map.put("id", s.getId());
            map.put("fullName", s.getFullName());
            map.put("email", s.getEmail());
            map.put("phone", s.getPhone());
            map.put("code", s.getPrnNumber());
            map.put("department", s.getDepartmentYear());
            map.put("routeName", s.getAssignedRoute() != null ? s.getAssignedRoute().getRouteName() : "Route A (Zeal College Express)");
            map.put("busNumber", s.getAssignedBus() != null ? s.getAssignedBus().getBusNumber() : "#04");
            map.put("stopName", s.getDefaultStopName());
            map.put("attendancePercentage", s.getAttendancePercentage());
            map.put("monthlyRides", s.getMonthlyRides());
            map.put("notificationsEnabled", s.getNotificationsEnabled());
            map.put("passCode", pass.getPassCode());
            map.put("qrToken", pass.getQrToken());
            map.put("passStatus", pass.getStatus().name());
            map.put("passValidUntil", pass.getValidUntil().toString());
        } else if (principal.getRole() == Role.DRIVER) {
            Driver d = driverRepository.findByEmailIgnoreCase(principal.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
            map.put("id", d.getId());
            map.put("fullName", d.getFullName());
            map.put("email", d.getEmail());
            map.put("phone", d.getPhone());
            map.put("code", d.getBadgeId());
            map.put("department", d.getLicenseNumber());
            map.put("routeName", d.getAssignedRoute() != null ? d.getAssignedRoute().getRouteName() : "Route A (Zeal College Express)");
            map.put("busNumber", d.getAssignedBus() != null ? d.getAssignedBus().getBusNumber() : "Bus #04");
            map.put("vehicleRegistration", d.getAssignedBus() != null ? d.getAssignedBus().getRegistrationNumber() : "MH 12 AB 4091");
            map.put("stopName", d.getDutyDepot());
            map.put("dutyShift", d.getDutyShift());
            map.put("onTimeRate", d.getOnTimeRate());
            map.put("totalTrips", d.getTotalTrips());
            map.put("vehicleHealth", d.getVehicleHealth());
        } else {
            Administrator a = administratorRepository.findByEmailIgnoreCase(principal.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Administrator not found."));
            map.put("id", a.getId());
            map.put("fullName", a.getFullName());
            map.put("email", a.getEmail());
            map.put("phone", a.getPhone());
            map.put("code", a.getStaffCode());
            map.put("department", a.getDepartment());
            map.put("routeName", "All Campus Routes (" + busRepository.count() + " Buses)");
            map.put("stopName", a.getHqOffice());
            map.put("clearanceLevel", a.getClearanceLevel());
            map.put("totalStudents", studentRepository.count());
            map.put("totalBuses", busRepository.count());
            map.put("totalRoutes", routeRepository.count());
        }
        return ResponseEntity.ok(map);
    }

    @PutMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody ProfileUpdateRequest req) {

        if (principal.getRole() == Role.STUDENT) {
            Student s = studentRepository.findByEmailIgnoreCase(principal.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Student not found."));
            s.setFullName(req.getFullName().trim());
            if (req.getPhone() != null) s.setPhone(req.getPhone().trim());
            if (req.getCode() != null && !req.getCode().isBlank()) s.setPrnNumber(req.getCode().trim().toUpperCase());
            if (req.getDepartment() != null && !req.getDepartment().isBlank()) s.setDepartmentYear(req.getDepartment().trim());
            if (req.getStopName() != null && !req.getStopName().isBlank()) s.setDefaultStopName(req.getStopName().trim());
            if (req.getRouteName() != null && !req.getRouteName().isBlank()) {
                routeRepository.findByRouteNameContainingIgnoreCase(req.getRouteName().split("\\(")[0].trim())
                        .ifPresent(s::setAssignedRoute);
            }
            if (req.getNotificationsEnabled() != null) {
                s.setNotificationsEnabled(req.getNotificationsEnabled());
            }
            studentRepository.save(s);
        } else if (principal.getRole() == Role.DRIVER) {
            Driver d = driverRepository.findByEmailIgnoreCase(principal.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
            d.setFullName(req.getFullName().trim());
            if (req.getPhone() != null) d.setPhone(req.getPhone().trim());
            if (req.getCode() != null && !req.getCode().isBlank()) d.setBadgeId(req.getCode().trim().toUpperCase());
            if (req.getDepartment() != null && !req.getDepartment().isBlank()) d.setLicenseNumber(req.getDepartment().trim().toUpperCase());
            if (req.getStopName() != null && !req.getStopName().isBlank()) d.setDutyDepot(req.getStopName().trim());
            if (req.getRouteName() != null && !req.getRouteName().isBlank()) {
                routeRepository.findByRouteNameContainingIgnoreCase(req.getRouteName().split("\\(")[0].trim())
                        .ifPresent(d::setAssignedRoute);
            }
            driverRepository.save(d);
        } else {
            Administrator a = administratorRepository.findByEmailIgnoreCase(principal.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Administrator not found."));
            a.setFullName(req.getFullName().trim());
            if (req.getPhone() != null) a.setPhone(req.getPhone().trim());
            if (req.getCode() != null && !req.getCode().isBlank()) a.setStaffCode(req.getCode().trim().toUpperCase());
            if (req.getDepartment() != null && !req.getDepartment().isBlank()) a.setDepartment(req.getDepartment().trim());
            if (req.getStopName() != null && !req.getStopName().isBlank()) a.setHqOffice(req.getStopName().trim());
            administratorRepository.save(a);
        }

        return getProfile(principal);
    }
}
