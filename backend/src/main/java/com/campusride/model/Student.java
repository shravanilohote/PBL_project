package com.campusride.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "students")
public class Student {

    public enum ApprovalStatus {
        APPROVED, PENDING, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "prn_number", nullable = false, unique = true, length = 50)
    private String prnNumber;

    @Column(name = "department_year", nullable = false, length = 120)
    private String departmentYear;

    @Column(length = 30)
    private String phone;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_route_id")
    private Route assignedRoute;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_bus_id")
    private Bus assignedBus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_stop_id")
    private BusStop defaultStop;

    @Column(name = "default_stop_name", length = 120)
    private String defaultStopName;

    @Column(name = "attendance_percentage", nullable = false)
    private Double attendancePercentage = 95.0;

    @Column(name = "monthly_rides", nullable = false)
    private Integer monthlyRides = 0;

    @Column(name = "notifications_enabled", nullable = false)
    private Boolean notificationsEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 20)
    private ApprovalStatus approvalStatus = ApprovalStatus.APPROVED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPrnNumber() { return prnNumber; }
    public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }

    public String getDepartmentYear() { return departmentYear; }
    public void setDepartmentYear(String departmentYear) { this.departmentYear = departmentYear; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Route getAssignedRoute() { return assignedRoute; }
    public void setAssignedRoute(Route assignedRoute) { this.assignedRoute = assignedRoute; }

    public Bus getAssignedBus() { return assignedBus; }
    public void setAssignedBus(Bus assignedBus) { this.assignedBus = assignedBus; }

    public BusStop getDefaultStop() { return defaultStop; }
    public void setDefaultStop(BusStop defaultStop) { this.defaultStop = defaultStop; }

    public String getDefaultStopName() { return defaultStopName; }
    public void setDefaultStopName(String defaultStopName) { this.defaultStopName = defaultStopName; }

    public Double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(Double attendancePercentage) { this.attendancePercentage = attendancePercentage; }

    public Integer getMonthlyRides() { return monthlyRides; }
    public void setMonthlyRides(Integer monthlyRides) { this.monthlyRides = monthlyRides; }

    public Boolean getNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(Boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
