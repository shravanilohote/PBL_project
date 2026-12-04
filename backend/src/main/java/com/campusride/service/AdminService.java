package com.campusride.service;

import com.campusride.dto.ActionDtos.*;
import com.campusride.dto.DashboardDtos.*;
import com.campusride.model.*;
import com.campusride.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final BusStopRepository busStopRepository;
    private final TripRepository tripRepository;
    private final AttendanceRepository attendanceRepository;
    private final BusPassRepository busPassRepository;
    private final SosAlertRepository sosAlertRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            BusRepository busRepository,
            RouteRepository routeRepository,
            BusStopRepository busStopRepository,
            TripRepository tripRepository,
            AttendanceRepository attendanceRepository,
            BusPassRepository busPassRepository,
            SosAlertRepository sosAlertRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.busRepository = busRepository;
        this.routeRepository = routeRepository;
        this.busStopRepository = busStopRepository;
        this.tripRepository = tripRepository;
        this.attendanceRepository = attendanceRepository;
        this.busPassRepository = busPassRepository;
        this.sosAlertRepository = sosAlertRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AdminOverviewDto getOverview() {
        AdminOverviewDto dto = new AdminOverviewDto();
        dto.setActiveBuses(busRepository.countByRunningStatus(Bus.RunningStatus.RUNNING));
        dto.setTotalBuses(busRepository.count());
        dto.setTotalDrivers(driverRepository.count());
        dto.setTotalStudents(studentRepository.count());
        dto.setPendingApprovals(studentRepository.countByApprovalStatus(Student.ApprovalStatus.PENDING));
        dto.setTotalRoutes(routeRepository.count());
        long activeSos = sosAlertRepository.countByStatus(SosAlert.SosStatus.ACTIVE);
        dto.setActiveSosAlerts(activeSos);
        dto.setSystemStatus(activeSos > 0 ? "SOS ALERT ACTIVE" : "SYSTEM OK");
        dto.setLiveFleet(busRepository.findAll());
        return dto;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional
    public Student saveStudent(Long id, StudentAdminDto dto) {
        Student s = id != null
                ? studentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Student not found."))
                : new Student();

        if (id == null) {
            if (studentRepository.existsByEmailIgnoreCase(dto.getEmail().trim())) {
                throw new IllegalArgumentException("Email already exists.");
            }
            if (studentRepository.existsByPrnNumberIgnoreCase(dto.getPrnNumber().trim())) {
                throw new IllegalArgumentException("PRN already exists.");
            }
            String rawPass = (dto.getPassword() != null && !dto.getPassword().isBlank()) ? dto.getPassword() : "Student@123";
            s.setPasswordHash(passwordEncoder.encode(rawPass));
        }

        s.setFullName(dto.getFullName().trim());
        s.setEmail(dto.getEmail().trim().toLowerCase());
        s.setPrnNumber(dto.getPrnNumber().trim().toUpperCase());
        s.setDepartmentYear(dto.getDepartmentYear().trim());
        s.setPhone(dto.getPhone());
        if (dto.getDefaultStopName() != null) {
            s.setDefaultStopName(dto.getDefaultStopName().trim());
            busStopRepository.findFirstByStopNameIgnoreCase(dto.getDefaultStopName().trim()).ifPresent(s::setDefaultStop);
        }
        if (dto.getAssignedBusId() != null) {
            busRepository.findById(dto.getAssignedBusId()).ifPresent(s::setAssignedBus);
        }
        if (dto.getAssignedRouteId() != null) {
            routeRepository.findById(dto.getAssignedRouteId()).ifPresent(s::setAssignedRoute);
        }
        if (dto.getApprovalStatus() != null) {
            s.setApprovalStatus(Student.ApprovalStatus.valueOf(dto.getApprovalStatus().toUpperCase()));
        }

        Student saved = studentRepository.save(s);

        if (busPassRepository.findByStudentId(saved.getId()).isEmpty()) {
            BusPass pass = new BusPass();
            pass.setStudent(saved);
            pass.setPassCode("PASS-" + saved.getPrnNumber());
            pass.setQrToken("CAMPUSRIDE_" + saved.getPrnNumber() + "_" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            pass.setStatus(BusPass.PassStatus.ACTIVE);
            pass.setValidFrom(LocalDate.now());
            pass.setValidUntil(LocalDate.now().plusYears(1));
            busPassRepository.save(pass);
        }
        return saved;
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("Student not found.");
        }
        studentRepository.deleteById(id);
    }

    @Transactional
    public int approvePendingStudents() {
        List<Student> pending = studentRepository.findByApprovalStatus(Student.ApprovalStatus.PENDING);
        for (Student s : pending) {
            s.setApprovalStatus(Student.ApprovalStatus.APPROVED);
            if (busPassRepository.findByStudentId(s.getId()).isEmpty()) {
                BusPass pass = new BusPass();
                pass.setStudent(s);
                pass.setPassCode("PASS-" + s.getPrnNumber());
                pass.setQrToken("CAMPUSRIDE_" + s.getPrnNumber() + "_" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                pass.setStatus(BusPass.PassStatus.ACTIVE);
                pass.setValidFrom(LocalDate.now());
                pass.setValidUntil(LocalDate.now().plusYears(1));
                busPassRepository.save(pass);
            }
        }
        studentRepository.saveAll(pending);
        return pending.size();
    }

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    @Transactional
    public Driver saveDriver(Long id, DriverAdminDto dto) {
        Driver d = id != null
                ? driverRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Driver not found."))
                : new Driver();

        if (id == null) {
            if (driverRepository.existsByEmailIgnoreCase(dto.getEmail().trim())) {
                throw new IllegalArgumentException("Driver email already exists.");
            }
            String rawPass = (dto.getPassword() != null && !dto.getPassword().isBlank()) ? dto.getPassword() : "Driver@123";
            d.setPasswordHash(passwordEncoder.encode(rawPass));
        }

        d.setFullName(dto.getFullName().trim());
        d.setEmail(dto.getEmail().trim().toLowerCase());
        d.setBadgeId(dto.getBadgeId().trim().toUpperCase());
        d.setLicenseNumber(dto.getLicenseNumber().trim().toUpperCase());
        d.setPhone(dto.getPhone());
        if (dto.getDutyDepot() != null && !dto.getDutyDepot().isBlank()) d.setDutyDepot(dto.getDutyDepot());
        if (dto.getDutyShift() != null && !dto.getDutyShift().isBlank()) d.setDutyShift(dto.getDutyShift());
        if (dto.getAssignedBusId() != null) {
            busRepository.findById(dto.getAssignedBusId()).ifPresent(d::setAssignedBus);
        }
        if (dto.getAssignedRouteId() != null) {
            routeRepository.findById(dto.getAssignedRouteId()).ifPresent(d::setAssignedRoute);
        }
        return driverRepository.save(d);
    }

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    @Transactional
    public Bus saveBus(Long id, BusAdminDto dto) {
        Bus b = id != null
                ? busRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Bus not found."))
                : new Bus();
        b.setBusNumber(dto.getBusNumber().trim());
        b.setRegistrationNumber(dto.getRegistrationNumber().trim().toUpperCase());
        b.setCapacity(dto.getCapacity() != null ? dto.getCapacity() : 45);
        b.setFuelPercentage(dto.getFuelPercentage() != null ? dto.getFuelPercentage() : 85);
        if (dto.getRunningStatus() != null) {
            b.setRunningStatus(Bus.RunningStatus.valueOf(dto.getRunningStatus().toUpperCase()));
        }
        b.setNextStopName(dto.getNextStopName());
        if (dto.getRouteId() != null) {
            routeRepository.findById(dto.getRouteId()).ifPresent(b::setRoute);
        }
        return busRepository.save(b);
    }

    @Transactional
    public Route saveRoute(Long id, RouteAdminDto dto) {
        Route r = id != null
                ? routeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Route not found."))
                : new Route();
        r.setRouteCode(dto.getRouteCode().trim().toUpperCase());
        r.setRouteName(dto.getRouteName().trim());
        r.setOrigin(dto.getOrigin().trim());
        r.setDestination(dto.getDestination().trim());
        r.setEstimatedDurationMins(dto.getEstimatedDurationMins() != null ? dto.getEstimatedDurationMins() : 35);
        r.setFrequencyMins(dto.getFrequencyMins() != null ? dto.getFrequencyMins() : 10);
        return routeRepository.save(r);
    }

    @Transactional
    public BusStop saveStop(Long id, StopAdminDto dto) {
        Route route = routeRepository.findById(dto.getRouteId())
                .orElseThrow(() -> new IllegalArgumentException("Route not found."));
        BusStop stop = id != null
                ? busStopRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Bus stop not found."))
                : new BusStop();
        stop.setRoute(route);
        stop.setStopName(dto.getStopName().trim());
        stop.setStopOrder(dto.getStopOrder());
        stop.setScheduledTime(dto.getScheduledTime().trim());
        stop.setLatitude(dto.getLatitude());
        stop.setLongitude(dto.getLongitude());
        stop.setDistanceFromStartKm(dto.getDistanceFromStartKm() != null ? dto.getDistanceFromStartKm() : 0.0);
        return busStopRepository.save(stop);
    }

    public WeeklyReportDto getWeeklyReport() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(7);
        List<Trip> trips = tripRepository.findByTripDateBetween(start, end);
        List<Student> students = studentRepository.findAll();

        WeeklyReportDto report = new WeeklyReportDto();
        long tripCount = trips.isEmpty() ? 0 : trips.size();
        report.setTotalWeeklyTrips(tripCount);

        double avgDelay = trips.stream()
                .mapToDouble(Trip::getDelayMinutes)
                .average()
                .orElse(0.0);
        report.setAverageRouteDelayMins(Math.round(avgDelay * 10.0) / 10.0);

        double avgAttendance = students.stream()
                .mapToDouble(Student::getAttendancePercentage)
                .average()
                .orElse(0.0);
        report.setWeeklyAttendanceRate(Math.round(avgAttendance * 10.0) / 10.0);

        long totalRides = students.stream()
                .mapToLong(Student::getMonthlyRides)
                .sum();
        report.setTotalStudentRides(totalRides);

        return report;
    }
}
