package com.campusride.repository;

import com.campusride.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate date);
    List<Attendance> findByBusIdAndAttendanceDate(Long busId, LocalDate date);
    List<Attendance> findByAttendanceDate(LocalDate date);
    long countByBusIdAndAttendanceDateAndBoardingStatus(Long busId, LocalDate date, Attendance.BoardingStatus status);
}
