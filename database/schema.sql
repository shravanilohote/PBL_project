-- ============================================================================
-- CAMPUS RIDE - Smart Campus Transportation & Live Location
-- MySQL Database Schema (11 Tables)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS campus_ride
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_ride;

-- Drop tables in reverse dependency order for clean re-initialization
DROP TABLE IF EXISTS sos_alerts;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS trips;
DROP TABLE IF EXISTS bus_passes;
DROP TABLE IF EXISTS administrators;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS drivers;
DROP TABLE IF EXISTS buses;
DROP TABLE IF EXISTS bus_stops;
DROP TABLE IF EXISTS routes;

-- 1. Routes Table
CREATE TABLE routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_code VARCHAR(30) NOT NULL UNIQUE,
    route_name VARCHAR(120) NOT NULL,
    origin VARCHAR(120) NOT NULL,
    destination VARCHAR(120) NOT NULL,
    estimated_duration_mins INT NOT NULL DEFAULT 35,
    frequency_mins INT NOT NULL DEFAULT 10,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Bus Stops Table
CREATE TABLE bus_stops (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    stop_name VARCHAR(120) NOT NULL,
    stop_order INT NOT NULL,
    scheduled_time VARCHAR(20) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    distance_from_start_km DOUBLE NOT NULL DEFAULT 0.0,
    CONSTRAINT fk_bus_stops_route FOREIGN KEY (route_id) REFERENCES routes(id) ON DELETE CASCADE,
    CONSTRAINT uk_route_stop_order UNIQUE (route_id, stop_order)
) ENGINE=InnoDB;

