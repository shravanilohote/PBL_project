package com.campusride.config;

import com.campusride.model.*;
import com.campusride.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Seeds realistic demonstration records ONLY when the database tables are empty
 * and campusride.seed.enabled=true. All seeded passwords are BCrypt-hashed.
 */
@Component
public class SampleDataSeeder implements CommandLineRunner {

    @Value("${campusride.seed.enabled:true}")
    private boolean seedEnabled;

    private final RouteRepository routeRepository;
    private final BusStopRepository busStopRepository;
    private final BusRepository busRepository;
    private final DriverRepository driverRepository;
    private final StudentRepository studentRepository;
    private final AdministratorRepository administratorRepository;
    private final BusPassRepository busPassRepository;
    private final TripRepository tripRepository;
    private final AttendanceRepository attendanceRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public SampleDataSeeder(
            RouteRepository routeRepository,
            BusStopRepository busStopRepository,
            BusRepository busRepository,
            DriverRepository driverRepository,
            StudentRepository studentRepository,
            AdministratorRepository administratorRepository,
            BusPassRepository busPassRepository,
            TripRepository tripRepository,
            AttendanceRepository attendanceRepository,
            NotificationRepository notificationRepository,
            PasswordEncoder passwordEncoder) {
        this.routeRepository = routeRepository;
        this.busStopRepository = busStopRepository;
        this.busRepository = busRepository;
        this.driverRepository = driverRepository;
        this.studentRepository = studentRepository;
        this.administratorRepository = administratorRepository;
        this.busPassRepository = busPassRepository;
        this.tripRepository = tripRepository;
        this.attendanceRepository = attendanceRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        // Only seed if core tables are completely empty
        if (routeRepository.count() > 0 || studentRepository.count() > 0) {
            return;
        }

        // 1. Routes
        Route routeA = createRoute("ROUTE_A", "Route A (Zeal College Express)", "Shivaji Nagar Hub",
                "Zeal College of Engineering & Research, Narhe", 34, 10);
        Route routeB = createRoute("ROUTE_B", "Route B (Kothrud Campus Line)", "Kothrud Depot",
                "Zeal College of Engineering & Research, Narhe", 40, 15);
        Route routeC = createRoute("ROUTE_C", "Route C (Hadapsar Express)", "Hadapsar Gadital",
                "Zeal College of Engineering & Research, Narhe", 45, 20);
        Route routeD = createRoute("ROUTE_D", "Route D (Wakad IT Corridor)", "Wakad Chowk",
                "Zeal College of Engineering & Research, Narhe", 50, 20);

        // 2. Stops
        BusStop stopA1 = createStop(routeA, "Shivaji Nagar Gate", 1, "07:30 AM", 18.5204, 73.8567, 0.0);
        BusStop stopA2 = createStop(routeA, "Swargate Chowk", 2, "07:38 AM", 18.5018, 73.8636, 3.2);
        BusStop stopA3 = createStop(routeA, "Katraj Chowk", 3, "07:48 AM", 18.4575, 73.8677, 8.6);
        BusStop stopA4 = createStop(routeA, "Zeal College Campus", 4, "08:04 AM", 18.4485, 73.8242, 13.8);

        BusStop stopB1 = createStop(routeB, "Kothrud Depot", 1, "07:25 AM", 18.5074, 73.8077, 0.0);
        BusStop stopB2 = createStop(routeB, "Karve Nagar", 2, "07:35 AM", 18.4912, 73.8165, 2.5);
        createStop(routeB, "Warje", 3, "07:45 AM", 18.4865, 73.7968, 5.4);
        createStop(routeB, "Sinhagad Road", 4, "07:55 AM", 18.4720, 73.8245, 9.1);
        createStop(routeB, "Zeal College Campus", 5, "08:05 AM", 18.4485, 73.8242, 12.6);

        // 3. Buses
        Bus bus04 = createBus("Bus #04", "MH 12 AB 4091", routeA, 45, 29, 85, Bus.RunningStatus.RUNNING, 42.0, 18.4620, 73.8510, "North Gate", 5, Bus.GpsSource.OFFLINE);
        Bus bus02 = createBus("Bus #02", "MH 12 CD 4092", routeB, 45, 28, 62, Bus.RunningStatus.RUNNING, 38.0, 18.4810, 73.8110, "Katraj Chowk", 7, Bus.GpsSource.OFFLINE);
        Bus bus01 = createBus("Bus #01", "MH 12 EF 4093", routeC, 45, 31, 91, Bus.RunningStatus.RUNNING, 35.0, 18.4980, 73.9120, "Swargate Hub", 9, Bus.GpsSource.OFFLINE);
        createBus("Bus #07", "MH 12 GH 4094", routeD, 40, 18, 74, Bus.RunningStatus.IDLE, 0.0, 18.5912, 73.7615, "Wakad Chowk", 15, Bus.GpsSource.OFFLINE);

        // 4. Drivers
        String driverHash = passwordEncoder.encode("Driver@123");
        Driver rajesh = createDriver("Rajesh Sharma", "driver@campus.edu", driverHash, "DRV-4091", "MH12-2018-0091",
                "+91 98765 43211", bus04, routeA, "Zeal College Bus Depot", false, 168);
        createDriver("Suresh Patil", "suresh.driver@campus.edu", driverHash, "DRV-4092", "MH12-2019-0092",
                "+91 98765 43212", bus02, routeB, "Kothrud Bus Depot", false, 152);
        createDriver("Mahesh Jadhav", "mahesh.driver@campus.edu", driverHash, "DRV-4093", "MH12-2020-0093",
                "+91 98765 43213", bus01, routeC, "Hadapsar Depot", false, 140);

        // 5. Admin
        Administrator admin = new Administrator();
        admin.setFullName("Dr. Vikrant Patil");
        admin.setEmail("admin@campus.edu");
        admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
        admin.setStaffCode("ADM-001");
        admin.setDepartment("Transport Administration • Campus Head");
        admin.setPhone("+91 98765 99887");
        admin.setHqOffice("Zeal College Admin HQ - Room 102");
        administratorRepository.save(admin);

        // 6. Students
        String studentHash = passwordEncoder.encode("Student@123");
        Student shravani = createStudent("Shravani", "shravani@campus.edu", studentHash, "PRN20248901",
                "Computer Engineering • Third Year", "+91 98765 00112", routeA, bus04, stopA1, 96.4, 42, Student.ApprovalStatus.APPROVED);
        Student amit = createStudent("Amit Kumar", "amit@campus.edu", studentHash, "PRN20248902",
                "IT Dept • Second Year", "+91 98765 00113", routeA, bus04, stopA3, 91.0, 36, Student.ApprovalStatus.APPROVED);
        Student priya = createStudent("Priya Sharma", "priya@campus.edu", studentHash, "PRN20248903",
                "Electronics • Third Year", "+91 98765 00114", routeA, bus04, stopA2, 97.5, 44, Student.ApprovalStatus.APPROVED);
        Student rohan = createStudent("Rohan Gupta", "rohan@campus.edu", studentHash, "PRN20248904",
                "Mechanical • Final Year", "+91 98765 00115", routeA, bus04, stopA4, 93.2, 39, Student.ApprovalStatus.APPROVED);

        // Pending approvals for Admin demo
        createStudent("Ananya Deshmukh", "ananya@campus.edu", studentHash, "PRN20248905",
                "Computer Engineering • First Year", "+91 98765 00116", routeB, bus02, stopB1, 100.0, 12, Student.ApprovalStatus.PENDING);
        createStudent("Karan Joshi", "karan@campus.edu", studentHash, "PRN20248906",
                "Civil Engg • Second Year", "+91 98765 00117", routeB, bus02, stopB2, 100.0, 10, Student.ApprovalStatus.PENDING);
        createStudent("Neha Kulkarni", "neha@campus.edu", studentHash, "PRN20248907",
                "AI & DS • First Year", "+91 98765 00118", routeA, bus04, stopA2, 100.0, 8, Student.ApprovalStatus.PENDING);

        // 7. Bus Passes
        createPass(shravani, "PASS-PRN20248901", "CAMPUSRIDE_SHRAVANI_PRN20248901");
        createPass(amit, "PASS-PRN20248902", "CAMPUSRIDE_AMIT_PRN20248902");
        createPass(priya, "PASS-PRN20248903", "CAMPUSRIDE_PRIYA_PRN20248903");
        createPass(rohan, "PASS-PRN20248904", "CAMPUSRIDE_ROHAN_PRN20248904");

        // 8. Trips
        Trip activeTrip = new Trip();
        activeTrip.setBus(bus04);
        activeTrip.setDriver(rajesh);
        activeTrip.setRoute(routeA);
        activeTrip.setTripDate(LocalDate.now());
        activeTrip.setShiftType(Trip.ShiftType.MORNING);
        activeTrip.setStatus(Trip.TripStatus.IN_PROGRESS);
        activeTrip.setPassengerCount(29);
        activeTrip.setDelayMinutes(2.5);
        activeTrip.setGpsMode(Bus.GpsSource.DEMO_MODE);
        activeTrip.setStartedAt(Instant.now());
        tripRepository.save(activeTrip);

        // 9. Today's Attendance
        createAttendance(shravani, bus04, activeTrip, Attendance.BoardingStatus.WAITING, "Shivaji Nagar Gate", false);
        createAttendance(amit, bus04, activeTrip, Attendance.BoardingStatus.NOT_COMING, "Katraj Chowk", false);
        createAttendance(priya, bus04, activeTrip, Attendance.BoardingStatus.ONBOARD, "Swargate Chowk", true);
        createAttendance(rohan, bus04, activeTrip, Attendance.BoardingStatus.WAITING, "Zeal College Campus", false);

        // 10. Notifications
        Notification n1 = new Notification();
        n1.setTitle("Bus #04 Near Stop");
        n1.setMessage("Bus #04 is 500 meters (2 mins) from Shivaji Nagar Gate. Please be ready.");
        n1.setType(Notification.NotificationType.ARRIVAL);
        n1.setTargetRole(Notification.TargetRole.STUDENT);
        n1.setSenderName("Campus Ride Dispatch");
        n1.setSenderRole("SYSTEM");
        n1.setBus(bus04);

        Notification n2 = new Notification();
        n2.setTitle("Student Absence Alert");
        n2.setMessage("Amit Kumar marked NOT COMING TODAY (Stop: Katraj Chowk).");
        n2.setType(Notification.NotificationType.ABSENCE);
        n2.setTargetRole(Notification.TargetRole.DRIVER);
        n2.setSenderName("Amit Kumar");
        n2.setSenderRole("STUDENT");
        n2.setBus(bus04);

        Notification n3 = new Notification();
        n3.setTitle("Morning Fleet Active");
        n3.setMessage("All Pune campus routes operating smoothly with clear visibility.");
        n3.setType(Notification.NotificationType.BROADCAST);
        n3.setTargetRole(Notification.TargetRole.ALL);
        n3.setSenderName("Dr. Vikrant Patil");
        n3.setSenderRole("ADMIN");

        notificationRepository.saveAll(List.of(n1, n2, n3));
    }

