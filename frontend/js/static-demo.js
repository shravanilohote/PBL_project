/* ==========================================================================
   CAMPUS RIDE - Clearly Labelled Static Demo Fallback (GitHub Pages Only)
   Used ONLY when hosted on static GitHub Pages without a deployed Spring Boot URL.
   All temporary UI states remain strictly in-memory and reset on page reload.
   ========================================================================== */

(function () {
  const DEMO_ROUTES = [
    {
      id: 1,
      routeCode: 'ROUTE_A',
      routeName: 'Route A (Zeal College Express)',
      origin: 'Shivaji Nagar Hub',
      destination: 'Zeal College of Engineering & Research, Narhe',
      estimatedDurationMins: 34,
      frequencyMins: 10,
      stops: [
        { id: 1, stopName: 'Shivaji Nagar Gate', stopOrder: 1, scheduledTime: '07:30 AM', latitude: 18.5204, longitude: 73.8567 },
        { id: 2, stopName: 'Swargate Chowk', stopOrder: 2, scheduledTime: '07:38 AM', latitude: 18.5018, longitude: 73.8636 },
        { id: 3, stopName: 'Katraj Chowk', stopOrder: 3, scheduledTime: '07:48 AM', latitude: 18.4575, longitude: 73.8677 },
        { id: 4, stopName: 'Zeal College Campus', stopOrder: 4, scheduledTime: '08:04 AM', latitude: 18.4485, longitude: 73.8242 }
      ]
    },
    {
      id: 2,
      routeCode: 'ROUTE_B',
      routeName: 'Route B (Kothrud Campus Line)',
      origin: 'Kothrud Depot',
      destination: 'Zeal College of Engineering & Research, Narhe',
      estimatedDurationMins: 40,
      frequencyMins: 15,
      stops: [
        { id: 5, stopName: 'Kothrud Depot', stopOrder: 1, scheduledTime: '07:25 AM', latitude: 18.5074, longitude: 73.8077 },
        { id: 6, stopName: 'Karve Nagar', stopOrder: 2, scheduledTime: '07:35 AM', latitude: 18.4912, longitude: 73.8165 },
        { id: 7, stopName: 'Warje', stopOrder: 3, scheduledTime: '07:45 AM', latitude: 18.4865, longitude: 73.7968 },
        { id: 8, stopName: 'Sinhagad Road', stopOrder: 4, scheduledTime: '07:55 AM', latitude: 18.4720, longitude: 73.8245 },
        { id: 9, stopName: 'Zeal College Campus', stopOrder: 5, scheduledTime: '08:05 AM', latitude: 18.4485, longitude: 73.8242 }
      ]
    }
  ];

  const DEMO_BUSES = [
    {
      id: 1, busNumber: 'Bus #04', registrationNumber: 'MH 12 AB 4091',
      route: DEMO_ROUTES[0], capacity: 45, currentOccupancy: 29, fuelPercentage: 85,
      runningStatus: 'RUNNING', currentSpeedKmh: 42, currentLatitude: 18.4620, currentLongitude: 73.8510,
      nextStopName: 'North Gate', etaMinutes: 5, gpsSource: 'OFFLINE'
    },
    {
      id: 2, busNumber: 'Bus #02', registrationNumber: 'MH 12 CD 4092',
      route: DEMO_ROUTES[1], capacity: 45, currentOccupancy: 28, fuelPercentage: 62,
      runningStatus: 'RUNNING', currentSpeedKmh: 38, currentLatitude: 18.4810, currentLongitude: 73.8110,
      nextStopName: 'Katraj Chowk', etaMinutes: 7, gpsSource: 'OFFLINE'
    }
  ];

  const DEMO_STUDENTS = [
    { id: 1, fullName: 'Shravani', email: 'shravani@campus.edu', prnNumber: 'PRN20248901', departmentYear: 'Computer Engineering • Third Year', phone: '+91 98765 00112', assignedBus: DEMO_BUSES[0], assignedRoute: DEMO_ROUTES[0], defaultStopName: 'Shivaji Nagar Gate', attendancePercentage: 96.4, monthlyRides: 42, notificationsEnabled: true, approvalStatus: 'APPROVED' },
    { id: 2, fullName: 'Amit Kumar', email: 'amit@campus.edu', prnNumber: 'PRN20248902', departmentYear: 'IT Dept • Second Year', phone: '+91 98765 00113', assignedBus: DEMO_BUSES[0], assignedRoute: DEMO_ROUTES[0], defaultStopName: 'Katraj Chowk', attendancePercentage: 91.0, monthlyRides: 36, notificationsEnabled: true, approvalStatus: 'APPROVED' },
    { id: 3, fullName: 'Priya Sharma', email: 'priya@campus.edu', prnNumber: 'PRN20248903', departmentYear: 'Electronics • Third Year', phone: '+91 98765 00114', assignedBus: DEMO_BUSES[0], assignedRoute: DEMO_ROUTES[0], defaultStopName: 'Swargate Chowk', attendancePercentage: 97.5, monthlyRides: 44, notificationsEnabled: true, approvalStatus: 'APPROVED' },
    { id: 4, fullName: 'Rohan Gupta', email: 'rohan@campus.edu', prnNumber: 'PRN20248904', departmentYear: 'Mechanical • Final Year', phone: '+91 98765 00115', assignedBus: DEMO_BUSES[0], assignedRoute: DEMO_ROUTES[0], defaultStopName: 'Zeal College Campus', attendancePercentage: 93.2, monthlyRides: 39, notificationsEnabled: true, approvalStatus: 'APPROVED' },
    { id: 5, fullName: 'Ananya Deshmukh', email: 'ananya@campus.edu', prnNumber: 'PRN20248905', departmentYear: 'Computer Engineering • First Year', phone: '+91 98765 00116', assignedBus: DEMO_BUSES[1], assignedRoute: DEMO_ROUTES[1], defaultStopName: 'Kothrud Depot', attendancePercentage: 100.0, monthlyRides: 12, notificationsEnabled: true, approvalStatus: 'PENDING' }
  ];

  const DEMO_DRIVERS = [
    { id: 1, fullName: 'Rajesh Sharma', email: 'driver@campus.edu', badgeId: 'DRV-4091', licenseNumber: 'MH12-2018-0091', phone: '+91 98765 43211', assignedBus: DEMO_BUSES[0], assignedRoute: DEMO_ROUTES[0], dutyDepot: 'Zeal College Bus Depot', dutyShift: '07:30 AM – 06:15 PM', gpsOnline: false, onTimeRate: 100.0, totalTrips: 168, vehicleHealth: 'GOOD' },
    { id: 2, fullName: 'Suresh Patil', email: 'suresh.driver@campus.edu', badgeId: 'DRV-4092', licenseNumber: 'MH12-2019-0092', phone: '+91 98765 43212', assignedBus: DEMO_BUSES[1], assignedRoute: DEMO_ROUTES[1], dutyDepot: 'Kothrud Bus Depot', dutyShift: '07:15 AM – 06:00 PM', gpsOnline: false, onTimeRate: 98.5, totalTrips: 152, vehicleHealth: 'GOOD' }
  ];

  const DEMO_ROSTER = [
    { studentId: 1, fullName: 'Shravani', prnNumber: 'PRN20248901', stopName: 'Shivaji Nagar Gate', scheduledTime: '07:30 AM', boardingStatus: 'WAITING', qrVerified: false },
    { studentId: 2, fullName: 'Amit Kumar', prnNumber: 'PRN20248902', stopName: 'Katraj Chowk', scheduledTime: '07:48 AM', boardingStatus: 'NOT_COMING', qrVerified: false },
    { studentId: 3, fullName: 'Priya Sharma', prnNumber: 'PRN20248903', stopName: 'Swargate Chowk', scheduledTime: '07:38 AM', boardingStatus: 'ONBOARD', qrVerified: true },
    { studentId: 4, fullName: 'Rohan Gupta', prnNumber: 'PRN20248904', stopName: 'Zeal College Campus', scheduledTime: '08:04 AM', boardingStatus: 'WAITING', qrVerified: false }
  ];

  const DEMO_NOTIFICATIONS = [
    { id: 1, title: 'Static Demo Mode (GitHub Pages)', message: 'Running frontend preview without live Spring Boot/MySQL backend.', type: 'SYSTEM', targetRole: 'ALL' },
    { id: 2, title: 'Morning Fleet Active', message: 'All Pune campus routes operating smoothly with clear visibility.', type: 'BROADCAST', targetRole: 'ALL' }
  ];

  const DEMO_SOS = [];

  function showStaticDemoBannerOnce() {
    if (window._staticDemoBannerShown) return;
    window._staticDemoBannerShown = true;
    setTimeout(() => {
      if (typeof showToast === 'function') {
        showToast('Static GitHub Pages Demo Mode active (in-memory sample data).', 'warning', 4500);
      }
    }, 300);
  }

  window.handleStaticDemoApi = async function (rawPath, options = {}) {
    const path = rawPath.split('?')[0];
    const method = (options.method || 'GET').toUpperCase();
    const body = options.body ? JSON.parse(options.body) : {};
    const current = typeof getCurrentUser === 'function' ? getCurrentUser() : null;

    if (path !== '/api/auth/config') showStaticDemoBannerOnce();

    // Auth endpoints
    if (path === '/api/auth/config') {
      return { googleSignInEnabled: false, googleClientId: '', googleMapsEnabled: false, googleMapsApiKey: '' };
    }
    if (path === '/api/auth/login' && method === 'POST') {
      const id = (body.identifier || '').trim().toLowerCase();
      const role = body.role || 'STUDENT';
      if (!id || !body.password) throw new Error('Please enter both email/ID and password.');
      if (role === 'STUDENT') {
        const s = DEMO_STUDENTS.find((x) => x.email === id || x.prnNumber.toLowerCase() === id);
        if (!s || body.password !== 'Student@123') throw new Error('Demo Student login: use shravani@campus.edu / Student@123');
        return { token: 'STATIC_DEMO_STUDENT', userId: s.id, fullName: s.fullName, email: s.email, role: 'STUDENT', message: 'Static Demo Login' };
      }
      if (role === 'DRIVER') {
        const d = DEMO_DRIVERS.find((x) => x.email === id || x.badgeId.toLowerCase() === id);
        if (!d || body.password !== 'Driver@123') throw new Error('Demo Driver login: use driver@campus.edu / Driver@123');
        return { token: 'STATIC_DEMO_DRIVER', userId: d.id, fullName: d.fullName, email: d.email, role: 'DRIVER', message: 'Static Demo Login' };
      }
      if ((id === 'admin@campus.edu' || id === 'adm-001') && body.password === 'Admin@123') {
        return { token: 'STATIC_DEMO_ADMIN', userId: 1, fullName: 'Dr. Vikrant Patil', email: 'admin@campus.edu', role: 'ADMIN', message: 'Static Demo Login' };
      }
      throw new Error('Demo Admin login: use admin@campus.edu / Admin@123');
    }
    if (path === '/api/auth/register' && method === 'POST') {
      return {
        token: 'STATIC_DEMO_' + body.role,
        userId: Date.now(),
        fullName: body.fullName,
        email: body.email,
        role: body.role,
        message: 'Created in Static Demo session (not persisted to MySQL).'
      };
    }
    if (path === '/api/auth/forgot-password' && method === 'POST') {
      return { message: 'Demo password reset simulated (static preview).' };
    }

    // Student endpoints
    if (path === '/api/student/dashboard') {
      const stu = DEMO_STUDENTS.find((x) => x.email === current?.email) || DEMO_STUDENTS[0];
      return {
        studentId: stu.id,
        fullName: current?.fullName || stu.fullName,
        email: current?.email || stu.email,
        prnNumber: stu.prnNumber,
        departmentYear: stu.departmentYear,
        phone: stu.phone,
        defaultStopName: stu.defaultStopName,
        boardingStatusToday: 'WAITING',
        attendancePercentage: stu.attendancePercentage,
        monthlyRides: stu.monthlyRides,
        notificationsEnabled: stu.notificationsEnabled,
        busId: 1,
        busNumber: 'Bus #04',
        busRegistration: 'MH 12 AB 4091',
        driverName: 'Rajesh Sharma',
        driverPhone: '+91 98765 43211',
        runningStatus: 'RUNNING',
        etaMinutes: 5,
        nextStopName: 'North Gate',
        speedKmh: 42,
        busLatitude: 18.4620,
        busLongitude: 73.8510,
        gpsSource: 'OFFLINE',
        routeId: 1,
        routeName: DEMO_ROUTES[0].routeName,
        routeOrigin: DEMO_ROUTES[0].origin,
        routeDestination: DEMO_ROUTES[0].destination,
        estimatedDurationMins: DEMO_ROUTES[0].estimatedDurationMins,
        frequencyMins: DEMO_ROUTES[0].frequencyMins,
        stops: DEMO_ROUTES[0].stops,
        passId: 1,
        passCode: 'PASS-' + stu.prnNumber,
        qrToken: 'CAMPUSRIDE_' + stu.prnNumber,
        passStatus: 'ACTIVE',
        passValidUntil: '2026-12-31',
        recentNotifications: DEMO_NOTIFICATIONS
      };
    }
    if (path === '/api/student/attendance' && method === 'POST') {
      return { boardingStatus: body.boardingStatus, stopName: body.stopName || 'Shivaji Nagar Gate', updatedAt: new Date().toISOString() };
    }

    // Driver endpoints
    if (path === '/api/driver/dashboard') {
      const drv = DEMO_DRIVERS.find((x) => x.email === current?.email) || DEMO_DRIVERS[0];
      return {
        driverId: drv.id,
        fullName: current?.fullName || drv.fullName,
        email: current?.email || drv.email,
        badgeId: drv.badgeId,
        licenseNumber: drv.licenseNumber,
        phone: drv.phone,
        dutyDepot: drv.dutyDepot,
        dutyShift: drv.dutyShift,
        gpsOnline: false,
        onTimeRate: drv.onTimeRate,
        totalTrips: drv.totalTrips,
        vehicleHealth: drv.vehicleHealth,
        busId: 1,
        busNumber: 'Bus #04',
        busRegistration: 'MH 12 AB 4091',
        busCapacity: 45,
        passengerCount: DEMO_ROSTER.filter((r) => r.boardingStatus === 'ONBOARD').length + 28,
        runningStatus: 'RUNNING',
        gpsSource: 'OFFLINE',
        currentLatitude: 18.4620,
        currentLongitude: 73.8510,
        routeId: 1,
        routeName: DEMO_ROUTES[0].routeName,
        stops: DEMO_ROUTES[0].stops,
        activeTripId: null,
        activeTripStatus: 'STANDBY',
        roster: DEMO_ROSTER,
        absentees: DEMO_ROSTER.filter((r) => r.boardingStatus === 'NOT_COMING'),
        alerts: DEMO_NOTIFICATIONS
      };
    }
    if (path === '/api/driver/trip/start' || path === '/api/driver/trip/end' || path === '/api/driver/location' || path === '/api/driver/demo-location') {
      return { status: 'OK', message: 'Handled in static demo mode.' };
    }
    if (path === '/api/driver/boarding' && method === 'POST') {
      const item = DEMO_ROSTER.find((r) => r.studentId === body.studentId);
      if (item) item.boardingStatus = body.boardingStatus;
      return { studentId: body.studentId, boardingStatus: body.boardingStatus };
    }
    if (path === '/api/passes/verify' && method === 'POST') {
      const token = (body.tokenOrCode || '').trim().toUpperCase();
      const stu = DEMO_STUDENTS.find((s) => token.includes(s.prnNumber));
      if (!stu) {
        return { valid: false, status: 'NOT_FOUND', message: 'Invalid pass in demo. Try PRN20248901.' };
      }
      const rItem = DEMO_ROSTER.find((r) => r.studentId === stu.id);
      if (rItem) { rItem.boardingStatus = 'ONBOARD'; rItem.qrVerified = true; }
      return {
        valid: true,
        message: `VERIFIED! ${stu.fullName} marked ONBOARD.`,
        prnNumber: stu.prnNumber,
        departmentYear: stu.departmentYear,
        boardingStop: stu.defaultStopName,
        validUntil: '2026-12-31'
      };
    }

    // Admin endpoints
    if (path === '/api/admin/overview') {
      return {
        activeBuses: DEMO_BUSES.filter((b) => b.runningStatus === 'RUNNING').length,
        totalBuses: DEMO_BUSES.length,
        totalDrivers: DEMO_DRIVERS.length,
        totalStudents: DEMO_STUDENTS.length,
        pendingApprovals: DEMO_STUDENTS.filter((s) => s.approvalStatus === 'PENDING').length,
        totalRoutes: DEMO_ROUTES.length,
        activeSosAlerts: DEMO_SOS.filter((a) => a.status === 'ACTIVE').length,
        systemStatus: 'SYSTEM OK',
        liveFleet: DEMO_BUSES
      };
    }
    if (path === '/api/admin/students') {
      if (method === 'GET') return DEMO_STUDENTS;
      if (method === 'POST') {
        const created = {
          id: Date.now(), ...body,
          assignedBus: DEMO_BUSES.find((b) => b.id === body.assignedBusId) || DEMO_BUSES[0],
          assignedRoute: DEMO_ROUTES.find((r) => r.id === body.assignedRouteId) || DEMO_ROUTES[0],
          approvalStatus: body.approvalStatus || 'APPROVED'
        };
        DEMO_STUDENTS.push(created);
        return created;
      }
    }
    if (path.startsWith('/api/admin/students/') && path !== '/api/admin/students/approve-pending') {
      const id = Number(path.split('/').pop());
      if (method === 'PUT') {
        const idx = DEMO_STUDENTS.findIndex((s) => s.id === id);
        if (idx >= 0) {
          DEMO_STUDENTS[idx] = {
            ...DEMO_STUDENTS[idx], ...body,
            assignedBus: DEMO_BUSES.find((b) => b.id === body.assignedBusId) || DEMO_STUDENTS[idx].assignedBus,
            assignedRoute: DEMO_ROUTES.find((r) => r.id === body.assignedRouteId) || DEMO_STUDENTS[idx].assignedRoute
          };
          return DEMO_STUDENTS[idx];
        }
      }
      if (method === 'DELETE') {
        const idx = DEMO_STUDENTS.findIndex((s) => s.id === id);
        if (idx >= 0) DEMO_STUDENTS.splice(idx, 1);
        return { message: 'Deleted in demo mode.' };
      }
    }
    if (path === '/api/admin/students/approve-pending' && method === 'POST') {
      let count = 0;
      DEMO_STUDENTS.forEach((s) => { if (s.approvalStatus === 'PENDING') { s.approvalStatus = 'APPROVED'; count++; } });
      return { approvedCount: count, message: `${count} pending registration(s) approved in demo.` };
    }
    if (path === '/api/admin/drivers') {
      if (method === 'GET') return DEMO_DRIVERS;
      if (method === 'POST') {
        const created = { id: Date.now(), ...body, assignedBus: DEMO_BUSES[0], assignedRoute: DEMO_ROUTES[0], gpsOnline: false };
        DEMO_DRIVERS.push(created);
        return created;
      }
    }
    if (path.startsWith('/api/admin/drivers/') && method === 'PUT') {
      const id = Number(path.split('/').pop());
      const idx = DEMO_DRIVERS.findIndex((d) => d.id === id);
      if (idx >= 0) {
        DEMO_DRIVERS[idx] = {
          ...DEMO_DRIVERS[idx], ...body,
          assignedBus: DEMO_BUSES.find((b) => b.id === body.assignedBusId) || DEMO_DRIVERS[idx].assignedBus,
          assignedRoute: DEMO_ROUTES.find((r) => r.id === body.assignedRouteId) || DEMO_DRIVERS[idx].assignedRoute
        };
        return DEMO_DRIVERS[idx];
      }
    }
    if (path === '/api/admin/buses') {
      if (method === 'GET') return DEMO_BUSES;
      if (method === 'POST') {
        const created = { id: Date.now(), ...body, currentOccupancy: 0, currentSpeedKmh: 0, gpsSource: 'OFFLINE', route: DEMO_ROUTES[0] };
        DEMO_BUSES.push(created);
        return created;
      }
    }
    if (path.startsWith('/api/admin/buses/') && method === 'PUT') {
      const id = Number(path.split('/').pop());
      const idx = DEMO_BUSES.findIndex((b) => b.id === id);
      if (idx >= 0) {
        DEMO_BUSES[idx] = { ...DEMO_BUSES[idx], ...body, route: DEMO_ROUTES.find((r) => r.id === body.routeId) || DEMO_BUSES[idx].route };
        return DEMO_BUSES[idx];
      }
    }
    if (path === '/api/routes') return DEMO_ROUTES;
    if (path === '/api/admin/routes' && method === 'POST') {
      const created = { id: Date.now(), ...body, stops: [] };
      DEMO_ROUTES.push(created);
      return created;
    }
    if (path === '/api/admin/stops' && method === 'POST') {
      const route = DEMO_ROUTES.find((r) => r.id === body.routeId);
      const stop = { id: Date.now(), ...body };
      if (route) route.stops.push(stop);
      return stop;
    }
    if (path === '/api/admin/reports/weekly') {
      return { totalWeeklyTrips: 168, weeklyAttendanceRate: 94.2, averageRouteDelayMins: 3.2, totalStudentRides: 4820 };
    }
    if (path === '/api/admin/notifications') return DEMO_NOTIFICATIONS;
    if (path === '/api/admin/notifications/broadcast' && method === 'POST') {
      const n = { id: Date.now(), title: body.title || 'Campus Ride Broadcast', message: body.message, targetRole: body.targetRole || 'ALL' };
      DEMO_NOTIFICATIONS.unshift(n);
      return n;
    }
    if (path === '/api/admin/sos') return DEMO_SOS;
    if (path.startsWith('/api/admin/sos/') && method === 'PATCH') {
      const id = Number(path.split('/')[4]);
      const alert = DEMO_SOS.find((a) => a.id === id);
      if (alert) alert.status = 'RESOLVED';
      return alert || {};
    }
    if (path === '/api/sos' && method === 'POST') {
      const alert = {
        id: Date.now(),
        reporterName: current?.fullName || 'Demo User',
        reporterRole: current?.role || 'STUDENT',
        message: body.message || 'Emergency SOS Alert',
        status: 'ACTIVE'
      };
      DEMO_SOS.unshift(alert);
      return { alertId: alert.id, status: 'ACTIVE', message: 'SOS Alert simulated in Static Demo Mode.' };
    }

    // Profile endpoints
    if (path === '/api/profile') {
      const role = current?.role || 'STUDENT';
      if (method === 'PUT') {
        if (role === 'STUDENT') Object.assign(DEMO_STUDENTS[0], { fullName: body.fullName, phone: body.phone || DEMO_STUDENTS[0].phone, defaultStopName: body.stopName || DEMO_STUDENTS[0].defaultStopName, notificationsEnabled: body.notificationsEnabled ?? DEMO_STUDENTS[0].notificationsEnabled });
        if (role === 'DRIVER') Object.assign(DEMO_DRIVERS[0], { fullName: body.fullName, phone: body.phone || DEMO_DRIVERS[0].phone });
      }
      if (role === 'DRIVER') {
        const d = DEMO_DRIVERS[0];
        return { role: 'DRIVER', id: d.id, fullName: current?.fullName || d.fullName, email: current?.email || d.email, phone: d.phone, code: d.badgeId, department: d.licenseNumber, routeName: d.assignedRoute.routeName, busNumber: d.assignedBus.busNumber, vehicleRegistration: d.assignedBus.registrationNumber, stopName: d.dutyDepot, dutyShift: d.dutyShift, onTimeRate: d.onTimeRate, totalTrips: d.totalTrips, vehicleHealth: d.vehicleHealth };
      }
      if (role === 'ADMIN') {
        return { role: 'ADMIN', id: 1, fullName: current?.fullName || 'Dr. Vikrant Patil', email: current?.email || 'admin@campus.edu', phone: '+91 98765 99887', code: 'ADM-001', department: 'Transport Administration • Campus Head', routeName: `All Campus Routes (${DEMO_BUSES.length} Buses)`, stopName: 'Zeal College Admin HQ - Room 102', clearanceLevel: 'LEVEL 4', totalStudents: DEMO_STUDENTS.length, totalBuses: DEMO_BUSES.length, totalRoutes: DEMO_ROUTES.length };
      }
      const s = DEMO_STUDENTS[0];
      return { role: 'STUDENT', id: s.id, fullName: current?.fullName || s.fullName, email: current?.email || s.email, phone: s.phone, code: s.prnNumber, department: s.departmentYear, routeName: s.assignedRoute.routeName, busNumber: s.assignedBus.busNumber, stopName: s.defaultStopName, attendancePercentage: s.attendancePercentage, monthlyRides: s.monthlyRides, notificationsEnabled: s.notificationsEnabled, passCode: 'PASS-' + s.prnNumber, qrToken: 'CAMPUSRIDE_' + s.prnNumber, passStatus: 'ACTIVE', passValidUntil: '2026-12-31' };
    }

    return {};
  };

  window.handleStaticDemoDownload = function (rawPath, filename) {
    if (rawPath.includes('/roster/csv')) {
      const rows = ['Role,Code,Full Name,Email,Stop,Status'];
      DEMO_STUDENTS.forEach((s) => rows.push(`STUDENT,${s.prnNumber},"${s.fullName}",${s.email},"${s.defaultStopName}",${s.approvalStatus}`));
      DEMO_DRIVERS.forEach((d) => rows.push(`DRIVER,${d.badgeId},"${d.fullName}",${d.email},"${d.dutyDepot}",ACTIVE`));
      const blob = new Blob([rows.join('\n')], { type: 'text/csv' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename || 'campus-ride-roster.csv';
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
      return true;
    }
    throw new Error('Server-generated PDF report requires the Java Spring Boot backend.');
  };
})();
