package com.campusride.dto;

import com.campusride.model.Bus;
import com.campusride.model.BusStop;
import com.campusride.model.Notification;
import java.util.List;

public class DashboardDtos {

    public static class StudentDashboardDto {
        private Long studentId;
        private String fullName;
        private String email;
        private String prnNumber;
        private String departmentYear;
        private String phone;
        private String defaultStopName;
        private String boardingStatusToday;
        private Double attendancePercentage;
        private Integer monthlyRides;
        private Boolean notificationsEnabled;

        // Assigned Bus & Driver
        private Long busId;
        private String busNumber;
        private String busRegistration;
        private String driverName;
        private String driverPhone;
        private String runningStatus;
        private Integer etaMinutes;
        private String nextStopName;
        private Double speedKmh;
        private Double busLatitude;
        private Double busLongitude;
        private String gpsSource;

        // Route & Stops
        private Long routeId;
        private String routeName;
        private String routeOrigin;
        private String routeDestination;
        private Integer estimatedDurationMins;
        private Integer frequencyMins;
        private List<BusStop> stops;

        // Pass
        private Long passId;
        private String passCode;
        private String qrToken;
        private String passStatus;
        private String passValidUntil;

        private List<Notification> recentNotifications;

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPrnNumber() { return prnNumber; }
        public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }
        public String getDepartmentYear() { return departmentYear; }
        public void setDepartmentYear(String departmentYear) { this.departmentYear = departmentYear; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getDefaultStopName() { return defaultStopName; }
        public void setDefaultStopName(String defaultStopName) { this.defaultStopName = defaultStopName; }
        public String getBoardingStatusToday() { return boardingStatusToday; }
        public void setBoardingStatusToday(String boardingStatusToday) { this.boardingStatusToday = boardingStatusToday; }
        public Double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(Double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
        public Integer getMonthlyRides() { return monthlyRides; }
        public void setMonthlyRides(Integer monthlyRides) { this.monthlyRides = monthlyRides; }
        public Boolean getNotificationsEnabled() { return notificationsEnabled; }
        public void setNotificationsEnabled(Boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }
        public Long getBusId() { return busId; }
        public void setBusId(Long busId) { this.busId = busId; }
        public String getBusNumber() { return busNumber; }
        public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
        public String getBusRegistration() { return busRegistration; }
        public void setBusRegistration(String busRegistration) { this.busRegistration = busRegistration; }
        public String getDriverName() { return driverName; }
        public void setDriverName(String driverName) { this.driverName = driverName; }
        public String getDriverPhone() { return driverPhone; }
        public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
        public String getRunningStatus() { return runningStatus; }
        public void setRunningStatus(String runningStatus) { this.runningStatus = runningStatus; }
        public Integer getEtaMinutes() { return etaMinutes; }
        public void setEtaMinutes(Integer etaMinutes) { this.etaMinutes = etaMinutes; }
        public String getNextStopName() { return nextStopName; }
        public void setNextStopName(String nextStopName) { this.nextStopName = nextStopName; }
        public Double getSpeedKmh() { return speedKmh; }
        public void setSpeedKmh(Double speedKmh) { this.speedKmh = speedKmh; }
        public Double getBusLatitude() { return busLatitude; }
        public void setBusLatitude(Double busLatitude) { this.busLatitude = busLatitude; }
        public Double getBusLongitude() { return busLongitude; }
        public void setBusLongitude(Double busLongitude) { this.busLongitude = busLongitude; }
        public String getGpsSource() { return gpsSource; }
        public void setGpsSource(String gpsSource) { this.gpsSource = gpsSource; }
        public Long getRouteId() { return routeId; }
        public void setRouteId(Long routeId) { this.routeId = routeId; }
        public String getRouteName() { return routeName; }
        public void setRouteName(String routeName) { this.routeName = routeName; }
        public String getRouteOrigin() { return routeOrigin; }
        public void setRouteOrigin(String routeOrigin) { this.routeOrigin = routeOrigin; }
        public String getRouteDestination() { return routeDestination; }
        public void setRouteDestination(String routeDestination) { this.routeDestination = routeDestination; }
        public Integer getEstimatedDurationMins() { return estimatedDurationMins; }
        public void setEstimatedDurationMins(Integer estimatedDurationMins) { this.estimatedDurationMins = estimatedDurationMins; }
        public Integer getFrequencyMins() { return frequencyMins; }
        public void setFrequencyMins(Integer frequencyMins) { this.frequencyMins = frequencyMins; }
        public List<BusStop> getStops() { return stops; }
        public void setStops(List<BusStop> stops) { this.stops = stops; }
        public Long getPassId() { return passId; }
        public void setPassId(Long passId) { this.passId = passId; }
        public String getPassCode() { return passCode; }
        public void setPassCode(String passCode) { this.passCode = passCode; }
        public String getQrToken() { return qrToken; }
        public void setQrToken(String qrToken) { this.qrToken = qrToken; }
        public String getPassStatus() { return passStatus; }
        public void setPassStatus(String passStatus) { this.passStatus = passStatus; }
        public String getPassValidUntil() { return passValidUntil; }
        public void setPassValidUntil(String passValidUntil) { this.passValidUntil = passValidUntil; }
        public List<Notification> getRecentNotifications() { return recentNotifications; }
        public void setRecentNotifications(List<Notification> recentNotifications) { this.recentNotifications = recentNotifications; }
    }

    public static class RosterStudentItem {
        private Long studentId;
        private String fullName;
        private String prnNumber;
        private String stopName;
        private String scheduledTime;
        private String boardingStatus;
        private Boolean qrVerified;
        private String notifiedAt;

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPrnNumber() { return prnNumber; }
        public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }
        public String getStopName() { return stopName; }
        public void setStopName(String stopName) { this.stopName = stopName; }
        public String getScheduledTime() { return scheduledTime; }
        public void setScheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; }
        public String getBoardingStatus() { return boardingStatus; }
        public void setBoardingStatus(String boardingStatus) { this.boardingStatus = boardingStatus; }
        public Boolean getQrVerified() { return qrVerified; }
        public void setQrVerified(Boolean qrVerified) { this.qrVerified = qrVerified; }
        public String getNotifiedAt() { return notifiedAt; }
        public void setNotifiedAt(String notifiedAt) { this.notifiedAt = notifiedAt; }
    }

    public static class DriverDashboardDto {
        private Long driverId;
        private String fullName;
        private String email;
        private String badgeId;
        private String licenseNumber;
        private String phone;
        private String dutyDepot;
        private String dutyShift;
        private Boolean gpsOnline;
        private Double onTimeRate;
        private Integer totalTrips;
        private String vehicleHealth;

        private Long busId;
        private String busNumber;
        private String busRegistration;
        private Integer busCapacity;
        private Integer passengerCount;
        private String runningStatus;
        private String gpsSource;
        private Double currentLatitude;
        private Double currentLongitude;

        private Long routeId;
        private String routeName;
        private List<BusStop> stops;

        private Long activeTripId;
        private String activeTripStatus;

        private List<RosterStudentItem> roster;
        private List<RosterStudentItem> absentees;
        private List<Notification> alerts;

        public Long getDriverId() { return driverId; }
        public void setDriverId(Long driverId) { this.driverId = driverId; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getBadgeId() { return badgeId; }
        public void setBadgeId(String badgeId) { this.badgeId = badgeId; }
        public String getLicenseNumber() { return licenseNumber; }
        public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getDutyDepot() { return dutyDepot; }
        public void setDutyDepot(String dutyDepot) { this.dutyDepot = dutyDepot; }
        public String getDutyShift() { return dutyShift; }
        public void setDutyShift(String dutyShift) { this.dutyShift = dutyShift; }
        public Boolean getGpsOnline() { return gpsOnline; }
        public void setGpsOnline(Boolean gpsOnline) { this.gpsOnline = gpsOnline; }
        public Double getOnTimeRate() { return onTimeRate; }
        public void setOnTimeRate(Double onTimeRate) { this.onTimeRate = onTimeRate; }
        public Integer getTotalTrips() { return totalTrips; }
        public void setTotalTrips(Integer totalTrips) { this.totalTrips = totalTrips; }
        public String getVehicleHealth() { return vehicleHealth; }
        public void setVehicleHealth(String vehicleHealth) { this.vehicleHealth = vehicleHealth; }
        public Long getBusId() { return busId; }
        public void setBusId(Long busId) { this.busId = busId; }
        public String getBusNumber() { return busNumber; }
        public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
        public String getBusRegistration() { return busRegistration; }
        public void setBusRegistration(String busRegistration) { this.busRegistration = busRegistration; }
        public Integer getBusCapacity() { return busCapacity; }
        public void setBusCapacity(Integer busCapacity) { this.busCapacity = busCapacity; }
        public Integer getPassengerCount() { return passengerCount; }
        public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
        public String getRunningStatus() { return runningStatus; }
        public void setRunningStatus(String runningStatus) { this.runningStatus = runningStatus; }
        public String getGpsSource() { return gpsSource; }
        public void setGpsSource(String gpsSource) { this.gpsSource = gpsSource; }
        public Double getCurrentLatitude() { return currentLatitude; }
        public void setCurrentLatitude(Double currentLatitude) { this.currentLatitude = currentLatitude; }
        public Double getCurrentLongitude() { return currentLongitude; }
        public void setCurrentLongitude(Double currentLongitude) { this.currentLongitude = currentLongitude; }
        public Long getRouteId() { return routeId; }
        public void setRouteId(Long routeId) { this.routeId = routeId; }
        public String getRouteName() { return routeName; }
        public void setRouteName(String routeName) { this.routeName = routeName; }
        public List<BusStop> getStops() { return stops; }
        public void setStops(List<BusStop> stops) { this.stops = stops; }
        public Long getActiveTripId() { return activeTripId; }
        public void setActiveTripId(Long activeTripId) { this.activeTripId = activeTripId; }
        public String getActiveTripStatus() { return activeTripStatus; }
        public void setActiveTripStatus(String activeTripStatus) { this.activeTripStatus = activeTripStatus; }
        public List<RosterStudentItem> getRoster() { return roster; }
        public void setRoster(List<RosterStudentItem> roster) { this.roster = roster; }
        public List<RosterStudentItem> getAbsentees() { return absentees; }
        public void setAbsentees(List<RosterStudentItem> absentees) { this.absentees = absentees; }
        public List<Notification> getAlerts() { return alerts; }
        public void setAlerts(List<Notification> alerts) { this.alerts = alerts; }
    }

    public static class AdminOverviewDto {
        private long activeBuses;
        private long totalBuses;
        private long totalDrivers;
        private long totalStudents;
        private long pendingApprovals;
        private long totalRoutes;
        private long activeSosAlerts;
        private String systemStatus;
        private List<Bus> liveFleet;

        public long getActiveBuses() { return activeBuses; }
        public void setActiveBuses(long activeBuses) { this.activeBuses = activeBuses; }
        public long getTotalBuses() { return totalBuses; }
        public void setTotalBuses(long totalBuses) { this.totalBuses = totalBuses; }
        public long getTotalDrivers() { return totalDrivers; }
        public void setTotalDrivers(long totalDrivers) { this.totalDrivers = totalDrivers; }
        public long getTotalStudents() { return totalStudents; }
        public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
        public long getPendingApprovals() { return pendingApprovals; }
        public void setPendingApprovals(long pendingApprovals) { this.pendingApprovals = pendingApprovals; }
        public long getTotalRoutes() { return totalRoutes; }
        public void setTotalRoutes(long totalRoutes) { this.totalRoutes = totalRoutes; }
        public long getActiveSosAlerts() { return activeSosAlerts; }
        public void setActiveSosAlerts(long activeSosAlerts) { this.activeSosAlerts = activeSosAlerts; }
        public String getSystemStatus() { return systemStatus; }
        public void setSystemStatus(String systemStatus) { this.systemStatus = systemStatus; }
        public List<Bus> getLiveFleet() { return liveFleet; }
        public void setLiveFleet(List<Bus> liveFleet) { this.liveFleet = liveFleet; }
    }

    public static class WeeklyReportDto {
        private long totalWeeklyTrips;
        private double weeklyAttendanceRate;
        private double averageRouteDelayMins;
        private long totalStudentRides;

        public long getTotalWeeklyTrips() { return totalWeeklyTrips; }
        public void setTotalWeeklyTrips(long totalWeeklyTrips) { this.totalWeeklyTrips = totalWeeklyTrips; }
        public double getWeeklyAttendanceRate() { return weeklyAttendanceRate; }
        public void setWeeklyAttendanceRate(double weeklyAttendanceRate) { this.weeklyAttendanceRate = weeklyAttendanceRate; }
        public double getAverageRouteDelayMins() { return averageRouteDelayMins; }
        public void setAverageRouteDelayMins(double averageRouteDelayMins) { this.averageRouteDelayMins = averageRouteDelayMins; }
        public long getTotalStudentRides() { return totalStudentRides; }
        public void setTotalStudentRides(long totalStudentRides) { this.totalStudentRides = totalStudentRides; }
    }
}