-- 3. Buses Table
CREATE TABLE buses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bus_number VARCHAR(30) NOT NULL UNIQUE,
    registration_number VARCHAR(40) NOT NULL UNIQUE,
    route_id BIGINT NULL,
    capacity INT NOT NULL DEFAULT 45,
    current_occupancy INT NOT NULL DEFAULT 0,
    fuel_percentage INT NOT NULL DEFAULT 85,
    running_status ENUM('RUNNING', 'IDLE', 'MAINTENANCE', 'OFF_DUTY') NOT NULL DEFAULT 'IDLE',
    current_speed_kmh DOUBLE NOT NULL DEFAULT 0.0,
    current_latitude DOUBLE NULL,
    current_longitude DOUBLE NULL,
    next_stop_name VARCHAR(120) NULL,
    eta_minutes INT NOT NULL DEFAULT 5,
    gps_source ENUM('DEVICE_GPS', 'DEMO_MODE', 'OFFLINE') NOT NULL DEFAULT 'OFFLINE',
    last_location_update TIMESTAMP NULL,
    CONSTRAINT fk_buses_route FOREIGN KEY (route_id) REFERENCES routes(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. Drivers Table
CREATE TABLE drivers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    badge_id VARCHAR(50) NOT NULL UNIQUE,
    license_number VARCHAR(60) NOT NULL UNIQUE,
    phone VARCHAR(30) NULL,
    assigned_bus_id BIGINT NULL,
    assigned_route_id BIGINT NULL,
    duty_depot VARCHAR(120) NOT NULL DEFAULT 'Zeal College Bus Depot',
    duty_shift VARCHAR(60) NOT NULL DEFAULT '07:30 AM – 06:15 PM',
    gps_online BOOLEAN NOT NULL DEFAULT FALSE,
    on_time_rate DOUBLE NOT NULL DEFAULT 100.0,
    total_trips INT NOT NULL DEFAULT 0,
    vehicle_health VARCHAR(40) NOT NULL DEFAULT 'GOOD',
    status ENUM('ACTIVE', 'PENDING', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drivers_bus FOREIGN KEY (assigned_bus_id) REFERENCES buses(id) ON DELETE SET NULL,
    CONSTRAINT fk_drivers_route FOREIGN KEY (assigned_route_id) REFERENCES routes(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 5. Students Table
CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    prn_number VARCHAR(50) NOT NULL UNIQUE,
    department_year VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NULL,
    assigned_route_id BIGINT NULL,
    assigned_bus_id BIGINT NULL,
    default_stop_id BIGINT NULL,
    default_stop_name VARCHAR(120) NULL,
    attendance_percentage DOUBLE NOT NULL DEFAULT 95.0,
    monthly_rides INT NOT NULL DEFAULT 0,
    notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    approval_status ENUM('APPROVED', 'PENDING', 'REJECTED') NOT NULL DEFAULT 'APPROVED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_students_route FOREIGN KEY (assigned_route_id) REFERENCES routes(id) ON DELETE SET NULL,
    CONSTRAINT fk_students_bus FOREIGN KEY (assigned_bus_id) REFERENCES buses(id) ON DELETE SET NULL,
    CONSTRAINT fk_students_stop FOREIGN KEY (default_stop_id) REFERENCES bus_stops(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Administrators Table
CREATE TABLE administrators (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    staff_code VARCHAR(50) NOT NULL UNIQUE,
    department VARCHAR(120) NOT NULL DEFAULT 'Transport Administration • Campus Head',
    phone VARCHAR(30) NULL,
    hq_office VARCHAR(120) NOT NULL DEFAULT 'Zeal College Admin HQ - Room 102',
    clearance_level VARCHAR(40) NOT NULL DEFAULT 'LEVEL 4',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 7. Bus Passes Table
CREATE TABLE bus_passes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL UNIQUE,
    pass_code VARCHAR(80) NOT NULL UNIQUE,
    qr_token VARCHAR(255) NOT NULL UNIQUE,
    status ENUM('ACTIVE', 'EXPIRED', 'REVOKED') NOT NULL DEFAULT 'ACTIVE',
    valid_from DATE NOT NULL,
    valid_until DATE NOT NULL,
    last_verified_at TIMESTAMP NULL,
    last_verified_by_driver_id BIGINT NULL,
    CONSTRAINT fk_bus_passes_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_bus_passes_driver FOREIGN KEY (last_verified_by_driver_id) REFERENCES drivers(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 8. Trips Table
CREATE TABLE trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bus_id BIGINT NOT NULL,
    driver_id BIGINT NOT NULL,
    route_id BIGINT NOT NULL,
    trip_date DATE NOT NULL,
    shift_type ENUM('MORNING', 'EVENING', 'SPECIAL') NOT NULL DEFAULT 'MORNING',
    status ENUM('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'IN_PROGRESS',
    passenger_count INT NOT NULL DEFAULT 0,
    delay_minutes DOUBLE NOT NULL DEFAULT 0.0,
    gps_mode ENUM('DEVICE_GPS', 'DEMO_MODE', 'OFFLINE') NOT NULL DEFAULT 'OFFLINE',
    started_at TIMESTAMP NULL,
    ended_at TIMESTAMP NULL,
    CONSTRAINT fk_trips_bus FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE CASCADE,
    CONSTRAINT fk_trips_driver FOREIGN KEY (driver_id) REFERENCES drivers(id) ON DELETE CASCADE,
    CONSTRAINT fk_trips_route FOREIGN KEY (route_id) REFERENCES routes(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. Attendance Table
CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    bus_id BIGINT NULL,
    trip_id BIGINT NULL,
    attendance_date DATE NOT NULL,
    boarding_status ENUM('WAITING', 'ONBOARD', 'NOT_COMING', 'DROPPED_OFF') NOT NULL DEFAULT 'WAITING',
    stop_name VARCHAR(120) NULL,
    qr_verified BOOLEAN NOT NULL DEFAULT FALSE,
    notified_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_bus FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE SET NULL,
    CONSTRAINT fk_attendance_trip FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE SET NULL,
    CONSTRAINT uk_student_attendance_date UNIQUE (student_id, attendance_date)
) ENGINE=InnoDB;

-- 10. Notifications Table
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('BROADCAST', 'ARRIVAL', 'ABSENCE', 'SYSTEM', 'SOS') NOT NULL DEFAULT 'BROADCAST',
    target_role ENUM('ALL', 'STUDENT', 'DRIVER', 'ADMIN') NOT NULL DEFAULT 'ALL',
    sender_name VARCHAR(120) NULL,
    sender_role VARCHAR(30) NULL,
    bus_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_bus FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 11. SOS Alerts Table
CREATE TABLE sos_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reporter_email VARCHAR(150) NOT NULL,
    reporter_name VARCHAR(120) NOT NULL,
    reporter_role ENUM('STUDENT', 'DRIVER', 'ADMIN') NOT NULL,
    bus_id BIGINT NULL,
    latitude DOUBLE NULL,
    longitude DOUBLE NULL,
    message VARCHAR(255) NULL,
    status ENUM('ACTIVE', 'ACKNOWLEDGED', 'RESOLVED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    CONSTRAINT fk_sos_alerts_bus FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_students_bus ON students(assigned_bus_id);
CREATE INDEX idx_students_approval ON students(approval_status);
CREATE INDEX idx_attendance_date ON attendance(attendance_date);
CREATE INDEX idx_trips_date ON trips(trip_date);
CREATE INDEX idx_notifications_created ON notifications(created_at DESC);
CREATE INDEX idx_sos_status ON sos_alerts(status);