    private Route createRoute(String code, String name, String origin, String dest, int duration, int freq) {
        Route r = new Route();
        r.setRouteCode(code);
        r.setRouteName(name);
        r.setOrigin(origin);
        r.setDestination(dest);
        r.setEstimatedDurationMins(duration);
        r.setFrequencyMins(freq);
        r.setIsActive(true);
        return routeRepository.save(r);
    }

    private BusStop createStop(Route route, String name, int order, String time, double lat, double lng, double km) {
        BusStop s = new BusStop();
        s.setRoute(route);
        s.setStopName(name);
        s.setStopOrder(order);
        s.setScheduledTime(time);
        s.setLatitude(lat);
        s.setLongitude(lng);
        s.setDistanceFromStartKm(km);
        return busStopRepository.save(s);
    }

    private Bus createBus(String num, String reg, Route route, int cap, int occ, int fuel,
                          Bus.RunningStatus status, double speed, double lat, double lng,
                          String nextStop, int eta, Bus.GpsSource gpsSource) {
        Bus b = new Bus();
        b.setBusNumber(num);
        b.setRegistrationNumber(reg);
        b.setRoute(route);
        b.setCapacity(cap);
        b.setCurrentOccupancy(occ);
        b.setFuelPercentage(fuel);
        b.setRunningStatus(status);
        b.setCurrentSpeedKmh(speed);
        b.setCurrentLatitude(lat);
        b.setCurrentLongitude(lng);
        b.setNextStopName(nextStop);
        b.setEtaMinutes(eta);
        b.setGpsSource(gpsSource);
        b.setLastLocationUpdate(Instant.now());
        return busRepository.save(b);
    }

