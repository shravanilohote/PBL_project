package com.campusride.controller;

import com.campusride.dto.ActionDtos.*;
import com.campusride.dto.DashboardDtos.*;
import com.campusride.model.*;
import com.campusride.security.CampusUserPrincipal;
import com.campusride.service.AdminService;
import com.campusride.service.NotificationSosService;
import com.campusride.service.ReportExportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final NotificationSosService notificationSosService;
    private final ReportExportService reportExportService;

    public AdminController(
            AdminService adminService,
            NotificationSosService notificationSosService,
            ReportExportService reportExportService) {
        this.adminService = adminService;
        this.notificationSosService = notificationSosService;
        this.reportExportService = reportExportService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewDto> getOverview() {
        return ResponseEntity.ok(adminService.getOverview());
    }

    // Students CRUD & Approval
    @GetMapping("/students")
    public ResponseEntity<List<Student>> getStudents() {
        return ResponseEntity.ok(adminService.getAllStudents());
    }

    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@Valid @RequestBody StudentAdminDto dto) {
        return ResponseEntity.ok(adminService.saveStudent(null, dto));
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentAdminDto dto) {
        return ResponseEntity.ok(adminService.saveStudent(id, dto));
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
        return ResponseEntity.ok(Map.of("message", "Student removed successfully."));
    }

    @PostMapping("/students/approve-pending")
    public ResponseEntity<Map<String, Object>> approvePending() {
        int count = adminService.approvePendingStudents();
        return ResponseEntity.ok(Map.of("approvedCount", count, "message", count + " pending student registration(s) approved."));
    }

    // Drivers CRUD
    @GetMapping("/drivers")
    public ResponseEntity<List<Driver>> getDrivers() {
        return ResponseEntity.ok(adminService.getAllDrivers());
    }

    @PostMapping("/drivers")
    public ResponseEntity<Driver> createDriver(@Valid @RequestBody DriverAdminDto dto) {
        return ResponseEntity.ok(adminService.saveDriver(null, dto));
    }

    @PutMapping("/drivers/{id}")
    public ResponseEntity<Driver> updateDriver(@PathVariable Long id, @Valid @RequestBody DriverAdminDto dto) {
        return ResponseEntity.ok(adminService.saveDriver(id, dto));
    }

    // Buses CRUD
    @GetMapping("/buses")
    public ResponseEntity<List<Bus>> getBuses() {
        return ResponseEntity.ok(adminService.getAllBuses());
    }

    @PostMapping("/buses")
    public ResponseEntity<Bus> createBus(@Valid @RequestBody BusAdminDto dto) {
        return ResponseEntity.ok(adminService.saveBus(null, dto));
    }

    @PutMapping("/buses/{id}")
    public ResponseEntity<Bus> updateBus(@PathVariable Long id, @Valid @RequestBody BusAdminDto dto) {
        return ResponseEntity.ok(adminService.saveBus(id, dto));
    }

    // Routes & Stops CRUD
    @PostMapping("/routes")
    public ResponseEntity<Route> createRoute(@Valid @RequestBody RouteAdminDto dto) {
        return ResponseEntity.ok(adminService.saveRoute(null, dto));
    }

    @PutMapping("/routes/{id}")
    public ResponseEntity<Route> updateRoute(@PathVariable Long id, @Valid @RequestBody RouteAdminDto dto) {
        return ResponseEntity.ok(adminService.saveRoute(id, dto));
    }

    @PostMapping("/stops")
    public ResponseEntity<BusStop> createStop(@Valid @RequestBody StopAdminDto dto) {
        return ResponseEntity.ok(adminService.saveStop(null, dto));
    }

    @PutMapping("/stops/{id}")
    public ResponseEntity<BusStop> updateStop(@PathVariable Long id, @Valid @RequestBody StopAdminDto dto) {
        return ResponseEntity.ok(adminService.saveStop(id, dto));
    }

    // Reports & Exports
    @GetMapping("/reports/weekly")
    public ResponseEntity<WeeklyReportDto> getWeeklyReport() {
        return ResponseEntity.ok(adminService.getWeeklyReport());
    }

    @GetMapping("/reports/weekly/pdf")
    public ResponseEntity<byte[]> downloadWeeklyPdf() {
        byte[] pdf = reportExportService.generateWeeklyReportPdf();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=campus-ride-weekly-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/reports/roster/csv")
    public ResponseEntity<byte[]> exportRosterCsv() {
        byte[] csv = reportExportService.generateRosterCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=campus-ride-roster.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    // Broadcast & SOS Management
    @PostMapping("/notifications/broadcast")
    public ResponseEntity<Notification> broadcast(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody BroadcastRequest req) {
        Notification.TargetRole target = Notification.TargetRole.valueOf(req.getTargetRole().toUpperCase());
        Notification saved = notificationSosService.createAndBroadcast(
                req.getTitle() != null && !req.getTitle().isBlank() ? req.getTitle() : "Campus Ride Broadcast",
                req.getMessage(),
                Notification.NotificationType.BROADCAST,
                target,
                principal.getEmail(),
                "ADMIN",
                null);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getNotifications() {
        return ResponseEntity.ok(notificationSosService.getNotificationsForRole(Role.ADMIN));
    }

    @GetMapping("/sos")
    public ResponseEntity<List<SosAlert>> getSosAlerts() {
        return ResponseEntity.ok(notificationSosService.getAllSosAlerts());
    }

    @PatchMapping("/sos/{id}/status")
    public ResponseEntity<SosAlert> updateSosStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(notificationSosService.updateSosStatus(id, SosAlert.SosStatus.valueOf(status.toUpperCase())));
    }
}
