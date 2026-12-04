-- ============================================================================
-- CAMPUS RIDE - Sample Demonstration Seed Data
-- ============================================================================
-- NOTE: These records are SAMPLE / DEMONSTRATION DATA for local testing.
-- RECOMMENDED: Run database/schema.sql and start Spring Boot with
-- campusride.seed.enabled=true so SampleDataSeeder generates valid BCrypt
-- password hashes via BCryptPasswordEncoder for:
--   Student demo password : Student@123
--   Driver  demo password : Driver@123
--   Admin   demo password : Admin@123
-- If loading this SQL file manually, replace placeholder hashes with valid
-- BCrypt hashes or create accounts via POST /api/auth/register.
-- ============================================================================

USE campus_ride;

-- 1. Routes
INSERT INTO routes (id, route_code, route_name, origin, destination, estimated_duration_mins, frequency_mins, is_active) VALUES
(1, 'ROUTE_A', 'Route A (Zeal College Express)', 'Shivaji Nagar Hub', 'Zeal College of Engineering & Research, Narhe', 34, 10, TRUE),
(2, 'ROUTE_B', 'Route B (Kothrud Campus Line)', 'Kothrud Depot', 'Zeal College of Engineering & Research, Narhe', 40, 15, TRUE),
(3, 'ROUTE_C', 'Route C (Hadapsar Express)', 'Hadapsar Gadital', 'Zeal College of Engineering & Research, Narhe', 45, 20, TRUE),
(4, 'ROUTE_D', 'Route D (Wakad IT Corridor)', 'Wakad Chowk', 'Zeal College of Engineering & Research, Narhe', 50, 20, TRUE);

-- 2. Bus Stops
INSERT INTO bus_stops (id, route_id, stop_name, stop_order, scheduled_time, latitude, longitude, distance_from_start_km) VALUES
(1, 1, 'Shivaji Nagar Gate', 1, '07:30 AM', 18.5204, 73.8567, 0.0),
(2, 1, 'Swargate Chowk', 2, '07:38 AM', 18.5018, 73.8636, 3.2),
(3, 1, 'Katraj Chowk', 3, '07:48 AM', 18.4575, 73.8677, 8.6),
(4, 1, 'Zeal College Campus', 4, '08:04 AM', 18.4485, 73.8242, 13.8),

(5, 2, 'Kothrud Depot', 1, '07:25 AM', 18.5074, 73.8077, 0.0),
(6, 2, 'Karve Nagar', 2, '07:35 AM', 18.4912, 73.8165, 2.5),
(7, 2, 'Warje', 3, '07:45 AM', 18.4865, 73.7968, 5.4),
(8, 2, 'Sinhagad Road', 4, '07:55 AM', 18.4720, 73.8245, 9.1),
(9, 2, 'Zeal College Campus', 5, '08:05 AM', 18.4485, 73.8242, 12.6);

-- 3. Buses
INSERT INTO buses (id, bus_number, registration_number, route_id, capacity, current_occupancy, fuel_percentage, running_status, current_speed_kmh, current_latitude, current_longitude, next_stop_name, eta_minutes, gps_source, last_location_update) VALUES
(1, 'Bus #04', 'MH 12 AB 4091', 1, 45, 29, 85, 'RUNNING', 42.0, 18.4620, 73.8510, 'North Gate', 5, 'DEMO_MODE', NOW()),
(2, 'Bus #02', 'MH 12 CD 4092', 2, 45, 28, 62, 'RUNNING', 38.0, 18.4810, 73.8110, 'Katraj Chowk', 7, 'DEMO_MODE', NOW()),
(3, 'Bus #01', 'MH 12 EF 4093', 3, 45, 31, 91, 'RUNNING', 35.0, 18.4980, 73.9120, 'Swargate Hub', 9, 'DEMO_MODE', NOW()),
(4, 'Bus #07', 'MH 12 GH 4094', 4, 40, 18, 74, 'IDLE', 0.0, 18.5912, 73.7615, 'Wakad Chowk', 15, 'OFFLINE', NOW());

-- 4. Drivers (password: Driver@123)
INSERT INTO drivers (id, full_name, email, password_hash, badge_id, license_number, phone, assigned_bus_id, assigned_route_id, duty_depot, duty_shift, gps_online, on_time_rate, total_trips, vehicle_health, status) VALUES
(1, 'Rajesh Sharma', 'driver@campus.edu', '$2a$10$fO3Q3S1tE6x7aP0g2lM0W.l2nU3X9wY6hJ1kK8mZ7pQ4vR5sT6uW2', 'DRV-4091', 'MH12-2018-0091', '+91 98765 43211', 1, 1, 'Zeal College Bus Depot', '07:30 AM – 06:15 PM', TRUE, 100.0, 168, 'GOOD', 'ACTIVE'),
(2, 'Suresh Patil', 'suresh.driver@campus.edu', '$2a$10$fO3Q3S1tE6x7aP0g2lM0W.l2nU3X9wY6hJ1kK8mZ7pQ4vR5sT6uW2', 'DRV-4092', 'MH12-2019-0092', '+91 98765 43212', 2, 2, 'Kothrud Bus Depot', '07:15 AM – 06:00 PM', TRUE, 98.5, 152, 'GOOD', 'ACTIVE'),
(3, 'Mahesh Jadhav', 'mahesh.driver@campus.edu', '$2a$10$fO3Q3S1tE6x7aP0g2lM0W.l2nU3X9wY6hJ1kK8mZ7pQ4vR5sT6uW2', 'DRV-4093', 'MH12-2020-0093', '+91 98765 43213', 3, 3, 'Hadapsar Depot', '07:10 AM – 05:50 PM', FALSE, 97.0, 140, 'GOOD', 'ACTIVE');

