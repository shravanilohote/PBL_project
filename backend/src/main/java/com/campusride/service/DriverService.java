package com.campusride.service;

import com.campusride.dto.ActionDtos.*;
import com.campusride.dto.DashboardDtos.*;
import com.campusride.model.*;
import com.campusride.repository.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final StudentRepository studentRepository;
    private final BusRepository busRepository;
    private final BusStopRepository busStopRepository;
    private final TripRepository tripRepository;
    private final AttendanceRepository attendanceRepository;
    private final NotificationSosService notificationSosService;
    private final SimpMessagingTemplate messagingTemplate;

    public DriverService(
            DriverRepository driverRepository,
            StudentRepository studentRepository,
            BusRepository busRepository,
            BusStopRepository busStopRepository,
            TripRepository tripRepository,
            AttendanceRepository attendanceRepository,
            NotificationSosService notificationSosService,
            SimpMessagingTemplate messagingTemplate) {
        this.driverRepository = driverRepository;
        this.studentRepository = studentRepository;
        this.busRepository = busRepository;
        this.busStopRepository = busStopRepository;
        this.tripRepository = tripRepository;
        this.attendanceRepository = attendanceRepository;
        this.notificationSosService = notificationSosService;
        this.messagingTemplate = messagingTemplate;
    }

    public DriverDashboardDto getDashboard(String email) {
        Driver d = driverRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
        DriverDashboardDto dto = new DriverDashboardDto();
        dto.setDriverId(d.getId());
        dto.setFullName(d.getFullName());
        dto.setEmail(d.getEmail());
        dto.setBadgeId(d.getBadgeId());
        dto.setLicenseNumber(d.getLicenseNumber());
        dto.setPhone(d.getPhone());
        dto.setDutyDepot(d.getDutyDepot());
        dto.setDutyShift(d.getDutyShift());
        dto.setGpsOnline(d.getGpsOnline());
        dto.setOnTimeRate(d.getOnTimeRate());
        dto.setTotalTrips(d.getTotalTrips());
        dto.setVehicleHealth(d.getVehicleHealth());

        Bus bus = d.getAssignedBus();
        if (bus != null) {
            dto.setBusId(bus.getId());
            dto.setBusNumber(bus.getBusNumber());
            dto.setBusRegistration(bus.getRegistrationNumber());
            dto.setBusCapacity(bus.getCapacity());
            dto.setPassengerCount(bus.getCurrentOccupancy());
            dto.setRunningStatus(bus.getRunningStatus().name());
            dto.setGpsSource(bus.getGpsSource().name());
            dto.setCurrentLatitude(bus.getCurrentLatitude());
            dto.setCurrentLongitude(bus.getCurrentLongitude());
        }

        Route route = d.getAssignedRoute() != null ? d.getAssignedRoute() : (bus != null ? bus.getRoute() : null);
        if (route != null) {
            dto.setRouteId(route.getId());
            dto.setRouteName(route.getRouteName());
            dto.setStops(busStopRepository.findByRouteIdOrderByStopOrderAsc(route.getId()));
        } else {
            dto.setStops(List.of());
        }

        tripRepository.findFirstByDriverIdAndStatusOrderByStartedAtDesc(d.getId(), Trip.TripStatus.IN_PROGRESS)
                .ifPresent(trip -> {
                    dto.setActiveTripId(trip.getId());
                    dto.setActiveTripStatus(trip.getStatus().name());
                });

        // Build roster & absentees for today
        List<Student> students = bus != null
                ? studentRepository.findByAssignedBusId(bus.getId())
                : (route != null ? studentRepository.findByAssignedRouteId(route.getId()) : List.of());

        LocalDate today = LocalDate.now();
        Map<Long, Attendance> todayMap = new HashMap<>();
        if (bus != null) {
            attendanceRepository.findByBusIdAndAttendanceDate(bus.getId(), today)
                    .forEach(a -> todayMap.put(a.getStudent().getId(), a));
        }

        List<RosterStudentItem> roster = new ArrayList<>();
        List<RosterStudentItem> absentees = new ArrayList<>();

        for (Student s : students) {
            if (s.getApprovalStatus() != Student.ApprovalStatus.APPROVED) continue;
            Attendance att = todayMap.get(s.getId());
            RosterStudentItem item = new RosterStudentItem();
            item.setStudentId(s.getId());
            item.setFullName(s.getFullName());
            item.setPrnNumber(s.getPrnNumber());
            item.setStopName(att != null && att.getStopName() != null ? att.getStopName() : s.getDefaultStopName());
            item.setScheduledTime(s.getDefaultStop() != null ? s.getDefaultStop().getScheduledTime() : "07:30 AM");
            String status = att != null ? att.getBoardingStatus().name() : Attendance.BoardingStatus.WAITING.name();
            item.setBoardingStatus(status);
            item.setQrVerified(att != null && Boolean.TRUE.equals(att.getQrVerified()));
            item.setNotifiedAt(att != null ? att.getUpdatedAt().toString() : null);

            roster.add(item);
            if ("NOT_COMING".equals(status)) {
                absentees.add(item);
            }
        }

        dto.setRoster(roster);
        dto.setAbsentees(absentees);
        dto.setAlerts(notificationSosService.getNotificationsForRole(Role.DRIVER));
        return dto;
    }

    @Transactional
    public Trip startTrip(String email, String gpsModeStr) {
        Driver d = driverRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
        Bus bus = d.getAssignedBus();
        Route route = d.getAssignedRoute() != null ? d.getAssignedRoute() : (bus != null ? bus.getRoute() : null);
        if (bus == null || route == null) {
            throw new IllegalStateException("No bus or route assigned to this driver.");
        }

        Bus.GpsSource gpsMode = Bus.GpsSource.DEMO_MODE;
        if ("DEVICE_GPS".equalsIgnoreCase(gpsModeStr)) {
            gpsMode = Bus.GpsSource.DEVICE_GPS;
        }

        Trip existing = tripRepository
                .findFirstByDriverIdAndStatusOrderByStartedAtDesc(d.getId(), Trip.TripStatus.IN_PROGRESS)
                .orElse(null);

        d.setGpsOnline(true);
        driverRepository.save(d);

        bus.setRunningStatus(Bus.RunningStatus.RUNNING);
        bus.setGpsSource(gpsMode);
        bus.setLastLocationUpdate(Instant.now());
        busRepository.save(bus);

        if (existing != null) {
            existing.setGpsMode(gpsMode);
            return tripRepository.save(existing);
        }

        Trip trip = new Trip();
        trip.setBus(bus);
        trip.setDriver(d);
        trip.setRoute(route);
        trip.setTripDate(LocalDate.now());
        trip.setShiftType(Trip.ShiftType.MORNING);
        trip.setStatus(Trip.TripStatus.IN_PROGRESS);
        trip.setPassengerCount(bus.getCurrentOccupancy());
        trip.setGpsMode(gpsMode);
        trip.setStartedAt(Instant.now());
        Trip saved = tripRepository.save(trip);

        notificationSosService.createAndBroadcast(
                "Trip Started: " + bus.getBusNumber(),
                d.getFullName() + " started " + route.getRouteName() + " (" + gpsMode.name() + ").",
                Notification.NotificationType.SYSTEM,
                Notification.TargetRole.STUDENT,
                d.getFullName(),
                "DRIVER",
                bus);

        return saved;
    }

    @Transactional
    public Trip endTrip(String email) {
        Driver d = driverRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
        d.setGpsOnline(false);
        d.setTotalTrips(d.getTotalTrips() + 1);
        driverRepository.save(d);

        Bus bus = d.getAssignedBus();
        if (bus != null) {
            bus.setRunningStatus(Bus.RunningStatus.IDLE);
            bus.setCurrentSpeedKmh(0.0);
            bus.setGpsSource(Bus.GpsSource.OFFLINE);
            bus.setLastLocationUpdate(Instant.now());
            busRepository.save(bus);
        }

        Trip trip = tripRepository
                .findFirstByDriverIdAndStatusOrderByStartedAtDesc(d.getId(), Trip.TripStatus.IN_PROGRESS)
                .orElse(null);
        if (trip != null) {
            trip.setStatus(Trip.TripStatus.COMPLETED);
            trip.setEndedAt(Instant.now());
            trip.setGpsMode(Bus.GpsSource.OFFLINE);
            return tripRepository.save(trip);
        }
        return null;
    }

    @Transactional
    public Bus updateLocation(String email, LocationUpdateRequest req) {
        Driver d = driverRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
        Bus bus = d.getAssignedBus();
        if (bus == null) {
            throw new IllegalStateException("Driver has no assigned bus.");
        }

        Bus.GpsSource gpsSource = "DEVICE_GPS".equalsIgnoreCase(req.getGpsSource())
                ? Bus.GpsSource.DEVICE_GPS
                : Bus.GpsSource.DEMO_MODE;

        d.setGpsOnline(true);
        driverRepository.save(d);

        bus.setCurrentLatitude(req.getLatitude());
        bus.setCurrentLongitude(req.getLongitude());
        bus.setCurrentSpeedKmh(req.getSpeedKmh() != null ? req.getSpeedKmh() : 38.0);
        if (req.getNextStopName() != null && !req.getNextStopName().isBlank()) {
            bus.setNextStopName(req.getNextStopName());
        }
        if (req.getEtaMinutes() != null) {
            bus.setEtaMinutes(req.getEtaMinutes());
        }
        bus.setRunningStatus(Bus.RunningStatus.RUNNING);
        bus.setGpsSource(gpsSource);
        bus.setLastLocationUpdate(Instant.now());
        Bus saved = busRepository.save(bus);

        messagingTemplate.convertAndSend("/topic/bus-location", Map.of(
                "busId", saved.getId(),
                "busNumber", saved.getBusNumber(),
                "latitude", saved.getCurrentLatitude(),
                "longitude", saved.getCurrentLongitude(),
                "speedKmh", saved.getCurrentSpeedKmh(),
                "nextStopName", saved.getNextStopName() != null ? saved.getNextStopName() : "Next Stop",
                "etaMinutes", saved.getEtaMinutes(),
                "gpsSource", saved.getGpsSource().name(),
                "timestamp", Instant.now().toString()
        ));

        return saved;
    }

    /**
     * Broadcasts simulated Demo GPS coordinates over WebSocket in-memory ONLY
     * without persisting temporary demo state to MySQL.
     */
    public Map<String, Object> broadcastDemoLocation(String email, LocationUpdateRequest req) {
        Driver d = driverRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
        Bus bus = d.getAssignedBus();
        if (bus == null) {
            throw new IllegalStateException("Driver has no assigned bus.");
        }

        Map<String, Object> payload = Map.of(
                "busId", bus.getId(),
                "busNumber", bus.getBusNumber(),
                "latitude", req.getLatitude(),
                "longitude", req.getLongitude(),
                "speedKmh", req.getSpeedKmh() != null ? req.getSpeedKmh() : 40.0,
                "nextStopName", req.getNextStopName() != null && !req.getNextStopName().isBlank() ? req.getNextStopName() : "Next Stop",
                "etaMinutes", req.getEtaMinutes() != null ? req.getEtaMinutes() : 4,
                "gpsSource", "DEMO_MODE",
                "timestamp", Instant.now().toString()
        );
        messagingTemplate.convertAndSend("/topic/bus-location", payload);
        return payload;
    }

    @Transactional
    public Attendance updateStudentBoarding(String driverEmail, BoardingUpdateRequest req) {
        Driver d = driverRepository.findByEmailIgnoreCase(driverEmail)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found."));
        Student s = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));

        Attendance.BoardingStatus status = Attendance.BoardingStatus.valueOf(req.getBoardingStatus().toUpperCase());
        LocalDate today = LocalDate.now();
        Attendance att = attendanceRepository.findByStudentIdAndAttendanceDate(s.getId(), today)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setStudent(s);
                    a.setBus(d.getAssignedBus() != null ? d.getAssignedBus() : s.getAssignedBus());
                    a.setAttendanceDate(today);
                    a.setStopName(s.getDefaultStopName());
                    return a;
                });

        att.setBoardingStatus(status);
        att.setUpdatedAt(Instant.now());
        Attendance saved = attendanceRepository.save(att);

        Bus bus = d.getAssignedBus();
        if (bus != null) {
            long onboardCount = attendanceRepository.countByBusIdAndAttendanceDateAndBoardingStatus(
                    bus.getId(), today, Attendance.BoardingStatus.ONBOARD);
            bus.setCurrentOccupancy(Math.max(bus.getCurrentOccupancy(), (int) onboardCount));
            busRepository.save(bus);
        }

        messagingTemplate.convertAndSend("/topic/attendance", Map.of(
                "studentId", s.getId(),
                "studentName", s.getFullName(),
                "boardingStatus", saved.getBoardingStatus().name(),
                "stopName", saved.getStopName() != null ? saved.getStopName() : "Campus Stop",
                "busId", bus != null ? bus.getId() : 0
        ));

        return saved;
    }
}
