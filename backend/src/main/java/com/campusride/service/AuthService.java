package com.campusride.service;

import com.campusride.dto.AuthDtos.*;
import com.campusride.model.*;
import com.campusride.repository.*;
import com.campusride.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final AdministratorRepository administratorRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;
    private final BusStopRepository busStopRepository;
    private final BusPassRepository busPassRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${campusride.admin.registration-key}")
    private String adminRegistrationKey;

    @Value("${campusride.google.oauth-client-id:}")
    private String googleClientId;

    @Value("${campusride.google.maps-api-key:}")
    private String googleMapsApiKey;

    public AuthService(
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            AdministratorRepository administratorRepository,
            RouteRepository routeRepository,
            BusRepository busRepository,
            BusStopRepository busStopRepository,
            BusPassRepository busPassRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.administratorRepository = administratorRepository;
        this.routeRepository = routeRepository;
        this.busRepository = busRepository;
        this.busStopRepository = busStopRepository;
        this.busPassRepository = busPassRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public PublicConfigResponse getPublicConfig() {
        boolean googleAuth = googleClientId != null && !googleClientId.isBlank();
        boolean googleMaps = googleMapsApiKey != null && !googleMapsApiKey.isBlank();
        return new PublicConfigResponse(googleAuth, googleAuth ? googleClientId : "", googleMaps, googleMaps ? googleMapsApiKey : "");
    }

    public AuthResponse login(LoginRequest req) {
        String id = req.getIdentifier().trim();
        if (req.getRole() == Role.STUDENT) {
            Student s = studentRepository.findByEmailIgnoreCase(id)
                    .or(() -> studentRepository.findByPrnNumberIgnoreCase(id))
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Student email/PRN or password."));
            if (!passwordEncoder.matches(req.getPassword(), s.getPasswordHash())) {
                throw new IllegalArgumentException("Invalid Student email/PRN or password.");
            }
            if (s.getApprovalStatus() == Student.ApprovalStatus.PENDING) {
                throw new IllegalStateException("Your Student account is pending Admin approval.");
            }
            if (s.getApprovalStatus() == Student.ApprovalStatus.REJECTED) {
                throw new IllegalStateException("Your Student account registration was declined.");
            }
            String token = jwtUtil.generateToken(s.getEmail(), Role.STUDENT, s.getId());
            return new AuthResponse(token, s.getId(), s.getFullName(), s.getEmail(), Role.STUDENT, "Login successful");
        } else if (req.getRole() == Role.DRIVER) {
            Driver d = driverRepository.findByEmailIgnoreCase(id)
                    .or(() -> driverRepository.findByBadgeIdIgnoreCase(id))
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Driver email/Badge ID or password."));
            if (!passwordEncoder.matches(req.getPassword(), d.getPasswordHash())) {
                throw new IllegalArgumentException("Invalid Driver email/Badge ID or password.");
            }
            if (d.getStatus() != Driver.Status.ACTIVE) {
                throw new IllegalStateException("Driver account is not active.");
            }
            String token = jwtUtil.generateToken(d.getEmail(), Role.DRIVER, d.getId());
            return new AuthResponse(token, d.getId(), d.getFullName(), d.getEmail(), Role.DRIVER, "Login successful");
        } else {
            Administrator a = administratorRepository.findByEmailIgnoreCase(id)
                    .or(() -> administratorRepository.findByStaffCodeIgnoreCase(id))
                    .orElseThrow(() -> new IllegalArgumentException("Invalid Admin email/Staff Code or password."));
            if (!passwordEncoder.matches(req.getPassword(), a.getPasswordHash())) {
                throw new IllegalArgumentException("Invalid Admin email/Staff Code or password.");
            }
            String token = jwtUtil.generateToken(a.getEmail(), Role.ADMIN, a.getId());
            return new AuthResponse(token, a.getId(), a.getFullName(), a.getEmail(), Role.ADMIN, "Login successful");
        }
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        String encodedPassword = passwordEncoder.encode(req.getPassword());

        if (req.getRole() == Role.STUDENT) {
            if (isBlank(req.getPrnNumber()) || isBlank(req.getDepartmentYear())) {
                throw new IllegalArgumentException("PRN / Roll Number and Department & Year are required.");
            }
            if (studentRepository.existsByEmailIgnoreCase(email)) {
                throw new IllegalArgumentException("A student account with this email already exists.");
            }
            if (studentRepository.existsByPrnNumberIgnoreCase(req.getPrnNumber().trim())) {
                throw new IllegalArgumentException("A student account with this PRN already exists.");
            }

            Student s = new Student();
            s.setFullName(req.getFullName().trim());
            s.setEmail(email);
            s.setPasswordHash(encodedPassword);
            s.setPrnNumber(req.getPrnNumber().trim().toUpperCase());
            s.setDepartmentYear(req.getDepartmentYear().trim());
            s.setPhone(isBlank(req.getPhone()) ? "+91 98765 00000" : req.getPhone().trim());

            String stopName = isBlank(req.getDefaultStop()) ? "Shivaji Nagar Gate" : req.getDefaultStop().trim();
            s.setDefaultStopName(stopName);
            busStopRepository.findFirstByStopNameIgnoreCase(stopName).ifPresent(stop -> {
                s.setDefaultStop(stop);
                s.setAssignedRoute(stop.getRoute());
                busRepository.findByRouteId(stop.getRoute().getId()).stream().findFirst().ifPresent(s::setAssignedBus);
            });
            if (s.getAssignedRoute() == null) {
                routeRepository.findByRouteCode("ROUTE_A").ifPresent(r -> {
                    s.setAssignedRoute(r);
                    busRepository.findByRouteId(r.getId()).stream().findFirst().ifPresent(s::setAssignedBus);
                });
            }

            s.setAttendancePercentage(100.0);
            s.setMonthlyRides(0);
            s.setApprovalStatus(Student.ApprovalStatus.APPROVED);
            Student saved = studentRepository.save(s);

            // Auto-issue Digital Bus Pass
            BusPass pass = new BusPass();
            pass.setStudent(saved);
            pass.setPassCode("PASS-" + saved.getPrnNumber());
            pass.setQrToken("CAMPUSRIDE_" + saved.getPrnNumber() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            pass.setStatus(BusPass.PassStatus.ACTIVE);
            pass.setValidFrom(LocalDate.now());
            pass.setValidUntil(LocalDate.now().plusYears(1));
            busPassRepository.save(pass);

            String token = jwtUtil.generateToken(saved.getEmail(), Role.STUDENT, saved.getId());
            return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), Role.STUDENT,
                    "Student account created and digital bus pass issued.");

        } else if (req.getRole() == Role.DRIVER) {
            if (isBlank(req.getBadgeId()) || isBlank(req.getLicenseNumber())) {
                throw new IllegalArgumentException("Driver Badge ID and License Number are required.");
            }
            if (driverRepository.existsByEmailIgnoreCase(email)) {
                throw new IllegalArgumentException("A driver account with this email already exists.");
            }
            if (driverRepository.existsByBadgeIdIgnoreCase(req.getBadgeId().trim())) {
                throw new IllegalArgumentException("This Driver Badge ID is already registered.");
            }
            if (driverRepository.existsByLicenseNumberIgnoreCase(req.getLicenseNumber().trim())) {
                throw new IllegalArgumentException("This Driving License Number is already registered.");
            }

            Driver d = new Driver();
            d.setFullName(req.getFullName().trim());
            d.setEmail(email);
            d.setPasswordHash(encodedPassword);
            d.setBadgeId(req.getBadgeId().trim().toUpperCase());
            d.setLicenseNumber(req.getLicenseNumber().trim().toUpperCase());
            d.setPhone(isBlank(req.getPhone()) ? "+91 98765 00000" : req.getPhone().trim());

            String routeHint = isBlank(req.getAssignedRoute()) ? "Route A" : req.getAssignedRoute();
            routeRepository.findByRouteNameContainingIgnoreCase(routeHint.split("\\(")[0].trim())
                    .or(() -> routeRepository.findByRouteCode("ROUTE_A"))
                    .ifPresent(r -> {
                        d.setAssignedRoute(r);
                        busRepository.findByRouteId(r.getId()).stream().findFirst().ifPresent(d::setAssignedBus);
                    });

            d.setStatus(Driver.Status.ACTIVE);
            Driver saved = driverRepository.save(d);
            String token = jwtUtil.generateToken(saved.getEmail(), Role.DRIVER, saved.getId());
            return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), Role.DRIVER,
                    "Driver account created successfully.");

        } else {
            if (isBlank(req.getStaffCode()) || isBlank(req.getAdminSecurityKey())) {
                throw new IllegalArgumentException("Admin Staff Code and Authorization Key are required.");
            }
            if (!adminRegistrationKey.equals(req.getAdminSecurityKey().trim())) {
                throw new IllegalArgumentException("Invalid Campus Admin Authorization Code.");
            }
            if (administratorRepository.existsByEmailIgnoreCase(email)) {
                throw new IllegalArgumentException("An administrator account with this email already exists.");
            }
            if (administratorRepository.existsByStaffCodeIgnoreCase(req.getStaffCode().trim())) {
                throw new IllegalArgumentException("This Admin Staff Code is already registered.");
            }

            Administrator a = new Administrator();
            a.setFullName(req.getFullName().trim());
            a.setEmail(email);
            a.setPasswordHash(encodedPassword);
            a.setStaffCode(req.getStaffCode().trim().toUpperCase());
            a.setPhone(isBlank(req.getPhone()) ? "+91 98765 00000" : req.getPhone().trim());
            Administrator saved = administratorRepository.save(a);

            String token = jwtUtil.generateToken(saved.getEmail(), Role.ADMIN, saved.getId());
            return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), Role.ADMIN,
                    "Administrator account created successfully.");
        }
    }

    @Transactional
    public void resetPassword(ForgotPasswordRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        String code = req.getVerificationCode().trim();
        String newHash = passwordEncoder.encode(req.getNewPassword());

        if (req.getRole() == Role.STUDENT) {
            Student s = studentRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException("Student account not found."));
            if (!s.getPrnNumber().equalsIgnoreCase(code)) {
                throw new IllegalArgumentException("PRN verification failed.");
            }
            s.setPasswordHash(newHash);
            studentRepository.save(s);
        } else if (req.getRole() == Role.DRIVER) {
            Driver d = driverRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException("Driver account not found."));
            if (!d.getBadgeId().equalsIgnoreCase(code)) {
                throw new IllegalArgumentException("Badge ID verification failed.");
            }
            d.setPasswordHash(newHash);
            driverRepository.save(d);
        } else {
            Administrator a = administratorRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException("Admin account not found."));
            if (!a.getStaffCode().equalsIgnoreCase(code)) {
                throw new IllegalArgumentException("Staff Code verification failed.");
            }
            a.setPasswordHash(newHash);
            administratorRepository.save(a);
        }
    }

    private boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