-- 5. Administrators (password: Admin@123)
INSERT INTO administrators (id, full_name, email, password_hash, staff_code, department, phone, hq_office, clearance_level) VALUES
(1, 'Dr. Vikrant Patil', 'admin@campus.edu', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1a.H9iQ5N1uM8tQ2yK3zL4pW5qXe', 'ADM-001', 'Transport Administration • Campus Head', '+91 98765 99887', 'Zeal College Admin HQ - Room 102', 'LEVEL 4');

-- 6. Students (password: Student@123)
INSERT INTO students (id, full_name, email, password_hash, prn_number, department_year, phone, assigned_route_id, assigned_bus_id, default_stop_id, default_stop_name, attendance_percentage, monthly_rides, notifications_enabled, approval_status) VALUES
(1, 'Shravani', 'shravani@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248901', 'Computer Engineering • Third Year', '+91 98765 00112', 1, 1, 1, 'Shivaji Nagar Gate', 96.4, 42, TRUE, 'APPROVED'),
(2, 'Amit Kumar', 'amit@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248902', 'IT Dept • Second Year', '+91 98765 00113', 1, 1, 3, 'Katraj Chowk', 91.0, 36, TRUE, 'APPROVED'),
(3, 'Priya Sharma', 'priya@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248903', 'Electronics • Third Year', '+91 98765 00114', 1, 1, 2, 'Swargate Chowk', 97.5, 44, TRUE, 'APPROVED'),
(4, 'Rohan Gupta', 'rohan@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248904', 'Mechanical • Final Year', '+91 98765 00115', 1, 1, 4, 'Zeal College Campus', 93.2, 39, TRUE, 'APPROVED'),
(5, 'Ananya Deshmukh', 'ananya@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248905', 'Computer Engineering • First Year', '+91 98765 00116', 2, 2, 5, 'Kothrud Depot', 100.0, 12, TRUE, 'PENDING'),
(6, 'Karan Joshi', 'karan@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248906', 'Civil Engg • Second Year', '+91 98765 00117', 2, 2, 6, 'Karve Nagar', 100.0, 10, TRUE, 'PENDING'),
(7, 'Neha Kulkarni', 'neha@campus.edu', '$2a$10$X7p2f0z9v1wK3yH5nQ8rO.C6mP4jL2gD9bA1cE3fG5hI7jK9lM0nO', 'PRN20248907', 'AI & DS • First Year', '+91 98765 00118', 1, 1, 2, 'Swargate Chowk', 100.0, 8, TRUE, 'PENDING');

-- 7. Bus Passes
INSERT INTO bus_passes (student_id, pass_code, qr_token, status, valid_from, valid_until) VALUES
(1, 'PASS-PRN20248901', 'CAMPUSRIDE_SHRAVANI_PRN20248901', 'ACTIVE', '2026-01-01', '2026-12-31'),
(2, 'PASS-PRN20248902', 'CAMPUSRIDE_AMIT_PRN20248902', 'ACTIVE', '2026-01-01', '2026-12-31'),
(3, 'PASS-PRN20248903', 'CAMPUSRIDE_PRIYA_PRN20248903', 'ACTIVE', '2026-01-01', '2026-12-31'),
(4, 'PASS-PRN20248904', 'CAMPUSRIDE_ROHAN_PRN20248904', 'ACTIVE', '2026-01-01', '2026-12-31');

-- 8. Trips
INSERT INTO trips (id, bus_id, driver_id, route_id, trip_date, shift_type, status, passenger_count, delay_minutes, gps_mode, started_at) VALUES
(1, 1, 1, 1, CURDATE(), 'MORNING', 'IN_PROGRESS', 29, 2.5, 'DEMO_MODE', NOW()),
(2, 2, 2, 2, CURDATE(), 'MORNING', 'IN_PROGRESS', 28, 3.8, 'DEMO_MODE', NOW()),
(3, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'MORNING', 'COMPLETED', 41, 3.0, 'DEVICE_GPS', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'EVENING', 'COMPLETED', 39, 3.5, 'DEVICE_GPS', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 9. Today's Attendance
INSERT INTO attendance (student_id, bus_id, trip_id, attendance_date, boarding_status, stop_name, qr_verified) VALUES
(1, 1, 1, CURDATE(), 'WAITING', 'Shivaji Nagar Gate', FALSE),
(2, 1, 1, CURDATE(), 'NOT_COMING', 'Katraj Chowk', FALSE),
(3, 1, 1, CURDATE(), 'ONBOARD', 'Swargate Chowk', TRUE),
(4, 1, 1, CURDATE(), 'WAITING', 'Zeal College Campus', FALSE);

-- 10. Notifications
INSERT INTO notifications (title, message, type, target_role, sender_name, sender_role, bus_id) VALUES
('Bus #04 Near Stop', 'Bus #04 is 500 meters (2 mins) from Shivaji Nagar Gate. Please be ready.', 'ARRIVAL', 'STUDENT', 'Campus Ride Dispatch', 'SYSTEM', 1),
('Student Absence Alert', 'Amit Kumar marked NOT COMING TODAY (Stop: Katraj Chowk).', 'ABSENCE', 'DRIVER', 'Amit Kumar', 'STUDENT', 1),
('Morning Fleet Active', 'All Pune campus routes operating smoothly with clear visibility.', 'BROADCAST', 'ALL', 'Dr. Vikrant Patil', 'ADMIN', NULL);
