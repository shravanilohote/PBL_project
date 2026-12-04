package com.campusride.service;

import com.campusride.dto.ActionDtos.QrVerifyResponse;
import com.campusride.model.*;
import com.campusride.repository.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

@Service
public class BusPassService {

    private final BusPassRepository busPassRepository;
    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final AttendanceRepository attendanceRepository;
    private final TripRepository tripRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public BusPassService(
            BusPassRepository busPassRepository,
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            AttendanceRepository attendanceRepository,
            TripRepository tripRepository,
            SimpMessagingTemplate messagingTemplate) {
        this.busPassRepository = busPassRepository;
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.attendanceRepository = attendanceRepository;
        this.tripRepository = tripRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public BusPass getOrCreatePassForStudent(Long studentId) {
        return busPassRepository.findByStudentId(studentId).orElseGet(() -> {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("Student not found."));
            BusPass pass = new BusPass();
            pass.setStudent(student);
            pass.setPassCode("PASS-" + student.getPrnNumber());
            pass.setQrToken("CAMPUSRIDE_" + student.getPrnNumber());
            pass.setStatus(BusPass.PassStatus.ACTIVE);
            pass.setValidFrom(LocalDate.now());
            pass.setValidUntil(LocalDate.now().plusYears(1));
            return busPassRepository.save(pass);
        });
    }

    public byte[] generateQrImagePng(String qrContent, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, size, size);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate QR code image", e);
        }
    }

    @Transactional
    public QrVerifyResponse verifyPass(String tokenOrCode, String driverEmail) {
        String input = tokenOrCode.trim();
        BusPass pass = busPassRepository.findByQrToken(input)
                .or(() -> busPassRepository.findByPassCode(input))
                .or(() -> studentRepository.findByPrnNumberIgnoreCase(input)
                        .flatMap(s -> busPassRepository.findByStudentId(s.getId())))
                .orElse(null);

        QrVerifyResponse res = new QrVerifyResponse();
        if (pass == null) {
            res.setValid(false);
            res.setStatus("NOT_FOUND");
            res.setMessage("Invalid QR Pass / Pass Code not found.");
            return res;
        }

        Student student = pass.getStudent();
        boolean expired = pass.getValidUntil().isBefore(LocalDate.now()) || pass.getStatus() != BusPass.PassStatus.ACTIVE;

        res.setStudentName(student.getFullName());
        res.setPrnNumber(student.getPrnNumber());
        res.setDepartmentYear(student.getDepartmentYear());
        res.setPassCode(pass.getPassCode());
        res.setStatus(pass.getStatus().name());
        res.setValidUntil(pass.getValidUntil().toString());
        res.setAssignedRoute(student.getAssignedRoute() != null ? student.getAssignedRoute().getRouteName() : "Route A");
        res.setBoardingStop(student.getDefaultStopName());

        if (expired) {
            res.setValid(false);
            res.setMessage("Pass is " + pass.getStatus().name() + " (valid until " + pass.getValidUntil() + ").");
            return res;
        }

        Driver driver = driverEmail != null ? driverRepository.findByEmailIgnoreCase(driverEmail).orElse(null) : null;
        pass.setLastVerifiedAt(Instant.now());
        pass.setLastVerifiedByDriver(driver);
        busPassRepository.save(pass);

        // Mark student ONBOARD for today
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), today)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setStudent(student);
                    a.setBus(student.getAssignedBus());
                    a.setAttendanceDate(today);
                    a.setStopName(student.getDefaultStopName());
                    return a;
                });
        boolean wasAlreadyOnboard = attendance.getBoardingStatus() == Attendance.BoardingStatus.ONBOARD;
        attendance.setBoardingStatus(Attendance.BoardingStatus.ONBOARD);
        attendance.setQrVerified(true);
        attendance.setUpdatedAt(Instant.now());
        if (driver != null && driver.getAssignedBus() != null) {
            attendance.setBus(driver.getAssignedBus());
            tripRepository.findFirstByDriverIdAndStatusOrderByStartedAtDesc(driver.getId(), Trip.TripStatus.IN_PROGRESS)
                    .ifPresent(attendance::setTrip);
            if (!wasAlreadyOnboard) {
                Bus bus = driver.getAssignedBus();
                bus.setCurrentOccupancy(Math.min(bus.getCapacity(), bus.getCurrentOccupancy() + 1));
            }
        }
        attendanceRepository.save(attendance);

        student.setMonthlyRides(student.getMonthlyRides() + 1);
        studentRepository.save(student);

        messagingTemplate.convertAndSend("/topic/attendance", Map.of(
                "studentId", student.getId(),
                "studentName", student.getFullName(),
                "boardingStatus", "ONBOARD",
                "stopName", student.getDefaultStopName() != null ? student.getDefaultStopName() : "Campus Stop",
                "qrVerified", true,
                "busId", attendance.getBus() != null ? attendance.getBus().getId() : 0
        ));

        res.setValid(true);
        res.setMessage("VERIFIED! " + student.getFullName() + " marked ONBOARD.");
        return res;
    }
}
