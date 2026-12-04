package com.campusride.controller;

import com.campusride.dto.ActionDtos.BoardingUpdateRequest;
import com.campusride.dto.DashboardDtos.StudentDashboardDto;
import com.campusride.model.Attendance;
import com.campusride.model.Notification;
import com.campusride.model.Role;
import com.campusride.security.CampusUserPrincipal;
import com.campusride.service.NotificationSosService;
import com.campusride.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;
    private final NotificationSosService notificationSosService;

    public StudentController(StudentService studentService, NotificationSosService notificationSosService) {
        this.studentService = studentService;
        this.notificationSosService = notificationSosService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardDto> getDashboard(@AuthenticationPrincipal CampusUserPrincipal principal) {
        return ResponseEntity.ok(studentService.getDashboard(principal.getEmail()));
    }

    @PostMapping("/attendance")
    public ResponseEntity<Map<String, Object>> updateAttendance(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody BoardingUpdateRequest request) {
        Attendance saved = studentService.updateTodayAttendance(principal.getEmail(), request);
        return ResponseEntity.ok(Map.of(
                "boardingStatus", saved.getBoardingStatus().name(),
                "stopName", saved.getStopName() != null ? saved.getStopName() : "",
                "updatedAt", saved.getUpdatedAt().toString()
        ));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getNotifications() {
        return ResponseEntity.ok(notificationSosService.getNotificationsForRole(Role.STUDENT));
    }
}
