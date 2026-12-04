package com.campusride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ActionDtos {

    public static class LocationUpdateRequest {
        @NotNull(message = "Latitude is required")
        private Double latitude;
        @NotNull(message = "Longitude is required")
        private Double longitude;
        private Double speedKmh = 0.0;
        private String nextStopName;
        private Integer etaMinutes = 5;
        private String gpsSource = "DEVICE_GPS"; // DEVICE_GPS or DEMO_MODE

        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        public Double getSpeedKmh() { return speedKmh; }
        public void setSpeedKmh(Double speedKmh) { this.speedKmh = speedKmh; }
        public String getNextStopName() { return nextStopName; }
        public void setNextStopName(String nextStopName) { this.nextStopName = nextStopName; }
        public Integer getEtaMinutes() { return etaMinutes; }
        public void setEtaMinutes(Integer etaMinutes) { this.etaMinutes = etaMinutes; }
        public String getGpsSource() { return gpsSource; }
        public void setGpsSource(String gpsSource) { this.gpsSource = gpsSource; }
    }

    public static class BoardingUpdateRequest {
        private Long studentId;
        @NotBlank(message = "Boarding status is required")
        private String boardingStatus; // WAITING, ONBOARD, NOT_COMING, DROPPED_OFF
        private String stopName;

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getBoardingStatus() { return boardingStatus; }
        public void setBoardingStatus(String boardingStatus) { this.boardingStatus = boardingStatus; }
        public String getStopName() { return stopName; }
        public void setStopName(String stopName) { this.stopName = stopName; }
    }

    public static class QrVerifyRequest {
        @NotBlank(message = "QR token or pass code is required")
        private String tokenOrCode;

        public String getTokenOrCode() { return tokenOrCode; }
        public void setTokenOrCode(String tokenOrCode) { this.tokenOrCode = tokenOrCode; }
    }

    public static class QrVerifyResponse {
        private boolean valid;
        private String message;
        private String studentName;
        private String prnNumber;
        private String departmentYear;
        private String passCode;
        private String status;
        private String validUntil;
        private String assignedRoute;
        private String boardingStop;

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public String getPrnNumber() { return prnNumber; }
        public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }
        public String getDepartmentYear() { return departmentYear; }
        public void setDepartmentYear(String departmentYear) { this.departmentYear = departmentYear; }
        public String getPassCode() { return passCode; }
        public void setPassCode(String passCode) { this.passCode = passCode; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getValidUntil() { return validUntil; }
        public void setValidUntil(String validUntil) { this.validUntil = validUntil; }
        public String getAssignedRoute() { return assignedRoute; }
        public void setAssignedRoute(String assignedRoute) { this.assignedRoute = assignedRoute; }
        public String getBoardingStop() { return boardingStop; }
        public void setBoardingStop(String boardingStop) { this.boardingStop = boardingStop; }
    }

    public static class ProfileUpdateRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;
        private String phone;
        private String code;       // PRN / Badge ID / Staff Code
        private String department; // Dept & Year / License No / Directorate Dept
        private String routeName;
        private String stopName;
        private Boolean notificationsEnabled;

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getRouteName() { return routeName; }
        public void setRouteName(String routeName) { this.routeName = routeName; }
        public String getStopName() { return stopName; }
        public void setStopName(String stopName) { this.stopName = stopName; }
        public Boolean getNotificationsEnabled() { return notificationsEnabled; }
        public void setNotificationsEnabled(Boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }
    }

    public static class BroadcastRequest {
        private String title = "Campus Ride Alert";
        @NotBlank(message = "Message is required")
        private String message;
        private String targetRole = "ALL"; // ALL, STUDENT, DRIVER

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getTargetRole() { return targetRole; }
        public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    }

    public static class SosRequest {
        private Double latitude;
        private Double longitude;
        private String message = "Emergency SOS triggered from Campus Ride portal";

        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class StudentAdminDto {
        private Long id;
        @NotBlank private String fullName;
        @NotBlank private String email;
        private String password;
        @NotBlank private String prnNumber;
        @NotBlank private String departmentYear;
        private String phone;
        private Long assignedBusId;
        private Long assignedRouteId;
        private String defaultStopName;
        private String approvalStatus;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getPrnNumber() { return prnNumber; }
        public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }
        public String getDepartmentYear() { return departmentYear; }
        public void setDepartmentYear(String departmentYear) { this.departmentYear = departmentYear; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Long getAssignedBusId() { return assignedBusId; }
        public void setAssignedBusId(Long assignedBusId) { this.assignedBusId = assignedBusId; }
        public Long getAssignedRouteId() { return assignedRouteId; }
        public void setAssignedRouteId(Long assignedRouteId) { this.assignedRouteId = assignedRouteId; }
        public String getDefaultStopName() { return defaultStopName; }
        public void setDefaultStopName(String defaultStopName) { this.defaultStopName = defaultStopName; }
        public String getApprovalStatus() { return approvalStatus; }
        public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    }

    public static class DriverAdminDto {
        private Long id;
        @NotBlank private String fullName;
        @NotBlank private String email;
        private String password;
        @NotBlank private String badgeId;
        @NotBlank private String licenseNumber;
        private String phone;
        private Long assignedBusId;
        private Long assignedRouteId;
        private String dutyDepot;
        private String dutyShift;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getBadgeId() { return badgeId; }
        public void setBadgeId(String badgeId) { this.badgeId = badgeId; }
        public String getLicenseNumber() { return licenseNumber; }
        public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Long getAssignedBusId() { return assignedBusId; }
        public void setAssignedBusId(Long assignedBusId) { this.assignedBusId = assignedBusId; }
        public Long getAssignedRouteId() { return assignedRouteId; }
        public void setAssignedRouteId(Long assignedRouteId) { this.assignedRouteId = assignedRouteId; }
        public String getDutyDepot() { return dutyDepot; }
        public void setDutyDepot(String dutyDepot) { this.dutyDepot = dutyDepot; }
        public String getDutyShift() { return dutyShift; }
        public void setDutyShift(String dutyShift) { this.dutyShift = dutyShift; }
    }

    public static class BusAdminDto {
        @NotBlank private String busNumber;
        @NotBlank private String registrationNumber;
        private Long routeId;
        private Integer capacity = 45;
        private Integer fuelPercentage = 85;
        private String runningStatus = "IDLE";
        private String nextStopName;

        public String getBusNumber() { return busNumber; }
        public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public Long getRouteId() { return routeId; }
        public void setRouteId(Long routeId) { this.routeId = routeId; }
        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }
        public Integer getFuelPercentage() { return fuelPercentage; }
        public void setFuelPercentage(Integer fuelPercentage) { this.fuelPercentage = fuelPercentage; }
        public String getRunningStatus() { return runningStatus; }
        public void setRunningStatus(String runningStatus) { this.runningStatus = runningStatus; }
        public String getNextStopName() { return nextStopName; }
        public void setNextStopName(String nextStopName) { this.nextStopName = nextStopName; }
    }

    public static class RouteAdminDto {
        @NotBlank private String routeCode;
        @NotBlank private String routeName;
        @NotBlank private String origin;
        @NotBlank private String destination;
        private Integer estimatedDurationMins = 35;
        private Integer frequencyMins = 10;

        public String getRouteCode() { return routeCode; }
        public void setRouteCode(String routeCode) { this.routeCode = routeCode; }
        public String getRouteName() { return routeName; }
        public void setRouteName(String routeName) { this.routeName = routeName; }
        public String getOrigin() { return origin; }
        public void setOrigin(String origin) { this.origin = origin; }
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }
        public Integer getEstimatedDurationMins() { return estimatedDurationMins; }
        public void setEstimatedDurationMins(Integer estimatedDurationMins) { this.estimatedDurationMins = estimatedDurationMins; }
        public Integer getFrequencyMins() { return frequencyMins; }
        public void setFrequencyMins(Integer frequencyMins) { this.frequencyMins = frequencyMins; }
    }

    public static class StopAdminDto {
        @NotNull private Long routeId;
        @NotBlank private String stopName;
        @NotNull private Integer stopOrder;
        @NotBlank private String scheduledTime;
        @NotNull private Double latitude;
        @NotNull private Double longitude;
        private Double distanceFromStartKm = 0.0;

        public Long getRouteId() { return routeId; }
        public void setRouteId(Long routeId) { this.routeId = routeId; }
        public String getStopName() { return stopName; }
        public void setStopName(String stopName) { this.stopName = stopName; }
        public Integer getStopOrder() { return stopOrder; }
        public void setStopOrder(Integer stopOrder) { this.stopOrder = stopOrder; }
        public String getScheduledTime() { return scheduledTime; }
        public void setScheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; }
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        public Double getDistanceFromStartKm() { return distanceFromStartKm; }
        public void setDistanceFromStartKm(Double distanceFromStartKm) { this.distanceFromStartKm = distanceFromStartKm; }
    }
}
