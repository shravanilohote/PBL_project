package com.campusride.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "buses")
public class Bus {

    public enum RunningStatus {
        RUNNING, IDLE, MAINTENANCE, OFF_DUTY
    }

    public enum GpsSource {
        DEVICE_GPS, DEMO_MODE, OFFLINE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bus_number", nullable = false, unique = true, length = 30)
    private String busNumber;

    @Column(name = "registration_number", nullable = false, unique = true, length = 40)
    private String registrationNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "route_id")
    private Route route;

    @Column(nullable = false)
    private Integer capacity = 45;

    @Column(name = "current_occupancy", nullable = false)
    private Integer currentOccupancy = 0;

    @Column(name = "fuel_percentage", nullable = false)
    private Integer fuelPercentage = 85;

    @Enumerated(EnumType.STRING)
    @Column(name = "running_status", nullable = false, length = 20)
    private RunningStatus runningStatus = RunningStatus.IDLE;

    @Column(name = "current_speed_kmh", nullable = false)
    private Double currentSpeedKmh = 0.0;

    @Column(name = "current_latitude")
    private Double currentLatitude;

    @Column(name = "current_longitude")
    private Double currentLongitude;

    @Column(name = "next_stop_name", length = 120)
    private String nextStopName;

    @Column(name = "eta_minutes", nullable = false)
    private Integer etaMinutes = 5;

    @Enumerated(EnumType.STRING)
    @Column(name = "gps_source", nullable = false, length = 20)
    private GpsSource gpsSource = GpsSource.OFFLINE;

    @Column(name = "last_location_update")
    private Instant lastLocationUpdate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(Integer currentOccupancy) { this.currentOccupancy = currentOccupancy; }

    public Integer getFuelPercentage() { return fuelPercentage; }
    public void setFuelPercentage(Integer fuelPercentage) { this.fuelPercentage = fuelPercentage; }

    public RunningStatus getRunningStatus() { return runningStatus; }
    public void setRunningStatus(RunningStatus runningStatus) { this.runningStatus = runningStatus; }

    public Double getCurrentSpeedKmh() { return currentSpeedKmh; }
    public void setCurrentSpeedKmh(Double currentSpeedKmh) { this.currentSpeedKmh = currentSpeedKmh; }

    public Double getCurrentLatitude() { return currentLatitude; }
    public void setCurrentLatitude(Double currentLatitude) { this.currentLatitude = currentLatitude; }

    public Double getCurrentLongitude() { return currentLongitude; }
    public void setCurrentLongitude(Double currentLongitude) { this.currentLongitude = currentLongitude; }

    public String getNextStopName() { return nextStopName; }
    public void setNextStopName(String nextStopName) { this.nextStopName = nextStopName; }

    public Integer getEtaMinutes() { return etaMinutes; }
    public void setEtaMinutes(Integer etaMinutes) { this.etaMinutes = etaMinutes; }

    public GpsSource getGpsSource() { return gpsSource; }
    public void setGpsSource(GpsSource gpsSource) { this.gpsSource = gpsSource; }

    public Instant getLastLocationUpdate() { return lastLocationUpdate; }
    public void setLastLocationUpdate(Instant lastLocationUpdate) { this.lastLocationUpdate = lastLocationUpdate; }
}
