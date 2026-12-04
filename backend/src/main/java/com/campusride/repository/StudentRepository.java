package com.campusride.repository;

import com.campusride.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    Optional<Student> findByPrnNumberIgnoreCase(String prnNumber);
    List<Student> findByAssignedBusId(Long busId);
    List<Student> findByAssignedRouteId(Long routeId);
    List<Student> findByApprovalStatus(Student.ApprovalStatus status);
    long countByApprovalStatus(Student.ApprovalStatus status);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPrnNumberIgnoreCase(String prnNumber);
}