    private Driver createDriver(String name, String email, String hash, String badge, String license,
                                String phone, Bus bus, Route route, String depot, boolean gpsOnline, int trips) {
        Driver d = new Driver();
        d.setFullName(name);
        d.setEmail(email);
        d.setPasswordHash(hash);
        d.setBadgeId(badge);
        d.setLicenseNumber(license);
        d.setPhone(phone);
        d.setAssignedBus(bus);
        d.setAssignedRoute(route);
        d.setDutyDepot(depot);
        d.setGpsOnline(gpsOnline);
        d.setTotalTrips(trips);
        d.setOnTimeRate(100.0);
        d.setStatus(Driver.Status.ACTIVE);
        return driverRepository.save(d);
    }

    private Student createStudent(String name, String email, String hash, String prn, String dept, String phone,
                                  Route route, Bus bus, BusStop stop, double att, int rides, Student.ApprovalStatus status) {
        Student s = new Student();
        s.setFullName(name);
        s.setEmail(email);
        s.setPasswordHash(hash);
        s.setPrnNumber(prn);
        s.setDepartmentYear(dept);
        s.setPhone(phone);
        s.setAssignedRoute(route);
        s.setAssignedBus(bus);
        s.setDefaultStop(stop);
        s.setDefaultStopName(stop.getStopName());
        s.setAttendancePercentage(att);
        s.setMonthlyRides(rides);
        s.setApprovalStatus(status);
        return studentRepository.save(s);
    }

    private void createPass(Student student, String code, String token) {
        BusPass pass = new BusPass();
        pass.setStudent(student);
        pass.setPassCode(code);
        pass.setQrToken(token);
        pass.setStatus(BusPass.PassStatus.ACTIVE);
        pass.setValidFrom(LocalDate.of(2026, 1, 1));
        pass.setValidUntil(LocalDate.of(2026, 12, 31));
        busPassRepository.save(pass);
    }

    private void createAttendance(Student student, Bus bus, Trip trip, Attendance.BoardingStatus status, String stop, boolean qrVerified) {
        Attendance a = new Attendance();
        a.setStudent(student);
        a.setBus(bus);
        a.setTrip(trip);
        a.setAttendanceDate(LocalDate.now());
        a.setBoardingStatus(status);
        a.setStopName(stop);
        a.setQrVerified(qrVerified);
        attendanceRepository.save(a);
    }
}
