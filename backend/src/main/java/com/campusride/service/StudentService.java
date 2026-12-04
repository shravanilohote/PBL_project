package com.campusride.service;

import com.campusride.dto.ActionDtos.*;
import com.campusride.dto.DashboardDtos.StudentDashboardDto;
import com.campusride.model.*;
import com.campusride.repository.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final BusStopRepository busStopRepository;
    private final AttendanceRepository attendanceRepository;
    private final BusPassService busPassService;
    private final NotificationSosService notificationSosService;
    private final SimpMessagingTemplate messagingTemplate;

    public StudentService(
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            BusStopRepository busStopRepository,
            AttendanceRepository attendanceRepository,
            BusPassService busPassService,
            NotificationSosService notificationSosService,
            SimpMessagingTemplate messagingTemplate) {
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.busStopRepository = busStopRepository;
        this.attendanceRepository = attendanceRepository;
        this.busPassService = busPassService;
        this.notificationSosService = notificationSosService;
        this.messagingTemplate = messagingTemplate;
    }

    public StudentDashboardDto getDashboard(String email) {
        Student s = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        StudentDashboardDto dto = new StudentDashboardDto();
        dto.setStudentId(s.getId());
        dto.setFullName(s.getFullName());
        dto.setEmail(s.getEmail());
        dto.setPrnNumber(s.getPrnNumber());
        dto.setDepartmentYear(s.getDepartmentYear());
        dto.setPhone(s.getPhone());
        dto.setDefaultStopName(s.getDefaultStopName());
        dto.setAttendancePercentage(s.getAttendancePercentage());
        dto.setMonthlyRides(s.getMonthlyRides());
        dto.setNotificationsEnabled(s.getNotificationsEnabled());

        String todayStatus = attendanceRepository.findByStudentIdAndAttendanceDate(s.getId(), LocalDate.now())
                .map(a -> a.getBoardingStatus().name())
                .orElse(Attendance.BoardingStatus.WAITING.name());
        dto.setBoardingStatusToday(todayStatus);

        Bus bus = s.getAssignedBus();
        if (bus != null) {
            dto.setBusId(bus.getId());
            dto.setBusNumber(bus.getBusNumber());
            dto.setBusRegistration(bus.getRegistrationNumber());
            dto.setRunningStatus(bus.getRunningStatus().name());
            dto.setEtaMinutes(bus.getEtaMinutes());
            dto.setNextStopName(bus.getNextStopName());
            dto.setSpeedKmh(bus.getCurrentSpeedKmh());
            dto.setBusLatitude(bus.getCurrentLatitude());
            dto.setBusLongitude(bus.getCurrentLongitude());
            dto.setGpsSource(bus.getGpsSource().name());

            driverRepository.findFirstByAssignedBusId(bus.getId()).ifPresent(d -> {
                dto.setDriverName(d.getFullName());
                dto.setDriverPhone(d.getPhone());
            });
        }

        Route route = s.getAssignedRoute();
        if (route != null) {
            dto.setRouteId(route.getId());
            dto.setRouteName(route.getRouteName());
            dto.setRouteOrigin(route.getOrigin());
            dto.setRouteDestination(route.getDestination());
            dto.setEstimatedDurationMins(route.getEstimatedDurationMins());
            dto.setFrequencyMins(route.getFrequencyMins());
            dto.setStops(busStopRepository.findByRouteIdOrderByStopOrderAsc(route.getId()));
        } else {
            dto.setStops(List.of());
        }

        BusPass pass = busPassService.getOrCreatePassForStudent(s.getId());
        dto.setPassId(pass.getId());
        dto.setPassCode(pass.getPassCode());
        dto.setQrToken(pass.getQrToken());
        dto.setPassStatus(pass.getStatus().name());
        dto.setPassValidUntil(pass.getValidUntil().toString());

        dto.setRecentNotifications(notificationSosService.getNotificationsForRole(Role.STUDENT));
        return dto;
    }

    @Transactional
    public Attendance updateTodayAttendance(String email, BoardingUpdateRequest req) {
        Student s = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        Attendance.BoardingStatus status = Attendance.BoardingStatus.valueOf(req.getBoardingStatus().toUpperCase());

        LocalDate today = LocalDate.now();
        Attendance att = attendanceRepository.findByStudentIdAndAttendanceDate(s.getId(), today)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setStudent(s);
                    a.setBus(s.getAssignedBus());
                    a.setAttendanceDate(today);
                    return a;
                });

        att.setBoardingStatus(status);
        att.setStopName(req.getStopName() != null && !req.getStopName().isBlank()
                ? req.getStopName()
                : s.getDefaultStopName());
        att.setUpdatedAt(Instant.now());
        if (status == Attendance.BoardingStatus.ONBOARD) {
            att.setQrVerified(true);
            s.setMonthlyRides(s.getMonthlyRides() + 1);
            studentRepository.save(s);
        }
        Attendance saved = attendanceRepository.save(att);

        if (status == Attendance.BoardingStatus.NOT_COMING) {
            notificationSosService.createAndBroadcast(
                    "Student Not Coming Today",
                    s.getFullName() + " marked NOT COMING TODAY (Stop: " + saved.getStopName() + ").",
                    Notification.NotificationType.ABSENCE,
                    Notification.TargetRole.DRIVER,
                    s.getFullName(),
                    "STUDENT",
                    s.getAssignedBus());
        }

        messagingTemplate.convertAndSend("/topic/attendance", Map.of(
                "studentId", s.getId(),
                "studentName", s.getFullName(),
                "boardingStatus", saved.getBoardingStatus().name(),
                "stopName", saved.getStopName() != null ? saved.getStopName() : "Campus Stop",
                "busId", s.getAssignedBus() != null ? s.getAssignedBus().getId() : 0,
                "notifiedAt", saved.getUpdatedAt().toString()
        ));

        return saved;
    }
}
